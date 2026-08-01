package com.example.catsmatch_3meowquest.engine

import com.example.catsmatch_3meowquest.engine.model.Obstacle
import com.example.catsmatch_3meowquest.engine.model.Position
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import com.example.catsmatch_3meowquest.engine.model.Tile
import com.example.catsmatch_3meowquest.engine.model.TileType

/**
 * Resolves the effect of special tiles (LINE, BOMB, ELECTRO, HUNTER) and combo swaps.
 * Recursively resolves chain reactions if special explosions hit other special tiles on the board.
 */
object SpecialTileResolver {

    /**
     * Expand a set of initial destroyed positions to include secondary chain-reaction explosions
     * whenever an explosion touches another special tile on the board.
     */
    fun resolve(
        grid: Array<Array<Tile?>>,
        initialSeeds: Set<Position>,
        swapTarget: TileType? = null,
    ): Set<Position> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0

        val toDestroy = mutableSetOf<Position>()
        val processed = mutableSetOf<Position>()
        val queue     = ArrayDeque<Position>()

        initialSeeds.forEach {
            toDestroy.add(it)
            queue.add(it)
        }

        while (queue.isNotEmpty()) {
            val pos = queue.removeFirst()
            if (!processed.add(pos)) continue

            val tile = grid[pos.row][pos.col] ?: continue

            val newPositions: Set<Position> = when (tile.special) {
                SpecialEffect.LINE_H -> {
                    (0 until cols).map { c -> Position(pos.row, c) }.toSet()
                }
                SpecialEffect.LINE_V -> {
                    (0 until rows).map { r -> Position(r, pos.col) }.toSet()
                }
                SpecialEffect.BOMB -> {
                    val result = mutableSetOf<Position>()
                    for (dr in -1..1) for (dc in -1..1) {
                        val nr = pos.row + dr
                        val nc = pos.col + dc
                        if (nr in 0 until rows && nc in 0 until cols) result.add(Position(nr, nc))
                    }
                    result
                }
                SpecialEffect.ELECTRO -> {
                    // Electro Cat single activation: strikes 9 targets (4 priority obstacles + 5 random cats)
                    val result = mutableSetOf<Position>()
                    result.add(pos)
                    val obstacles = findPriorityObstacles(grid, limit = 4)
                    result.addAll(obstacles)
                    
                    val remainingSlots = (0 until rows).flatMap { r ->
                        (0 until cols).map { c -> Position(r, c) }
                    }.filter { it !in result && grid[it.row][it.col] != null }.shuffled()

                    result.addAll(remainingSlots.take(5))
                    result
                }
                SpecialEffect.HUNTER -> {
                    // The hunter sizes up the board, pounces on whatever is most in the
                    // way, and — because one pounce rarely finishes a job — lands a
                    // second on the next-worst thing.
                    val result = mutableSetOf<Position>()
                    result.add(pos)
                    val prey = findPriorityObstacles(grid, limit = 2)
                    result.addAll(prey)
                    if (prey.size < 2) {
                        val spare = (0 until rows).flatMap { r ->
                            (0 until cols).map { c -> Position(r, c) }
                        }.filter { it !in result && grid[it.row][it.col] != null }
                            .shuffled().take(2 - prey.size)
                        result.addAll(spare)
                    }
                    result
                }
                SpecialEffect.NONE -> emptySet()
            }

            newPositions.forEach { p ->
                if (toDestroy.add(p)) {
                    queue.add(p) // chain explosion if p has another special tile!
                }
            }
        }

        return toDestroy
    }

    /**
     * Handles special combo when TWO special tiles are swapped together,
     * or when a special tile is swapped with a regular tile.
     */
    fun resolveCombo(
        grid: Array<Array<Tile?>>,
        a: Position,
        b: Position,
    ): Set<Position> {
        val rows  = grid.size
        val cols  = if (rows > 0) grid[0].size else 0
        val tileA = grid[a.row][a.col] ?: return emptySet()
        val tileB = grid[b.row][b.col] ?: return emptySet()

        val specials = listOf(tileA.special, tileB.special)

        val comboResult = when {
            // ⚡️ Electro + ⚡️ Electro → destroy entire board
            specials.count { it == SpecialEffect.ELECTRO } == 2 -> {
                (0 until rows).flatMap { r -> (0 until cols).map { c -> Position(r, c) } }.toSet()
            }

            // ⚡️ Electro + Striped (LINE) → 6 lightnings turn random cats into Striped and detonate lines
            SpecialEffect.ELECTRO in specials && (SpecialEffect.LINE_H in specials || SpecialEffect.LINE_V in specials) -> {
                val result = mutableSetOf<Position>(a, b)
                val randomCats = (0 until rows).flatMap { r -> (0 until cols).map { c -> Position(r, c) } }
                    .filter { grid[it.row][it.col] != null }.shuffled().take(6)
                randomCats.forEach { target ->
                    result.add(target)
                    (0 until cols).forEach { c -> result.add(Position(target.row, c)) }
                    (0 until rows).forEach { r -> result.add(Position(r, target.col)) }
                }
                result
            }

            // ⚡️ Electro + Bomb → 6 lightnings turn random tiles into Bomb cats and detonate 3x3
            SpecialEffect.ELECTRO in specials && SpecialEffect.BOMB in specials -> {
                val result = mutableSetOf<Position>(a, b)
                val randomCats = (0 until rows).flatMap { r -> (0 until cols).map { c -> Position(r, c) } }
                    .filter { grid[it.row][it.col] != null }.shuffled().take(6)
                randomCats.forEach { target ->
                    for (dr in -1..1) for (dc in -1..1) {
                        val nr = target.row + dr; val nc = target.col + dc
                        if (nr in 0 until rows && nc in 0 until cols) result.add(Position(nr, nc))
                    }
                }
                result
            }

            // ⚡️ Electro + Hunter → turns 9 cats of most frequent color into Hunter cats & activates
            SpecialEffect.ELECTRO in specials && SpecialEffect.HUNTER in specials -> {
                val result = mutableSetOf<Position>(a, b)
                // find most frequent color
                val colorCounts = mutableMapOf<TileType, Int>()
                for (r in 0 until rows) for (c in 0 until cols) {
                    grid[r][c]?.type?.let { t -> colorCounts[t] = (colorCounts[t] ?: 0) + 1 }
                }
                val mostFrequent = colorCounts.maxByOrNull { it.value }?.key
                if (mostFrequent != null) {
                    val matching = (0 until rows).flatMap { r -> (0 until cols).map { c -> Position(r, c) } }
                        .filter { grid[it.row][it.col]?.type == mostFrequent }.take(9)
                    result.addAll(matching)
                    // Hunter effect for each matched target
                    val obstacles = findPriorityObstacles(grid, limit = matching.size)
                    result.addAll(obstacles)
                }
                result
            }

            // 🎯 Hunter + Striped → Hunter jumps to priority obstacle + clears line + destroys obstacle
            SpecialEffect.HUNTER in specials && (SpecialEffect.LINE_H in specials || SpecialEffect.LINE_V in specials) -> {
                val result = mutableSetOf<Position>(a, b)
                val target = findPriorityObstacles(grid, limit = 1).firstOrNull() ?: Position((a.row + b.row) / 2, (a.col + b.col) / 2)
                result.add(target)
                (0 until cols).forEach { c -> result.add(Position(target.row, c)) }
                (0 until rows).forEach { r -> result.add(Position(r, target.col)) }
                result
            }

            // 🎯 Hunter + Bomb → Hunter jumps to priority obstacle + 3x3 explosion + destroys obstacle
            SpecialEffect.HUNTER in specials && SpecialEffect.BOMB in specials -> {
                val result = mutableSetOf<Position>(a, b)
                val target = findPriorityObstacles(grid, limit = 1).firstOrNull() ?: Position((a.row + b.row) / 2, (a.col + b.col) / 2)
                result.add(target)
                for (dr in -1..1) for (dc in -1..1) {
                    val nr = target.row + dr; val nc = target.col + dc
                    if (nr in 0 until rows && nc in 0 until cols) result.add(Position(nr, nc))
                }
                result
            }

            // 🎯 Hunter + Hunter → Triple Hunter effect (3 priority obstacles)
            specials.count { it == SpecialEffect.HUNTER } == 2 -> {
                val result = mutableSetOf<Position>(a, b)
                val targets = findPriorityObstacles(grid, limit = 3)
                result.addAll(targets)
                result
            }

            // Bomb + Bomb → 5×5 mega-explosion
            specials.count { it == SpecialEffect.BOMB } == 2 -> {
                val centerR = (a.row + b.row) / 2
                val centerC = (a.col + b.col) / 2
                val result = mutableSetOf<Position>()
                for (dr in -2..2) for (dc in -2..2) {
                    val nr = centerR + dr; val nc = centerC + dc
                    if (nr in 0 until rows && nc in 0 until cols) result.add(Position(nr, nc))
                }
                result
            }

            // Line + Line → full cross (row + column)
            (SpecialEffect.LINE_H in specials || SpecialEffect.LINE_V in specials) &&
            (specials.count { it == SpecialEffect.LINE_H || it == SpecialEffect.LINE_V } == 2) -> {
                val result = mutableSetOf<Position>()
                (0 until cols).forEach { c -> result.add(Position(a.row, c)); result.add(Position(b.row, c)) }
                (0 until rows).forEach { r -> result.add(Position(r, a.col)); result.add(Position(r, b.col)) }
                result
            }

            // Bomb + Line → 3-row & 3-column cross explosion
            SpecialEffect.BOMB in specials && (SpecialEffect.LINE_H in specials || SpecialEffect.LINE_V in specials) -> {
                val centerR = if (tileA.special == SpecialEffect.BOMB) a.row else b.row
                val centerC = if (tileA.special == SpecialEffect.BOMB) a.col else b.col
                val result = mutableSetOf<Position>()
                for (dr in -1..1) {
                    val r = (centerR + dr).coerceIn(0, rows - 1)
                    for (c in 0 until cols) result.add(Position(r, c))
                }
                for (dc in -1..1) {
                    val c = (centerC + dc).coerceIn(0, cols - 1)
                    for (r in 0 until rows) result.add(Position(r, c))
                }
                result
            }
            else -> setOf(a, b)
        }

        // Expand any secondary special tiles touched by the combo explosion!
        return resolve(grid, comboResult)
    }

    /** Helper to locate highest priority obstacles to target */
    fun findPriorityObstacles(grid: Array<Array<Tile?>>, limit: Int): List<Position> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        val priorityMap = mutableListOf<Pair<Position, Int>>()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val t = grid[r][c] ?: continue
                val weight = when (t.obstacle) {
                    Obstacle.CARDBOARD_BOX -> 100 + t.obstacleHp * 10
                    Obstacle.CHATTY_PARROT -> 90
                    Obstacle.DOG -> 85
                    Obstacle.SCARY_CUCUMBER -> 80
                    Obstacle.ROOMBA -> 75
                    Obstacle.ICE -> 70
                    Obstacle.COBWEB -> 60
                    Obstacle.YARN_BALL -> 50
                    Obstacle.NONE -> 0
                }
                if (weight > 0) {
                    priorityMap.add(Position(r, c) to weight)
                }
            }
        }

        return priorityMap.sortedByDescending { it.second }.map { it.first }.take(limit)
    }
}
