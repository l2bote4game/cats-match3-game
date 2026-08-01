package com.example.catsmatch_3meowquest

import com.example.catsmatch_3meowquest.engine.BoardGenerator
import com.example.catsmatch_3meowquest.engine.GravityProcessor
import com.example.catsmatch_3meowquest.engine.MatchDetector
import com.example.catsmatch_3meowquest.engine.model.BoardShape
import com.example.catsmatch_3meowquest.engine.model.BoardShapes
import com.example.catsmatch_3meowquest.engine.model.LevelConfig
import com.example.catsmatch_3meowquest.engine.model.LevelGoal
import com.example.catsmatch_3meowquest.engine.model.LevelRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A shaped level that cannot be finished is worse than no shaped level at all, so the
 * whole catalogue is checked here rather than trusted: every silhouette must be big
 * enough, fully connected, free of cells that can never be matched, and it must stay
 * completely filled after any number of clear-and-refill cycles.
 */
class BoardShapesTest {

    @Test
    fun `every shape passes the catalogue validator`() {
        val problems = BoardShapes.validate()
        assertTrue(
            "Shape catalogue has problems: " +
                problems.joinToString { "${it.shape}: ${it.reason}" },
            problems.isEmpty(),
        )
    }

    @Test
    fun `every shape is at least as big as the old square board`() {
        BoardShapes.SHAPED.forEach { shape ->
            val cells = BoardShapes.cellCount(shape)
            assertTrue("$shape has only $cells cells", cells >= BoardShapes.MIN_CELLS)
        }
    }

    @Test
    fun `generated shaped boards leave cut-outs empty and the rest filled`() {
        BoardShapes.SHAPED.forEach { shape ->
            val mask = BoardShapes.mask(shape)!!
            val config = configFor(shape)
            val grid = BoardGenerator.generate(config)

            for (r in mask.indices) for (c in mask[r].indices) {
                if (mask[r][c]) {
                    assertTrue("$shape: playable cell ($r,$c) is empty", grid[r][c] != null)
                } else {
                    assertTrue("$shape: cut-out ($r,$c) got a tile", grid[r][c] == null)
                }
            }
        }
    }

    @Test
    fun `gravity never lets a tile fall through a cut-out`() {
        BoardShapes.SHAPED.forEach { shape ->
            val mask = BoardShapes.mask(shape)!!
            val config = configFor(shape)
            var grid = BoardGenerator.generate(config)

            repeat(30) {
                // clear every current match, then refill — the same loop the engine runs
                MatchDetector.findMatches(grid).flatMap { it.positions }.forEach { p ->
                    grid[p.row][p.col] = null
                }
                grid = GravityProcessor.apply(grid, mask)

                for (r in mask.indices) for (c in mask[r].indices) {
                    if (mask[r][c]) {
                        assertTrue("$shape: hole opened at ($r,$c)", grid[r][c] != null)
                    } else {
                        assertTrue("$shape: tile leaked into cut-out ($r,$c)", grid[r][c] == null)
                    }
                }
            }
        }
    }

    @Test
    fun `every level agrees with the shape it says it uses`() {
        // The campaign is currently played on the plain rectangle while the shaped
        // silhouettes are off, so this does not pin level 1 to a particular shape. What
        // it does pin down is consistency: a level that claims a shape must carry that
        // shape's mask and dimensions, which is what broke the board the last time.
        for (lvl in 1..50) {
            val shape = LevelRepository.shapeFor(lvl)
            val config = LevelRepository.getLevel(lvl)
            if (shape.isShaped) {
                assertTrue("Level $lvl claims $shape but carries no mask", config.boardMask != null)
                assertEquals("Level $lvl row count", BoardShapes.rows(shape), config.rows)
                assertEquals("Level $lvl column count", BoardShapes.cols(shape), config.cols)
            } else {
                assertTrue("Level $lvl is unshaped and must carry no mask", config.boardMask == null)
            }
        }
    }

    @Test
    fun `no obstacle is ever placed on a cut-out cell`() {
        for (lvl in 1..50) {
            val config = LevelRepository.getLevel(lvl)
            val mask = config.boardMask ?: continue
            config.initialObstacles.keys.forEach { p ->
                assertTrue(
                    "Level $lvl puts an obstacle on a cut-out at (${p.row},${p.col})",
                    p.row in mask.indices && p.col in mask[p.row].indices && mask[p.row][p.col],
                )
            }
        }
    }

    /**
     * A bare level laid out on [shape]. Built here rather than hunted for in the
     * campaign so these guarantees keep holding whether or not any level is currently
     * assigned that silhouette.
     */
    private fun configFor(shape: BoardShape) = LevelConfig(
        levelNumber = 1,
        worldName = shape.name,
        movesAllowed = 20,
        goal = LevelGoal.ReachScore(1000),
        rows = BoardShapes.rows(shape),
        cols = BoardShapes.cols(shape),
        boardMask = BoardShapes.mask(shape),
    )
}
