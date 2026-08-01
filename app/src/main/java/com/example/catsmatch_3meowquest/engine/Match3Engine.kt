package com.example.catsmatch_3meowquest.engine

import com.example.catsmatch_3meowquest.engine.model.LevelGoal
import com.example.catsmatch_3meowquest.engine.model.LevelRepository
import com.example.catsmatch_3meowquest.engine.model.Obstacle
import com.example.catsmatch_3meowquest.engine.model.Position
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import com.example.catsmatch_3meowquest.engine.model.Tile
import com.example.catsmatch_3meowquest.engine.model.TileType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs

/**
 * Core Match-3 Game Engine State Machine.
 *
 * ## The one rule that shapes everything below
 *
 * **A super cat only ever goes off because the player made it go off.** Either they
 * swapped it, they swapped something into it, they tapped it, or another super cat
 * that the player set off caught it in the blast. A super cat is never spent by a
 * cascade tumbling onto it — see [MatchDetector.findMatches] and the `activateSpecials`
 * flag threaded through [processMatches] / [executeCascade].
 */
class Match3Engine {

    private val _state = MutableStateFlow(GameState(grid = BoardGenerator.generate()))
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 64)
    val events = _events.asSharedFlow()

    companion object {
        const val SWAP_ANIM_MS    = 200L
        const val DESTROY_ANIM_MS = 250L
        const val FALL_ANIM_MS    = 300L

        /** Hits each prop needs before it gives up its cell. */
        const val BOX_HP    = 3
        const val ICE_HP    = 2
        const val PARROT_HP = 2

        /** Turns between a parrot's mischief and before a dog runs off with a booster. */
        const val PARROT_PERIOD = 3
        const val DOG_PERIOD    = 3

        /** How long a cucumber keeps the neighbours hiding. */
        const val SCARE_TURNS = 2
    }

    private var currentBoardMask: Array<BooleanArray>? = null
    private var currentLevelConfig: com.example.catsmatch_3meowquest.engine.model.LevelConfig? = null

    fun spawnSuperTiles(effect: SpecialEffect) {
        val currentGrid = _state.value.grid
        val newGrid = copyGrid(currentGrid)
        var count = 0
        for (r in newGrid.indices) {
            for (c in newGrid[r].indices) {
                val tile = newGrid[r][c] ?: continue
                if (tile.special == SpecialEffect.NONE && tile.obstacle == Obstacle.NONE && count < 3) {
                    newGrid[r][c] = tile.copy(special = effect)
                    count++
                }
            }
        }
        _state.update { it.copy(grid = newGrid) }
    }

    /** Initialize or reset the board for specific level */
    fun newGame(levelNumber: Int = 1) {
        val config = LevelRepository.getLevel(levelNumber)
        currentLevelConfig = config
        currentBoardMask = config.boardMask
        val grid = BoardGenerator.generate(config)

        // Give every prop the stats it needs on turn one. Doing it here rather than in
        // the generator keeps the generator a pure "lay out colours" step.
        for (r in grid.indices) {
            for (c in grid[r].indices) {
                val tile = grid[r][c] ?: continue
                grid[r][c] = when (tile.obstacle) {
                    Obstacle.CARDBOARD_BOX -> tile.copy(obstacleHp = BOX_HP)
                    Obstacle.ICE           -> tile.copy(obstacleHp = ICE_HP)
                    Obstacle.CHATTY_PARROT -> tile.copy(obstacleHp = PARROT_HP, turnTimer = PARROT_PERIOD)
                    Obstacle.DOG           -> tile.copy(obstacleHp = 1, turnTimer = DOG_PERIOD)
                    Obstacle.ROOMBA        -> tile.copy(obstacleHp = 1, moveDir = if ((r + c) % 2 == 0) 0 else 1)
                    else -> tile
                }
            }
        }

        val targetGoal = when (val g = config.goal) {
            is LevelGoal.ReachScore -> g.targetScore
            is LevelGoal.CollectTiles -> g.count
            is LevelGoal.ClearObstacles -> g.count.coerceAtLeast(1)
        }
        _state.value = GameState(
            grid         = grid,
            boardMask    = config.boardMask,
            movesLeft    = config.movesAllowed,
            totalMoves   = config.movesAllowed,
            goalProgress = 0,
            goalTarget   = targetGoal,
            levelNumber  = config.levelNumber,
            worldName    = config.worldName,
        )
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  PLAYER INPUT
    // ═════════════════════════════════════════════════════════════════════════

    /** Player taps a tile */
    suspend fun onTileSelected(pos: Position) {
        val current = _state.value
        if (current.isProcessing || current.isWon || current.isLost) return
        if (pos.row !in current.grid.indices || pos.col !in current.grid[pos.row].indices) return

        val tapped = current.grid[pos.row][pos.col]

        // Boxes, dogs, roombas, iced cats… none of them can be picked up.
        if (tapped == null || tapped.isLocked) {
            _state.update { it.copy(selectedPos = null) }
            return
        }

        val selected = current.selectedPos

        // Tapping a super cat twice is the player asking it to go off on the spot.
        if (selected == pos && tapped.special != SpecialEffect.NONE) {
            _state.update { it.copy(selectedPos = null, isProcessing = true) }
            activateSingleSpecial(pos)
            return
        }

        when {
            selected == null -> _state.update { it.copy(selectedPos = pos) }
            selected == pos  -> _state.update { it.copy(selectedPos = null) }
            isAdjacent(selected, pos) -> {
                _state.update { it.copy(selectedPos = null, isProcessing = true) }
                attemptSwap(selected, pos)
            }
            else -> _state.update { it.copy(selectedPos = pos) }
        }
    }

    private suspend fun activateSingleSpecial(pos: Position) {
        val grid = copyGrid(_state.value.grid)
        val tile = grid[pos.row][pos.col] ?: run {
            _state.update { it.copy(isProcessing = false) }
            return
        }
        _events.tryEmit(GameEvent.SpecialActivated(tile.special, pos))
        val toDestroy = SpecialTileResolver.resolve(grid, setOf(pos))
        executeCascade(grid, toDestroy, emptyMap(), cascadeMultiplier = 1, activateSpecials = true)
        finishTurn()
    }

    private suspend fun attemptSwap(from: Position, to: Position) {
        val grid = copyGrid(_state.value.grid)

        val tileA = grid[from.row][from.col]
        val tileB = grid[to.row][to.col]

        // Locked cells are scenery, not partners.
        if (tileA == null || tileB == null || tileA.isLocked || tileB.isLocked) {
            _state.update { it.copy(isProcessing = false, selectedPos = null) }
            _events.tryEmit(GameEvent.InvalidSwap(from, to))
            return
        }

        val isSpecialA = tileA.special != SpecialEffect.NONE
        val isSpecialB = tileB.special != SpecialEffect.NONE

        if (isSpecialA || isSpecialB) {
            // This is the player's hand on the trigger: dragging a super cat, or dragging
            // any cat into one. Two super cats together are the big combos.
            swapInGrid(grid, from, to)
            _state.update { it.copy(grid = copyGrid(grid)) }
            delay(SWAP_ANIM_MS)

            if (isSpecialA && isSpecialB) {
                _events.tryEmit(GameEvent.ComboActivated(tileA.special, tileB.special, to))
            }
            _events.tryEmit(GameEvent.SpecialActivated(if (isSpecialB) tileB.special else tileA.special, to))
            if (isSpecialA && isSpecialB) {
                _events.tryEmit(GameEvent.SpecialActivated(tileA.special, from))
            }

            val toDestroy = SpecialTileResolver.resolveCombo(grid, from, to)
            executeCascade(grid, toDestroy, emptyMap(), cascadeMultiplier = 1, activateSpecials = true)
        } else {
            swapInGrid(grid, from, to)
            val matches = MatchDetector.findMatches(grid)
            if (matches.isEmpty()) {
                _state.update { it.copy(isProcessing = false, selectedPos = null) }
                _events.tryEmit(GameEvent.InvalidSwap(from, to))
                return
            }
            _state.update { it.copy(grid = copyGrid(grid)) }
            delay(SWAP_ANIM_MS)
            processMatches(grid, matches, cascadeMultiplier = 1, activateSpecials = true)
        }

        finishTurn()
    }

    private suspend fun finishTurn() {
        processTurnEndObstacles()

        _state.update { s ->
            val newMoves = s.movesLeft - 1
            val lost = newMoves <= 0 && !s.isWon && s.goalProgress < s.goalTarget
            if (lost) _events.tryEmit(GameEvent.Lose)
            s.copy(movesLeft = newMoves, isLost = lost, isProcessing = false)
        }

        val finalGrid = _state.value.grid
        if (!_state.value.isWon && !_state.value.isLost && !MatchDetector.hasAnyValidMove(finalGrid)) {
            autoShuffleDeadlock(finalGrid)
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  RESOLUTION
    // ═════════════════════════════════════════════════════════════════════════

    private suspend fun processMatches(
        grid: Array<Array<Tile?>>,
        matches: List<MatchGroup>,
        cascadeMultiplier: Int,
        activateSpecials: Boolean,
    ) {
        val allPositions = mutableSetOf<Position>()
        val specialsToSpawn = mutableMapOf<Position, Tile>()

        matches.forEach { group ->
            val positionsToClear = if (activateSpecials) {
                SpecialTileResolver.resolve(grid, group.positions)
            } else {
                group.positions
            }
            allPositions.addAll(positionsToClear)

            group.pivot?.let { pivot ->
                if (group.specialEffect != SpecialEffect.NONE) {
                    val tileType = grid[pivot.row][pivot.col]?.type ?: TileType.random()
                    specialsToSpawn[pivot] = Tile(type = tileType, special = group.specialEffect)
                    _events.tryEmit(GameEvent.SpecialCreated(group.specialEffect, pivot))
                }
            }
        }

        executeCascade(grid, allPositions, specialsToSpawn, cascadeMultiplier, activateSpecials)
    }

    private suspend fun executeCascade(
        grid: Array<Array<Tile?>>,
        rawToDestroy: Set<Position>,
        specialsToSpawn: Map<Position, Tile> = emptyMap(),
        cascadeMultiplier: Int,
        activateSpecials: Boolean,
    ) {
        val toDestroy = rawToDestroy.filterTo(mutableSetOf()) { p ->
            if (p.row !in grid.indices || p.col !in grid[p.row].indices) return@filterTo false
            val t = grid[p.row][p.col] ?: return@filterTo false
            // A cascade must not eat an unspent super cat, and it must not eat the one
            // the match is about to create either.
            if (!activateSpecials && t.special != SpecialEffect.NONE && p !in specialsToSpawn) return@filterTo false
            true
        }
        if (toDestroy.isEmpty()) return

        // Cells orthogonally next to the blast: this is what bruises a cardboard box.
        val adjacentPositions = mutableSetOf<Position>()
        toDestroy.forEach { p ->
            NEIGHBOURS.forEach { (dr, dc) ->
                val nr = p.row + dr; val nc = p.col + dc
                if (nr in grid.indices && nc in grid[nr].indices) adjacentPositions.add(Position(nr, nc))
            }
        }

        val baseScore = toDestroy.size * 10 * cascadeMultiplier
        val destroyedTypes = toDestroy.mapNotNull { p ->
            grid[p.row][p.col]?.let { p to it.type }
        }.toMap()

        // Every super cat swept up by this wave fires in turn — a chain the player started.
        if (activateSpecials) {
            toDestroy.forEach { p ->
                val fx = grid[p.row][p.col]?.special ?: SpecialEffect.NONE
                if (fx != SpecialEffect.NONE && p !in specialsToSpawn) {
                    _events.tryEmit(GameEvent.SpecialActivated(fx, p))
                }
            }
        }

        _events.tryEmit(GameEvent.TilesDestroyed(toDestroy, baseScore, destroyedTypes))
        _events.tryEmit(GameEvent.ScreenShake(intensity = (toDestroy.size / 5f).coerceIn(0.2f, 1f)))
        if (cascadeMultiplier > 1) _events.tryEmit(GameEvent.CascadeCombo(cascadeMultiplier))

        val config = currentLevelConfig
        val targetTypeForCollect = (config?.goal as? LevelGoal.CollectTiles)?.type

        val collectedTiles = if (targetTypeForCollect != null) {
            toDestroy.count { p -> grid[p.row][p.col]?.type == targetTypeForCollect }
        } else 0

        val obstaclesCleared = damageObstacles(grid, toDestroy, adjacentPositions)

        // Mark destroyed cats as gone. A cell still holding a prop keeps its tile: the
        // box is what was hit, not the cat, and an iced cat stays put until it thaws.
        toDestroy.forEach { p ->
            val spawn = specialsToSpawn[p]
            if (spawn != null) {
                grid[p.row][p.col] = spawn
            } else {
                val t = grid[p.row][p.col]
                if (t != null && t.obstacle == Obstacle.NONE) grid[p.row][p.col] = null
            }
        }

        _state.update { s ->
            val newScore = s.score + baseScore
            val newProgress = when (config?.goal) {
                is LevelGoal.ReachScore -> newScore
                is LevelGoal.CollectTiles -> s.goalProgress + collectedTiles
                is LevelGoal.ClearObstacles -> s.goalProgress + obstaclesCleared
                null -> newScore
            }
            val won = newProgress >= s.goalTarget && !s.isWon
            if (won) _events.tryEmit(GameEvent.Win)
            s.copy(score = newScore, goalProgress = newProgress, grid = copyGrid(grid), isWon = won)
        }

        delay(220L)

        val filledGrid = GravityProcessor.apply(grid, currentBoardMask)
        for (r in filledGrid.indices) filledGrid[r].copyInto(grid[r])

        _state.update { s -> s.copy(grid = copyGrid(grid)) }

        delay(280L)

        // Chain reactions are cascades, so from here on super cats are off limits.
        val nextMatches = MatchDetector.findMatches(grid, includeSpecials = false)
        if (nextMatches.isNotEmpty()) {
            processMatches(grid, nextMatches, cascadeMultiplier + 1, activateSpecials = false)
        } else if (!_state.value.isWon && !_state.value.isLost && !MatchDetector.hasAnyValidMove(grid)) {
            autoShuffleDeadlock(grid)
        }
    }

    /**
     * Applies one wave of damage to every prop the blast touched.
     *
     * The rules differ per prop on purpose, and each difference is something the player
     * can feel: a box crumples from a match *beside* it, so you never have to land a
     * match exactly on top of one. Ice only melts when the cat inside is part of the
     * match, which is what makes an iced cat a puzzle rather than a nuisance.
     *
     * @return how many props were cleared outright, for the "clear the obstacles" goal.
     */
    private fun damageObstacles(
        grid: Array<Array<Tile?>>,
        toDestroy: Set<Position>,
        adjacentPositions: Set<Position>,
    ): Int {
        var cleared = 0

        (toDestroy + adjacentPositions).forEach { p ->
            val tile = grid[p.row][p.col] ?: return@forEach
            if (tile.obstacle == Obstacle.NONE) return@forEach
            val isDirectHit = p in toDestroy

            when (tile.obstacle) {
                // Bruised by anything happening next door.
                Obstacle.CARDBOARD_BOX, Obstacle.CHATTY_PARROT -> {
                    val newHp = tile.obstacleHp - 1
                    if (newHp <= 0) {
                        _events.tryEmit(GameEvent.ObstacleCleared(p, tile.obstacle))
                        grid[p.row][p.col] = null
                        cleared++
                    } else {
                        _events.tryEmit(GameEvent.ObstacleHit(p, tile.obstacle, newHp))
                        grid[p.row][p.col] = tile.copy(obstacleHp = newHp, hitPulse = tile.hitPulse + 1)
                    }
                }

                // Melts only when the cat inside took part in the match.
                Obstacle.ICE -> {
                    if (!isDirectHit) return@forEach
                    val newHp = tile.obstacleHp - 1
                    if (newHp <= 0) {
                        _events.tryEmit(GameEvent.ObstacleCleared(p, Obstacle.ICE))
                        // The cat is freed, keeps its colour, and joins the board.
                        grid[p.row][p.col] = tile.copy(obstacle = Obstacle.NONE, obstacleHp = 1, hitPulse = tile.hitPulse + 1)
                        cleared++
                    } else {
                        _events.tryEmit(GameEvent.ObstacleHit(p, Obstacle.ICE, newHp))
                        grid[p.row][p.col] = tile.copy(obstacleHp = newHp, hitPulse = tile.hitPulse + 1)
                    }
                }

                // Popping a cucumber calms everyone it had spooked.
                Obstacle.SCARY_CUCUMBER -> {
                    if (!isDirectHit) return@forEach
                    _events.tryEmit(GameEvent.ObstacleCleared(p, Obstacle.SCARY_CUCUMBER))
                    grid[p.row][p.col] = null
                    cleared++
                    unscareAround(grid, p)
                }

                Obstacle.DOG, Obstacle.ROOMBA, Obstacle.YARN_BALL, Obstacle.COBWEB -> {
                    if (!isDirectHit) return@forEach
                    _events.tryEmit(GameEvent.ObstacleCleared(p, tile.obstacle))
                    grid[p.row][p.col] = null
                    cleared++
                }

                Obstacle.NONE -> Unit
            }
        }
        return cleared
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  END-OF-TURN PROP BEHAVIOUR
    // ═════════════════════════════════════════════════════════════════════════

    private fun processTurnEndObstacles() {
        val grid = copyGrid(_state.value.grid)
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        if (rows == 0 || cols == 0) return
        var fledObstacles = 0

        // 1. Fright wears off first, so a cucumber can re-apply it in the same pass and
        //    a cat next to one never gets a free turn of clarity.
        for (r in 0 until rows) for (c in 0 until cols) {
            val t = grid[r][c] ?: continue
            if (t.isScared) {
                val left = t.scaredTurns - 1
                grid[r][c] = if (left <= 0) t.copy(isScared = false, scaredTurns = 0)
                             else t.copy(scaredTurns = left)
            }
        }

        // 2. Cucumbers spook their four neighbours.
        for (r in 0 until rows) for (c in 0 until cols) {
            if (grid[r][c]?.obstacle != Obstacle.SCARY_CUCUMBER) continue
            NEIGHBOURS.forEach { (dr, dc) ->
                val nr = r + dr; val nc = c + dc
                if (nr in 0 until rows && nc in 0 until cols) {
                    val adj = grid[nr][nc]
                    if (adj != null && adj.obstacle == Obstacle.NONE) {
                        grid[nr][nc] = adj.copy(isScared = true, scaredTurns = SCARE_TURNS)
                    }
                }
            }
        }

        // 3. Roombas trundle one cell along their heading, shoving a cat out of the way.
        //    Collected first so a roomba that just moved is not moved twice in one turn.
        val roombas = mutableListOf<Position>()
        for (r in 0 until rows) for (c in 0 until cols) {
            if (grid[r][c]?.obstacle == Obstacle.ROOMBA) roombas.add(Position(r, c))
        }
        roombas.forEach { p -> driveRoomba(grid, p) }

        // 4. Parrots and dogs count down.
        for (r in 0 until rows) for (c in 0 until cols) {
            val tile = grid[r][c] ?: continue
            when (tile.obstacle) {
                Obstacle.CHATTY_PARROT -> {
                    val timer = tile.turnTimer - 1
                    if (timer <= 0) {
                        shuffleAround(grid, Position(r, c))
                        _events.tryEmit(GameEvent.ParrotChirped(Position(r, c)))
                        grid[r][c] = tile.copy(turnTimer = PARROT_PERIOD)
                    } else {
                        grid[r][c] = tile.copy(turnTimer = timer)
                    }
                }
                Obstacle.DOG -> {
                    val timer = tile.turnTimer - 1
                    val prize = nearestSpecial(grid, Position(r, c))
                    if (timer <= 0) {
                        if (prize != null) {
                            grid[prize.row][prize.col] = null
                            _events.tryEmit(GameEvent.DogStoleBooster(Position(r, c), prize))
                            grid[r][c] = null          // the thief runs off with the loot
                            // It left the board, so a "clear the obstacles" level must
                            // count it — otherwise a dog that gets away makes the level
                            // impossible through no fault of the player.
                            fledObstacles++
                        } else {
                            // Nothing worth stealing — the dog sulks and starts over
                            // instead of vanishing for free.
                            grid[r][c] = tile.copy(turnTimer = DOG_PERIOD)
                        }
                    } else {
                        grid[r][c] = tile.copy(turnTimer = timer)
                    }
                }
                else -> Unit
            }
        }

        _state.update { s ->
            if (fledObstacles > 0 && currentLevelConfig?.goal is LevelGoal.ClearObstacles) {
                val progress = s.goalProgress + fledObstacles
                val won = progress >= s.goalTarget && !s.isWon
                if (won) _events.tryEmit(GameEvent.Win)
                s.copy(grid = grid, goalProgress = progress, isWon = won)
            } else {
                s.copy(grid = grid)
            }
        }
    }

    /**
     * One roomba step. It bulldozes into the next cell, pushing the cat there back into
     * the cell it just left. Anything it cannot push — the board edge, a cut-out, another
     * prop — makes it turn around, which is exactly how a real one behaves.
     */
    private fun driveRoomba(grid: Array<Array<Tile?>>, at: Position) {
        val tile = grid[at.row][at.col] ?: return
        val rows = grid.size
        val cols = grid[0].size

        repeat(2) { attempt ->
            val (dr, dc) = DIRECTIONS[tile.moveDir.mod(DIRECTIONS.size)]
            val nr = at.row + dr
            val nc = at.col + dc
            val ahead = if (nr in 0 until rows && nc in 0 until cols) grid[nr][nc] else null

            if (ahead != null && ahead.obstacle == Obstacle.NONE) {
                grid[nr][nc] = tile
                grid[at.row][at.col] = ahead
                _events.tryEmit(GameEvent.RoombaMoved(at, Position(nr, nc)))
                return
            }
            // Blocked: spin 180° and, on the first attempt only, try again this turn.
            grid[at.row][at.col] = tile.copy(moveDir = (tile.moveDir + 2).mod(DIRECTIONS.size))
            if (attempt == 1) return
        }
    }

    /** Parrot mischief: the four neighbours swap colours among themselves. */
    private fun shuffleAround(grid: Array<Array<Tile?>>, at: Position) {
        val rows = grid.size
        val cols = grid[0].size
        val victims = NEIGHBOURS.mapNotNull { (dr, dc) ->
            val nr = at.row + dr; val nc = at.col + dc
            if (nr in 0 until rows && nc in 0 until cols) {
                val t = grid[nr][nc]
                if (t != null && t.obstacle == Obstacle.NONE) Position(nr, nc) else null
            } else null
        }
        if (victims.size < 2) return
        val types = victims.map { grid[it.row][it.col]!!.type }.shuffled()
        victims.forEachIndexed { i, p ->
            grid[p.row][p.col] = grid[p.row][p.col]!!.copy(type = types[i])
        }
    }

    /** The booster the dog has its eye on: the closest one, so the threat reads clearly. */
    private fun nearestSpecial(grid: Array<Array<Tile?>>, from: Position): Position? {
        var best: Position? = null
        var bestDist = Int.MAX_VALUE
        for (r in grid.indices) for (c in grid[r].indices) {
            val t = grid[r][c] ?: continue
            if (t.special == SpecialEffect.NONE) continue
            val d = abs(r - from.row) + abs(c - from.col)
            if (d < bestDist) { bestDist = d; best = Position(r, c) }
        }
        return best
    }

    private fun unscareAround(grid: Array<Array<Tile?>>, at: Position) {
        NEIGHBOURS.forEach { (dr, dc) ->
            val r = at.row + dr; val c = at.col + dc
            if (r in grid.indices && c in grid[r].indices) {
                val t = grid[r][c]
                if (t != null && t.isScared) grid[r][c] = t.copy(isScared = false, scaredTurns = 0)
            }
        }
    }

    // ═════════════════════════════════════════════════════════════════════════

    private suspend fun autoShuffleDeadlock(grid: Array<Array<Tile?>>) {
        if (_state.value.isWon || _state.value.isLost) return
        _events.tryEmit(GameEvent.Deadlock)
        delay(400L)

        val tiles = mutableListOf<Tile>()
        for (r in grid.indices) for (c in grid[r].indices) {
            val t = grid[r][c] ?: continue
            if (t.obstacle == Obstacle.NONE) tiles.add(t)
        }
        if (tiles.isEmpty()) return

        var attempts = 0
        do {
            tiles.shuffle()
            var index = 0
            for (r in grid.indices) for (c in grid[r].indices) {
                val t = grid[r][c]
                if (t != null && t.obstacle == Obstacle.NONE) grid[r][c] = tiles[index++]
            }
            attempts++
        } while ((MatchDetector.findMatches(grid).isNotEmpty() || !MatchDetector.hasAnyValidMove(grid)) && attempts < 50)

        _state.update { it.copy(grid = copyGrid(grid)) }
    }

    fun addMoves(count: Int = 5) {
        _state.update { it.copy(movesLeft = it.movesLeft + count, isLost = false) }
    }

    /** Booster hammer: an explicit player action, so specials it touches do fire. */
    suspend fun destroySingleTile(pos: Position) {
        val current = _state.value
        if (current.isProcessing) return
        _state.update { it.copy(isProcessing = true) }
        val grid = copyGrid(current.grid)
        executeCascade(grid, setOf(pos), cascadeMultiplier = 1, activateSpecials = true)
        _state.update { it.copy(isProcessing = false) }
    }

    suspend fun shuffleBoard() {
        val current = _state.value
        if (current.isProcessing) return
        _state.update { it.copy(isProcessing = true) }
        var grid: Array<Array<Tile?>>
        var attempts = 0
        do {
            grid = BoardGenerator.generate(currentLevelConfig)
            attempts++
        } while (!MatchDetector.hasAnyValidMove(grid) && attempts < 10)
        _state.update { it.copy(grid = grid, isProcessing = false) }
    }

    private fun isAdjacent(a: Position, b: Position): Boolean =
        (a.row == b.row && abs(a.col - b.col) == 1) ||
        (a.col == b.col && abs(a.row - b.row) == 1)

    private fun swapInGrid(grid: Array<Array<Tile?>>, a: Position, b: Position) {
        val tmp = grid[a.row][a.col]
        grid[a.row][a.col] = grid[b.row][b.col]
        grid[b.row][b.col] = tmp
    }

    private fun copyGrid(grid: Array<Array<Tile?>>): Array<Array<Tile?>> =
        Array(grid.size) { r -> grid[r].copyOf() }
}

/** Right, down, left, up — the roomba's heading indexes straight into this. */
private val DIRECTIONS = listOf(0 to 1, 1 to 0, 0 to -1, -1 to 0)

/** The four orthogonal neighbours, used by every "next door" rule on the board. */
private val NEIGHBOURS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

/**
 * Game state snapshot.
 * Marked @Stable for Compose Smart Skipping.
 */
@androidx.compose.runtime.Stable
data class GameState(
    val grid: Array<Array<Tile?>> = emptyArray(),
    val boardMask: Array<BooleanArray>? = null,
    val movesLeft: Int = 30,
    val totalMoves: Int = 30,
    val score: Int = 0,
    val goalProgress: Int = 0,
    val goalTarget: Int = 50,
    val levelNumber: Int = 1,
    val worldName: String = "🏡 Уютный Дом",
    val selectedPos: Position? = null,
    val isProcessing: Boolean = false,
    val isWon: Boolean = false,
    val isLost: Boolean = false,
)

/**
 * One-off game events emitted during turn processing.
 */
sealed interface GameEvent {
    data class TilesDestroyed(
        val positions: Set<Position>,
        val points: Int,
        val types: Map<Position, TileType> = emptyMap(),
    ) : GameEvent
    /** A super cat just went off — always because of something the player did. */
    data class SpecialActivated(val effect: SpecialEffect, val position: Position) : GameEvent
    /** A super cat was just earned and is sitting on the board waiting. */
    data class SpecialCreated(val effect: SpecialEffect, val position: Position) : GameEvent
    /** Two super cats were swapped into each other. */
    data class ComboActivated(val a: SpecialEffect, val b: SpecialEffect, val position: Position) : GameEvent
    data class ObstacleHit(val position: Position, val obstacle: Obstacle, val hpLeft: Int) : GameEvent
    data class ObstacleCleared(val position: Position, val obstacle: Obstacle) : GameEvent
    data class RoombaMoved(val from: Position, val to: Position) : GameEvent
    data class ParrotChirped(val position: Position) : GameEvent
    data class DogStoleBooster(val dog: Position, val stolen: Position) : GameEvent
    data class CascadeCombo(val multiplier: Int) : GameEvent
    data class ScreenShake(val intensity: Float) : GameEvent
    data class InvalidSwap(val from: Position, val to: Position) : GameEvent
    object Win : GameEvent
    object Lose : GameEvent
    object Deadlock : GameEvent
}
