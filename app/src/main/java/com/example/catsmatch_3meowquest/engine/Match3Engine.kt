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

/**
 * Core Match-3 Game Engine State Machine.
 * Manages player turns, match detection, special combo explosions, and gravity cascades.
 */
class Match3Engine {

    private val _state = MutableStateFlow(GameState(grid = BoardGenerator.generate()))
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 32)
    val events = _events.asSharedFlow()

    companion object {
        const val SWAP_ANIM_MS    = 200L
        const val DESTROY_ANIM_MS = 250L
        const val FALL_ANIM_MS    = 300L
    }

    private var currentBoardMask: Array<BooleanArray>? = null
    private var currentLevelConfig: com.example.catsmatch_3meowquest.engine.model.LevelConfig? = null

    /** Initialize or reset the board for specific level */
    fun newGame(levelNumber: Int = 1) {
        val config = LevelRepository.getLevel(levelNumber)
        currentLevelConfig = config
        currentBoardMask = config.boardMask
        val grid = BoardGenerator.generate(config)
        val targetGoal = when (val g = config.goal) {
            is LevelGoal.ReachScore -> g.targetScore
            is LevelGoal.CollectTiles -> g.count
            is LevelGoal.ClearObstacles -> config.initialObstacles.size.coerceAtLeast(1)
        }
        _state.value = GameState(
            grid         = grid,
            movesLeft    = config.movesAllowed,
            totalMoves   = config.movesAllowed,
            goalProgress = 0,
            goalTarget   = targetGoal,
            levelNumber  = config.levelNumber,
            worldName    = config.worldName,
        )
    }

    /** Player taps a tile */
    suspend fun onTileSelected(pos: Position) {
        val current = _state.value
        if (current.isProcessing || current.isWon || current.isLost) return

        val tilePos = current.grid[pos.row][pos.col]

        // Obstacles (boxes, ice, yarn, etc.) CANNOT be moved or swapped by player!
        if (tilePos?.obstacle != Obstacle.NONE) {
            _state.update { it.copy(selectedPos = null) }
            return
        }

        val selected = current.selectedPos
        val tileSelected = if (selected != null) current.grid[selected.row][selected.col] else null

        if (tileSelected?.obstacle != Obstacle.NONE) {
            _state.update { it.copy(selectedPos = pos) }
            return
        }

        when {
            selected == null -> {
                _state.update { it.copy(selectedPos = pos) }
            }
            selected == pos -> {
                _state.update { it.copy(selectedPos = null) }
            }
            isAdjacent(selected, pos) -> {
                _state.update { it.copy(selectedPos = null, isProcessing = true) }
                attemptSwap(selected, pos)
            }
            else -> {
                _state.update { it.copy(selectedPos = pos) }
            }
        }
    }

    private suspend fun attemptSwap(from: Position, to: Position) {
        val grid = copyGrid(_state.value.grid)

        val tileA = grid[from.row][from.col]
        val tileB = grid[to.row][to.col]

        val isSpecialA = tileA?.special != SpecialEffect.NONE
        val isSpecialB = tileB?.special != SpecialEffect.NONE

        if (isSpecialA || isSpecialB) {
            swapInGrid(grid, from, to)
            _state.update { it.copy(grid = copyGrid(grid)) }
            delay(SWAP_ANIM_MS)
            val toDestroy = SpecialTileResolver.resolveCombo(grid, from, to)
            executeCascade(grid, toDestroy, emptyMap(), cascadeMultiplier = 1)
        } else {
            swapInGrid(grid, from, to)
            val matches = MatchDetector.findMatches(grid)
            if (matches.isEmpty()) {
                // Invalid swap: Keep grid intact in state, deselect, and emit InvalidSwap event for RED SHAKE highlight!
                _state.update { it.copy(isProcessing = false, selectedPos = null) }
                _events.tryEmit(GameEvent.InvalidSwap(from, to))
                return
            }
            // Valid swap: update grid state and process matches
            _state.update { it.copy(grid = copyGrid(grid)) }
            delay(SWAP_ANIM_MS)
            processMatches(grid, matches, cascadeMultiplier = 1)
        }

        // Decrement moves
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

    private suspend fun processMatches(
        grid: Array<Array<Tile?>>,
        matches: List<MatchGroup>,
        cascadeMultiplier: Int,
    ) {
        val allPositions = mutableSetOf<Position>()
        val specialsToSpawn = mutableMapOf<Position, Tile>()

        matches.forEach { group ->
            val resolved = SpecialTileResolver.resolve(grid, group.positions)
            allPositions.addAll(resolved)

            group.pivot?.let { pivot ->
                if (group.specialEffect != SpecialEffect.NONE) {
                    val tileType = grid[pivot.row][pivot.col]?.type ?: TileType.random()
                    specialsToSpawn[pivot] = Tile(type = tileType, special = group.specialEffect)
                    _events.tryEmit(GameEvent.SpecialActivated(group.specialEffect, pivot))
                }
            }
        }

        executeCascade(grid, allPositions, specialsToSpawn, cascadeMultiplier)
    }

    private suspend fun executeCascade(
        grid: Array<Array<Tile?>>,
        toDestroy: Set<Position>,
        specialsToSpawn: Map<Position, Tile> = emptyMap(),
        cascadeMultiplier: Int,
    ) {
        if (toDestroy.isEmpty()) return

        val baseScore = toDestroy.size * 10 * cascadeMultiplier
        _events.tryEmit(GameEvent.TilesDestroyed(toDestroy, baseScore))
        _events.tryEmit(GameEvent.ScreenShake(intensity = (toDestroy.size / 5f).coerceIn(0.2f, 1f)))
        if (cascadeMultiplier > 1) _events.tryEmit(GameEvent.CascadeCombo(cascadeMultiplier))

        val config = currentLevelConfig
        val targetTypeForCollect = (config?.goal as? LevelGoal.CollectTiles)?.type

        val collectedTiles = if (targetTypeForCollect != null) {
            toDestroy.count { p -> grid[p.row][p.col]?.type == targetTypeForCollect }
        } else 0

        val obstaclesCleared = toDestroy.count { p ->
            val obs = grid[p.row][p.col]?.obstacle
            obs != null && obs != Obstacle.NONE
        }

        // Phase 1: Mark destroyed tiles as null (except pivots spawning special tiles)
        toDestroy.forEach { p ->
            if (p in specialsToSpawn) {
                grid[p.row][p.col] = specialsToSpawn[p]
            } else {
                grid[p.row][p.col] = null
            }
        }

        // Update state with popping null cells so Explosion Burst displays on screen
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

        // 220ms delay so popping tiles shrink and vanish with pop animation
        delay(220L)

        // Phase 2: Apply gravity fill to drop upper tiles into empty slots
        val filledGrid = GravityProcessor.apply(grid, currentBoardMask)
        for (r in filledGrid.indices) filledGrid[r].copyInto(grid[r])

        _state.update { s ->
            s.copy(grid = copyGrid(grid))
        }

        // 280ms delay so player sees tiles slide down smoothly from above
        delay(280L)

        // Phase 3: Check for chain reaction cascades
        val nextMatches = MatchDetector.findMatches(grid)
        if (nextMatches.isNotEmpty()) {
            processMatches(grid, nextMatches, cascadeMultiplier + 1)
        } else {
            if (!_state.value.isWon && !_state.value.isLost && !MatchDetector.hasAnyValidMove(grid)) {
                autoShuffleDeadlock(grid)
            }
        }
    }

    private suspend fun autoShuffleDeadlock(grid: Array<Array<Tile?>>) {
        if (_state.value.isWon || _state.value.isLost) return
        _events.tryEmit(GameEvent.Deadlock)
        delay(400L)

        val tiles = mutableListOf<Tile>()
        for (r in grid.indices) {
            for (c in grid[0].indices) {
                grid[r][c]?.let { tiles.add(it) }
            }
        }

        if (tiles.isEmpty()) return

        var attempts = 0
        do {
            tiles.shuffle()
            var index = 0
            for (r in grid.indices) {
                for (c in grid[0].indices) {
                    if (grid[r][c] != null) {
                        grid[r][c] = tiles[index++]
                    }
                }
            }
            attempts++
        } while ((MatchDetector.findMatches(grid).isNotEmpty() || !MatchDetector.hasAnyValidMove(grid)) && attempts < 50)

        _state.update { it.copy(grid = copyGrid(grid)) }
    }

    fun addMoves(count: Int = 5) {
        _state.update { it.copy(movesLeft = it.movesLeft + count, isLost = false) }
    }

    suspend fun destroySingleTile(pos: Position) {
        val current = _state.value
        if (current.isProcessing) return
        _state.update { it.copy(isProcessing = true) }
        val grid = copyGrid(current.grid)
        executeCascade(grid, setOf(pos), cascadeMultiplier = 1)
        _state.update { it.copy(isProcessing = false) }
    }

    suspend fun shuffleBoard() {
        val current = _state.value
        if (current.isProcessing) return
        _state.update { it.copy(isProcessing = true) }
        var grid: Array<Array<Tile?>>
        var attempts = 0
        do {
            grid = BoardGenerator.generate()
            attempts++
        } while (!MatchDetector.hasAnyValidMove(grid) && attempts < 10)
        _state.update { it.copy(grid = grid, isProcessing = false) }
    }

    private fun isAdjacent(a: Position, b: Position): Boolean =
        (a.row == b.row && Math.abs(a.col - b.col) == 1) ||
        (a.col == b.col && Math.abs(a.row - b.row) == 1)

    private fun swapInGrid(grid: Array<Array<Tile?>>, a: Position, b: Position) {
        val tmp = grid[a.row][a.col]
        grid[a.row][a.col] = grid[b.row][b.col]
        grid[b.row][b.col] = tmp
    }

    private fun copyGrid(grid: Array<Array<Tile?>>): Array<Array<Tile?>> =
        Array(grid.size) { r -> grid[r].copyOf() }
}

/**
 * Game state snapshot.
 * Marked @Stable for Compose Smart Skipping.
 */
@androidx.compose.runtime.Stable
data class GameState(
    val grid: Array<Array<Tile?>> = emptyArray(),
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
    data class TilesDestroyed(val positions: Set<Position>, val points: Int) : GameEvent
    data class SpecialActivated(val effect: SpecialEffect, val position: Position) : GameEvent
    data class CascadeCombo(val multiplier: Int) : GameEvent
    data class ScreenShake(val intensity: Float) : GameEvent
    data class InvalidSwap(val from: Position, val to: Position) : GameEvent
    object Win : GameEvent
    object Lose : GameEvent
    object Deadlock : GameEvent
}
