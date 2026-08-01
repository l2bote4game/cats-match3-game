package com.example.catsmatch_3meowquest.engine

import com.example.catsmatch_3meowquest.engine.model.Obstacle
import com.example.catsmatch_3meowquest.engine.model.Tile
import com.example.catsmatch_3meowquest.engine.model.TileType

/**
 * Applies gravity to the board:
 * 1. Fixed obstacles (boxes, ice, yarn, cobwebs) STAY ANCHORED in their exact position.
 * 2. Only normal and super cat tiles fall down around obstacles.
 * 3. Empty spaces at the top are filled with new cat tiles.
 * 4. Computes exact fallDistance (number of rows fallen) for continuous top-to-bottom slide animation.
 *
 * ── Shaped boards ────────────────────────────────────────────────────────────
 * A column of a shaped board can be broken into several vertical runs by cut-outs
 * (the star's legs, the butterfly's wings). Each run is treated as its own little
 * column: tiles settle on the floor of their own run and fresh tiles enter from the
 * top of that run. Without this, a tile above a gap would slide straight through it
 * and reappear at the bottom of the board.
 */
object GravityProcessor {

    fun apply(
        grid: Array<Array<Tile?>>,
        boardMask: Array<BooleanArray>? = null,
        pool: List<TileType> = TileType.playable.toList(),
    ): Array<Array<Tile?>> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        val result = Array(rows) { arrayOfNulls<Tile>(cols) }

        fun playable(r: Int, c: Int): Boolean =
            boardMask == null || (r < boardMask.size && c < boardMask[r].size && boardMask[r][c])

        for (c in 0 until cols) {
            // Anchored obstacles never move.
            for (r in 0 until rows) {
                val tile = grid[r][c]
                if (tile != null && tile.obstacle != Obstacle.NONE) {
                    result[r][c] = tile.copy(fallDistance = 0)
                }
            }

            // Walk the column in contiguous playable runs and settle each one on its own.
            var runStart = 0
            while (runStart < rows) {
                if (!playable(runStart, c)) { runStart++; continue }
                var runEnd = runStart
                while (runEnd + 1 < rows && playable(runEnd + 1, c)) runEnd++

                // Mobile tiles inside this run, collected bottom-up.
                val mobile = ArrayList<Pair<Int, Tile>>()
                for (r in runEnd downTo runStart) {
                    val tile = grid[r][c]
                    if (tile != null && tile.obstacle == Obstacle.NONE) mobile.add(r to tile)
                }

                var idx = 0
                var spawned = 0
                for (r in runEnd downTo runStart) {
                    if (result[r][c] != null) continue      // an obstacle already holds this slot
                    if (idx < mobile.size) {
                        val (origR, tile) = mobile[idx++]
                        result[r][c] = tile.copy(fallDistance = (r - origR).coerceAtLeast(0))
                    } else {
                        spawned++
                        // New tiles enter from just above this run rather than from the very
                        // top of the board, so the drop starts at the mouth of the run.
                        val fromRow = runStart - spawned
                        result[r][c] = BoardGenerator.randomTile(pool)
                            .copy(fallDistance = (r - fromRow).coerceAtLeast(1))
                    }
                }

                runStart = runEnd + 1
            }
        }

        return result
    }
}
