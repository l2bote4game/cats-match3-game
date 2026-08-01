package com.example.catsmatch_3meowquest.engine

import com.example.catsmatch_3meowquest.engine.model.Position
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import com.example.catsmatch_3meowquest.engine.model.Tile
import com.example.catsmatch_3meowquest.engine.model.TileType

/**
 * Resolves the effect of special tiles (LINE, BOMB, RAINBOW) and combo swaps.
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
                    val targetType = swapTarget ?: tile.type
                    val result = mutableSetOf<Position>()
                    val matching = mutableListOf<Position>()
                    for (r in 0 until rows) for (c in 0 until cols) {
                        if (grid[r][c]?.type == targetType || grid[r][c]?.special != SpecialEffect.NONE) {
                            matching.add(Position(r, c))
                        }
                    }
                    result.addAll(matching.shuffled().take(9))
                    result.add(pos)
                    result
                }
                SpecialEffect.HUNTER -> {
                    val result = mutableSetOf<Position>()
                    var target: Position? = null
                    // Find an obstacle position if available
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            if (grid[r][c]?.obstacle != com.example.catsmatch_3meowquest.engine.model.Obstacle.NONE) {
                                target = Position(r, c)
                                break
                            }
                        }
                        if (target != null) break
                    }
                    if (target != null) result.add(target) else {
                        // Random position fallback
                        val randomR = (0 until rows).random()
                        val randomC = (0 until cols).random()
                        result.add(Position(randomR, randomC))
                    }
                    result.add(pos)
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
            // Electro + Electro → destroy entire board
            specials.count { it == SpecialEffect.ELECTRO } == 2 -> {
                (0 until rows).flatMap { r -> (0 until cols).map { c -> Position(r, c) } }.toSet()
            }
            // Electro + Line → clear every row/col of the target type
            SpecialEffect.ELECTRO in specials && (SpecialEffect.LINE_H in specials || SpecialEffect.LINE_V in specials) -> {
                val targetType = if (tileA.special == SpecialEffect.ELECTRO) tileB.type else tileA.type
                val allOfType  = mutableSetOf<Position>()
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (grid[r][c]?.type == targetType) {
                        allOfType.add(Position(r, c))
                        (0 until cols).forEach { cc -> allOfType.add(Position(r, cc)) }
                        (0 until rows).forEach { rr -> allOfType.add(Position(rr, c)) }
                    }
                }
                allOfType
            }
            // Electro + Bomb → turn all tiles of type into 3x3 explosions
            SpecialEffect.ELECTRO in specials && SpecialEffect.BOMB in specials -> {
                val targetType = if (tileA.special == SpecialEffect.ELECTRO) tileB.type else tileA.type
                val result = mutableSetOf<Position>()
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (grid[r][c]?.type == targetType) {
                        result.add(Position(r, c))
                        for (dr in -1..1) for (dc in -1..1) {
                            val nr = r + dr; val nc = c + dc
                            if (nr in 0 until rows && nc in 0 until cols) result.add(Position(nr, nc))
                        }
                    }
                }
                result
            }
            // Electro + Regular Tile -> destroy all of that type
            SpecialEffect.ELECTRO in specials -> {
                val targetType = if (tileA.special == SpecialEffect.ELECTRO) tileB.type else tileA.type
                val result = mutableSetOf<Position>()
                result.add(a)
                result.add(b)
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (grid[r][c]?.type == targetType) result.add(Position(r, c))
                }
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
            // Line + Line (or Line_H / Line_V combination) → full cross (row + column)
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
}
