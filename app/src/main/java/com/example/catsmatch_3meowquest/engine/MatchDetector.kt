package com.example.catsmatch_3meowquest.engine

import com.example.catsmatch_3meowquest.engine.model.Position
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import com.example.catsmatch_3meowquest.engine.model.Tile

/**
 * Result of a match scan.
 *
 * @param positions   All board positions involved in this match group.
 * @param specialEffect   If applicable, the special tile that should be created at [pivot].
 * @param pivot       Where to place the newly-created special tile (the tile the player dragged).
 */
data class MatchGroup(
    val positions: Set<Position>,
    val specialEffect: SpecialEffect = SpecialEffect.NONE,
    val pivot: Position? = null,
)

/**
 * Scans the board for all horizontal and vertical matches of 3 or more.
 * Returns the list of distinct match groups (can overlap – handled by caller).
 *
 * ## Why cascades ignore super cats
 *
 * A super cat the player has earned is theirs to spend. If a cascade happened to drop
 * three of the same colour on top of one, the old code swallowed the super cat for a
 * handful of points and the player never even saw it happen. So the cascade scan runs
 * with [includeSpecials] = false: a super cat is simply invisible to it, like a wall.
 * The player's own move still sees it normally, which is the only way it can go off.
 */
object MatchDetector {

    fun findMatches(
        grid: Array<Array<Tile?>>,
        includeSpecials: Boolean = true,
    ): List<MatchGroup> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        val groups = mutableListOf<MatchGroup>()

        fun colourAt(r: Int, c: Int) = matchColour(grid[r][c], includeSpecials)

        // Horizontal runs
        for (r in 0 until rows) {
            var c = 0
            while (c < cols) {
                val type = colourAt(r, c) ?: run { c++; continue }
                var end = c + 1
                while (end < cols && colourAt(r, end) == type) end++
                val runLen = end - c
                if (runLen >= 3) {
                    val positions = (c until end).map { Position(r, it) }.toSet()
                    groups.add(MatchGroup(positions, specialForRun(runLen, horizontal = true), Position(r, c + runLen / 2)))
                }
                c = end
            }
        }

        // Vertical runs
        for (c in 0 until cols) {
            var r = 0
            while (r < rows) {
                val type = colourAt(r, c) ?: run { r++; continue }
                var end = r + 1
                while (end < rows && colourAt(end, c) == type) end++
                val runLen = end - r
                if (runLen >= 3) {
                    val positions = (r until end).map { Position(it, c) }.toSet()
                    groups.add(MatchGroup(positions, specialForRun(runLen, horizontal = false), Position(r + runLen / 2, c)))
                }
                r = end
            }
        }

        // 2×2 square → Hunter Cat
        for (r in 0 until rows - 1) {
            for (c in 0 until cols - 1) {
                val t1 = colourAt(r, c) ?: continue
                if (colourAt(r, c + 1) == t1 && colourAt(r + 1, c) == t1 && colourAt(r + 1, c + 1) == t1) {
                    val squarePositions = setOf(
                        Position(r, c), Position(r, c + 1),
                        Position(r + 1, c), Position(r + 1, c + 1),
                    )
                    groups.add(MatchGroup(squarePositions, SpecialEffect.HUNTER, Position(r, c)))
                }
            }
        }

        return mergeGroups(groups)
    }

    /**
     * The colour this tile contributes to a run, or null when it cannot be part of one:
     * an empty cell, a solid prop (box, roomba, dog…), a cat hiding from a cucumber, or —
     * during a cascade — a super cat the player has not spent yet.
     */
    private fun matchColour(tile: Tile?, includeSpecials: Boolean) = when {
        tile == null -> null
        !tile.isMatchable -> null
        !includeSpecials && tile.special != SpecialEffect.NONE -> null
        else -> tile.type
    }

    /** Returns true if any swap between adjacent tiles would create a match */
    fun hasAnyValidMove(grid: Array<Array<Tile?>>): Boolean {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                // A cut-out cell holds no tile, and a locked cell cannot be dragged, so
                // neither can be half of a legal swap. Counting them would make a shaped
                // or heavily blocked board look playable when it is not.
                val here = grid[r][c] ?: continue
                if (here.isLocked) continue

                // Holding a super cat is always a move: swapping it anywhere fires it.
                if (here.special != SpecialEffect.NONE) return true

                if (c + 1 < cols) {
                    val other = grid[r][c + 1]
                    if (other != null && !other.isLocked) {
                        swap(grid, r, c, r, c + 1)
                        val found = findMatches(grid).isNotEmpty()
                        swap(grid, r, c, r, c + 1)
                        if (found) return true
                    }
                }
                if (r + 1 < rows) {
                    val other = grid[r + 1][c]
                    if (other != null && !other.isLocked) {
                        swap(grid, r, c, r + 1, c)
                        val found = findMatches(grid).isNotEmpty()
                        swap(grid, r, c, r + 1, c)
                        if (found) return true
                    }
                }
            }
        }
        return false
    }

    private fun swap(grid: Array<Array<Tile?>>, r1: Int, c1: Int, r2: Int, c2: Int) {
        val tmp = grid[r1][c1]
        grid[r1][c1] = grid[r2][c2]
        grid[r2][c2] = tmp
    }

    private fun specialForRun(len: Int, horizontal: Boolean): SpecialEffect = when {
        len >= 5 -> SpecialEffect.ELECTRO
        len == 4 -> if (horizontal) SpecialEffect.LINE_H else SpecialEffect.LINE_V
        else     -> SpecialEffect.NONE
    }

    /**
     * Merges groups that share at least one position (L/T shapes) into a single group,
     * assigning BOMB as the special effect.
     */
    private fun mergeGroups(groups: List<MatchGroup>): List<MatchGroup> {
        if (groups.isEmpty()) return emptyList()
        val merged = mutableListOf<MatchGroup>()
        val visited = BooleanArray(groups.size)

        for (i in groups.indices) {
            if (visited[i]) continue
            val combinedPositions = groups[i].positions.toMutableSet()
            var combinedSpecial   = groups[i].specialEffect
            val combinedPivot     = groups[i].pivot

            for (j in (i + 1) until groups.size) {
                if (!visited[j] && combinedPositions.intersect(groups[j].positions).isNotEmpty()) {
                    combinedPositions.addAll(groups[j].positions)
                    visited[j] = true
                    // Two runs crossing is an L or a T, which is worth a bomb — but an
                    // Electro (5-in-a-row) or a Hunter (2×2) already outranks a bomb and
                    // must not be demoted by a crossing three.
                    if (combinedSpecial == SpecialEffect.NONE ||
                        combinedSpecial == SpecialEffect.LINE_H ||
                        combinedSpecial == SpecialEffect.LINE_V
                    ) {
                        combinedSpecial = SpecialEffect.BOMB
                    }
                }
            }
            merged.add(MatchGroup(combinedPositions, combinedSpecial, combinedPivot))
        }
        return merged
    }
}
