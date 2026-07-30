package com.example.catsmatch_3meowquest.engine

import com.example.catsmatch_3meowquest.engine.model.Obstacle
import com.example.catsmatch_3meowquest.engine.model.Tile

/**
 * Applies gravity to the board:
 * 1. Fixed obstacles (boxes, ice, yarn, cobwebs) STAY ANCHORED in their exact position.
 * 2. Only normal and super cat tiles fall down around obstacles.
 * 3. Empty spaces at the top are filled with new cat tiles.
 * 4. Computes exact fallDistance (number of rows fallen) for continuous top-to-bottom slide animation.
 */
object GravityProcessor {

    fun apply(
        grid: Array<Array<Tile?>>,
        boardMask: Array<BooleanArray>? = null
    ): Array<Array<Tile?>> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        val result = Array(rows) { arrayOfNulls<Tile>(cols) }

        for (c in 0 until cols) {
            // 1. Keep anchored obstacles in place
            for (r in 0 until rows) {
                val tile = grid[r][c]
                if (tile != null && tile.obstacle != Obstacle.NONE) {
                    result[r][c] = tile.copy(fallDistance = 0)
                }
            }

            // 2. Collect mobile cat tiles in column along with their original row position
            val mobileTiles = mutableListOf<Pair<Int, Tile>>()
            for (r in rows - 1 downTo 0) {
                val tile = grid[r][c]
                if (tile != null && tile.obstacle == Obstacle.NONE) {
                    mobileTiles.add(Pair(r, tile))
                }
            }

            // 3. Fill non-obstacle slots from bottom to top
            var mobileIdx = 0
            var newSpawnCount = 0
            for (r in rows - 1 downTo 0) {
                if (result[r][c] == null) { // Not an obstacle slot
                    val isValidSlot = boardMask == null || (r < boardMask.size && c < boardMask[r].size && boardMask[r][c])
                    if (isValidSlot) {
                        if (mobileIdx < mobileTiles.size) {
                            val (origR, tile) = mobileTiles[mobileIdx++]
                            val dist = (r - origR).coerceAtLeast(0)
                            result[r][c] = tile.copy(fallDistance = dist)
                        } else {
                            newSpawnCount++
                            // Spawned tile starts from top of the board
                            val dist = (r - (-newSpawnCount)).coerceAtLeast(1)
                            val newTile = BoardGenerator.randomTile()
                            result[r][c] = newTile.copy(fallDistance = dist)
                        }
                    }
                }
            }
        }

        return result
    }
}
