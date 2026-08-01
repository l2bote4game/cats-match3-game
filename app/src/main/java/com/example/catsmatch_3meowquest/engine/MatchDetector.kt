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
 */
object MatchDetector {

    fun findMatches(grid: Array<Array<Tile?>>): List<MatchGroup> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        val groups = mutableListOf<MatchGroup>()

        // Horizontal runs
        for (r in 0 until rows) {
            var c = 0
            while (c < cols) {
                val type = grid[r][c]?.type ?: run { c++; continue }
                var end = c + 1
                while (end < cols && grid[r][end]?.type == type) end++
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
                val type = grid[r][c]?.type ?: run { r++; continue }
                var end = r + 1
                while (end < rows && grid[end][c]?.type == type) end++
                val runLen = end - r
                if (runLen >= 3) {
                    val positions = (r until end).map { Position(it, c) }.toSet()
                    groups.add(MatchGroup(positions, specialForRun(runLen, horizontal = false), Position(r + runLen / 2, c)))
                }
                r = end
            }
        }

        // 2x2 square matches (Hunter Cat creation)
        for (r in 0 until rows - 1) {
            for (c in 0 until cols - 1) {
                val type = grid[r][c]?.type ?: continue
                if (grid[r][c + 1]?.type == type &&
                    grid[r + 1][c]?.type == type &&
                    grid[r + 1][c + 1]?.type == type) {
                    val positions = setOf(Position(r, c), Position(r, c + 1), Position(r + 1, c), Position(r + 1, c + 1))
                    groups.add(MatchGroup(positions, SpecialEffect.HUNTER, Position(r, c)))
                }
            }
        }

        return mergeGroups(groups)
    }

    /** Returns true if any swap between adjacent tiles would create a match */
    fun hasAnyValidMove(grid: Array<Array<Tile?>>): Boolean {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                // Try swap right
                if (c + 1 < cols) {
                    swap(grid, r, c, r, c + 1)
                    val found = findMatches(grid).isNotEmpty()
                    swap(grid, r, c, r, c + 1)
                    if (found) return true
                }
                // Try swap down
                if (r + 1 < rows) {
                    swap(grid, r, c, r + 1, c)
                    val found = findMatches(grid).isNotEmpty()
                    swap(grid, r, c, r + 1, c)
                    if (found) return true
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
            var combinedPositions = groups[i].positions.toMutableSet()
            var combinedSpecial   = groups[i].specialEffect
            var combinedPivot     = groups[i].pivot

            for (j in (i + 1) until groups.size) {
                if (!visited[j] && combinedPositions.intersect(groups[j].positions).isNotEmpty()) {
                    combinedPositions.addAll(groups[j].positions)
                    visited[j] = true
                    // L/T shape → BOMB if merging two runs
                    if (combinedSpecial == SpecialEffect.NONE || combinedSpecial == SpecialEffect.LINE_H || combinedSpecial == SpecialEffect.LINE_V) {
                        combinedSpecial = SpecialEffect.BOMB
                    }
                }
            }
            merged.add(MatchGroup(combinedPositions, combinedSpecial, combinedPivot))
        }
        return merged
    }
}
