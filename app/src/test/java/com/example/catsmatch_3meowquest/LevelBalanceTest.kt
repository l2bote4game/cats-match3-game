package com.example.catsmatch_3meowquest

import com.example.catsmatch_3meowquest.engine.model.BoardShapes
import com.example.catsmatch_3meowquest.engine.model.LevelGoal
import com.example.catsmatch_3meowquest.engine.model.LevelRepository
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the difficulty curve.
 *
 * The campaign once shipped a level that wanted 25 000 points in 22 moves — about
 * eleven times what the board can physically produce. These tests hold every level
 * against the throughput measured by simulating the real engine, so a future tweak
 * cannot quietly reintroduce an impossible target.
 */
class LevelBalanceTest {

    /** Measured ceiling for a strong player, per move, before the board shape is applied. */
    private fun ceilingPerMove(levelNumber: Int): Float =
        if (levelNumber <= 4) 250f else 95f

    private fun collectCeilingPerMove(levelNumber: Int): Float =
        if (levelNumber <= 4) 3.1f else 1.3f

    @Test
    fun `no score goal exceeds what the board can produce`() {
        for (lvl in 1..50) {
            val cfg = LevelRepository.getLevel(lvl)
            val goal = cfg.goal as? LevelGoal.ReachScore ?: continue
            val yieldF = BoardShapes.yieldFactor(LevelRepository.shapeFor(lvl))
            val ceiling = ceilingPerMove(lvl) * yieldF * cfg.movesAllowed
            assertTrue(
                "Level $lvl asks for ${goal.targetScore} in ${cfg.movesAllowed} moves, " +
                    "but the board only yields about ${ceiling.toInt()}",
                goal.targetScore <= ceiling * 0.9f,
            )
            assertTrue("Level $lvl has a pointless score goal", goal.targetScore > 0)
        }
    }

    @Test
    fun `no collect goal exceeds what the board can produce`() {
        for (lvl in 1..50) {
            val cfg = LevelRepository.getLevel(lvl)
            val goal = cfg.goal as? LevelGoal.CollectTiles ?: continue
            val yieldF = BoardShapes.yieldFactor(LevelRepository.shapeFor(lvl))
            val ceiling = collectCeilingPerMove(lvl) * yieldF * cfg.movesAllowed
            assertTrue(
                "Level $lvl asks for ${goal.count} cats in ${cfg.movesAllowed} moves, " +
                    "but only about ${ceiling.toInt()} of that breed will appear",
                goal.count <= ceiling * 0.95f,
            )
        }
    }

    @Test
    fun `a barrier goal never asks for more barriers than the board holds`() {
        for (lvl in 1..50) {
            val cfg = LevelRepository.getLevel(lvl)
            val goal = cfg.goal as? LevelGoal.ClearObstacles ?: continue
            assertTrue(
                "Level $lvl wants ${goal.count} barriers broken but places only " +
                    "${cfg.initialObstacles.size}",
                goal.count in 1..cfg.initialObstacles.size,
            )
        }
    }

    @Test
    fun `every level is playable at all`() {
        for (lvl in 1..50) {
            val cfg = LevelRepository.getLevel(lvl)
            assertTrue("Level $lvl has no moves", cfg.movesAllowed >= 15)
            assertTrue("Level $lvl has too few breeds", cfg.catPool.size >= 4)
            val playable = cfg.boardMask?.sumOf { row -> row.count { it } } ?: (cfg.rows * cfg.cols)
            assertTrue("Level $lvl board is tiny ($playable cells)", playable >= BoardShapes.MIN_CELLS)
            assertTrue(
                "Level $lvl buries the board in barriers",
                cfg.initialObstacles.size <= playable / 3,
            )
        }
    }

    @Test
    fun `the campaign gets harder, not easier`() {
        val early = (1..10).map { LevelRepository.getLevel(it).movesAllowed }.average()
        val late = (41..50).map { LevelRepository.getLevel(it).movesAllowed }.average()
        assertTrue("Late levels should not be more generous with moves", late < early)
    }
}
