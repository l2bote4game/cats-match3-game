package com.example.catsmatch_3meowquest.engine

import com.example.catsmatch_3meowquest.engine.model.LevelConfig
import com.example.catsmatch_3meowquest.engine.model.Obstacle
import com.example.catsmatch_3meowquest.engine.model.Position
import com.example.catsmatch_3meowquest.engine.model.Tile
import com.example.catsmatch_3meowquest.engine.model.TileType

/**
 * Generates the initial ROWS×COLS board without any pre-existing 3-in-a-row matches.
 *
 * Algorithm:
 *   For each cell (r, c) pick a random TileType; if it would complete a horizontal or
 *   vertical run of 3, pick a different type. Retry up to [MAX_ATTEMPTS] times, after
 *   which we fall back to any type (should be extremely rare).
 */
object BoardGenerator {

    const val ROWS = 6
    const val COLS = 6
    private const val MAX_ATTEMPTS = 20

    /**
     * Returns a [ROWS]×[COLS] grid (list of rows) with no pre-existing matches.
     * Each element in the inner list is a nullable Tile (null = empty cell, which
     * becomes valid after gravity fill).
     */
    fun generate(config: LevelConfig? = null): Array<Array<Tile?>> {
        var grid: Array<Array<Tile?>>
        var attempts = 0
        do {
            grid = generateInternal(config)
            attempts++
        } while (MatchDetector.findMatches(grid).isNotEmpty() && attempts < 50)
        return grid
    }

    private fun generateInternal(config: LevelConfig? = null): Array<Array<Tile?>> {
        val rows = config?.rows ?: ROWS
        val cols = config?.cols ?: COLS
        val grid = Array(rows) { arrayOfNulls<Tile>(cols) }
        val pool = config?.catPool ?: TileType.playable.toList()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (config?.boardMask != null && !config.boardMask[r][c]) {
                    grid[r][c] = null
                    continue
                }

                val pos = Position(r, c)
                val obstacle = config?.initialObstacles?.get(pos) ?: Obstacle.NONE

                val forbidden = mutableSetOf<TileType>()

                if (c >= 2 &&
                    grid[r][c - 1]?.type == grid[r][c - 2]?.type &&
                    grid[r][c - 1] != null
                ) {
                    grid[r][c - 1]?.type?.let { forbidden.add(it) }
                }

                if (r >= 2 &&
                    grid[r - 1][c]?.type == grid[r - 2][c]?.type &&
                    grid[r - 1][c] != null
                ) {
                    grid[r - 1][c]?.type?.let { forbidden.add(it) }
                }

                val candidates = pool.filter { it !in forbidden }
                val chosenType = if (candidates.isNotEmpty()) candidates.random() else pool.random()

                grid[r][c] = Tile(
                    type = chosenType,
                    obstacle = obstacle,
                )
            }
        }

        return grid
    }

    /** Generates a single random tile (used when filling from gravity) */
    fun randomTile(pool: List<TileType> = TileType.playable.toList()): Tile =
        Tile(type = pool.random())
}
