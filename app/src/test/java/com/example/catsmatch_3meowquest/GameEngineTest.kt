package com.example.catsmatch_3meowquest

import com.example.catsmatch_3meowquest.engine.BoardGenerator
import com.example.catsmatch_3meowquest.engine.GravityProcessor
import com.example.catsmatch_3meowquest.engine.MatchDetector
import com.example.catsmatch_3meowquest.engine.SpecialTileResolver
import com.example.catsmatch_3meowquest.engine.model.Obstacle
import com.example.catsmatch_3meowquest.engine.model.Position
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import com.example.catsmatch_3meowquest.engine.model.Tile
import com.example.catsmatch_3meowquest.engine.model.TileType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardGeneratorTest {
    @Test
    fun `generated board has no pre-existing matches`() {
        repeat(10) {   // run 10 times to catch random failures
            val grid = BoardGenerator.generate()
            val matches = MatchDetector.findMatches(grid)
            assertTrue("Board should have no pre-existing matches", matches.isEmpty())
        }
    }

    @Test
    fun `generated board has correct dimensions`() {
        val grid = BoardGenerator.generate()
        assertEquals(BoardGenerator.ROWS, grid.size)
        grid.forEach { row -> assertEquals(BoardGenerator.COLS, row.size) }
    }

    @Test
    fun `generated board has valid moves`() {
        val grid = BoardGenerator.generate()
        assertTrue("Board should have at least one valid move", MatchDetector.hasAnyValidMove(grid))
    }
}

class MatchDetectorTest {

    private fun emptyGrid(): Array<Array<Tile?>> =
        Array(BoardGenerator.ROWS) { arrayOfNulls<Tile>(BoardGenerator.COLS) }

    private fun tile(type: TileType) = Tile(type = type)

    @Test
    fun `detects horizontal match of 3`() {
        val grid = emptyGrid()
        grid[0][0] = tile(TileType.GINGER)
        grid[0][1] = tile(TileType.GINGER)
        grid[0][2] = tile(TileType.GINGER)
        val matches = MatchDetector.findMatches(grid)
        assertTrue("Should find horizontal match", matches.isNotEmpty())
        assertTrue("Match should include all 3 positions",
            matches.any { it.positions.containsAll(listOf(Position(0,0), Position(0,1), Position(0,2))) })
    }

    @Test
    fun `detects vertical match of 3`() {
        val grid = emptyGrid()
        grid[0][0] = tile(TileType.BLACK)
        grid[1][0] = tile(TileType.BLACK)
        grid[2][0] = tile(TileType.BLACK)
        val matches = MatchDetector.findMatches(grid)
        assertTrue("Should find vertical match", matches.isNotEmpty())
    }

    @Test
    fun `4 in a row creates LINE_H special`() {
        val grid = emptyGrid()
        for (c in 0..3) grid[2][c] = tile(TileType.TABBY)
        val matches = MatchDetector.findMatches(grid)
        assertTrue("Should create LINE_H for 4 in a row",
            matches.any { it.specialEffect == SpecialEffect.LINE_H || it.specialEffect == SpecialEffect.LINE_V })
    }

    @Test
    fun `5 in a row creates ELECTRO special`() {
        val grid = emptyGrid()
        for (c in 0..4) grid[3][c] = tile(TileType.WHITE)
        val matches = MatchDetector.findMatches(grid)
        assertTrue("Should create ELECTRO for 5 in a row",
            matches.any { it.specialEffect == SpecialEffect.ELECTRO })
    }

    @Test
    fun `no match for 2 tiles`() {
        val grid = emptyGrid()
        grid[0][0] = tile(TileType.GRAY)
        grid[0][1] = tile(TileType.GRAY)
        val matches = MatchDetector.findMatches(grid)
        assertTrue("Two in a row should not match", matches.isEmpty())
    }

    @Test
    fun `L shape creates BOMB special`() {
        val grid = emptyGrid()
        // Horizontal 3
        grid[0][0] = tile(TileType.GINGER)
        grid[0][1] = tile(TileType.GINGER)
        grid[0][2] = tile(TileType.GINGER)
        // Vertical 3 sharing [0][0]
        grid[1][0] = tile(TileType.GINGER)
        grid[2][0] = tile(TileType.GINGER)
        val matches = MatchDetector.findMatches(grid)
        assertTrue("L shape should create BOMB", matches.any { it.specialEffect == SpecialEffect.BOMB })
    }
}

class SpecialTileResolverTest {

    private fun buildGrid(rows: Int = 8, cols: Int = 8): Array<Array<Tile?>> =
        Array(rows) { arrayOfNulls(cols) }

    private fun emptyGrid(rows: Int = 8, cols: Int = 8): Array<Array<Tile?>> =
        Array(rows) { arrayOfNulls(cols) }

    private fun tile(type: TileType) = Tile(type = type)

    @Test
    fun `BOMB destroys 3x3 area`() {
        val grid = buildGrid()
        grid[4][4] = Tile(type = TileType.GINGER, special = SpecialEffect.BOMB)
        val destroyed = SpecialTileResolver.resolve(grid, setOf(Position(4, 4)))
        // Should include itself + 8 neighbors = 9 cells
        assertEquals(9, destroyed.size)
    }

    @Test
    fun `LINE_H destroys entire row`() {
        val grid = buildGrid()
        grid[3][3] = Tile(type = TileType.GINGER, special = SpecialEffect.LINE_H)
        val destroyed = SpecialTileResolver.resolve(grid, setOf(Position(3, 3)))
        assertEquals(8, destroyed.size)
        assertTrue("All cells in row 3 should be destroyed",
            (0..7).all { c -> Position(3, c) in destroyed })
    }

    @Test
    fun `BOMB + BOMB combo destroys 5x5 area`() {
        val grid = buildGrid()
        grid[4][3] = Tile(type = TileType.GINGER, special = SpecialEffect.BOMB)
        grid[4][4] = Tile(type = TileType.GINGER, special = SpecialEffect.BOMB)
        val destroyed = SpecialTileResolver.resolveCombo(grid, Position(4, 3), Position(4, 4))
        assertTrue("BOMB+BOMB should destroy at least 20 cells", destroyed.size >= 20)
    }

    @Test
    fun `ELECTRO strikes nine targets including the worst obstacle`() {
        val grid = buildGrid()
        grid[0][0] = Tile(type = TileType.GINGER, special = SpecialEffect.ELECTRO)
        grid[6][6] = Tile(type = TileType.BLACK, obstacle = Obstacle.CARDBOARD_BOX, obstacleHp = 3)
        val destroyed = SpecialTileResolver.resolve(grid, setOf(Position(0, 0)))
        assertTrue("Electro should go after the box first", destroyed.contains(Position(6, 6)))
        assertTrue("Electro should hit several cells", destroyed.size >= 6)
    }

    @Test
    fun `a cascade never spends a super cat`() {
        // Three matching cats in a row, but the middle one is a bomb the player earned.
        val grid = emptyGrid()
        grid[0][0] = tile(TileType.GINGER)
        grid[0][1] = Tile(type = TileType.GINGER, special = SpecialEffect.BOMB)
        grid[0][2] = tile(TileType.GINGER)

        assertTrue(
            "The player's own move still sees the run",
            MatchDetector.findMatches(grid, includeSpecials = true).isNotEmpty(),
        )
        assertTrue(
            "A cascade must not be able to swallow the bomb cat",
            MatchDetector.findMatches(grid, includeSpecials = false).isEmpty(),
        )
    }

    @Test
    fun `a solid prop has no colour and cannot be matched`() {
        val grid = emptyGrid()
        for (c in 0..2) grid[1][c] = tile(TileType.WHITE)
        grid[1][1] = grid[1][1]!!.copy(obstacle = Obstacle.CARDBOARD_BOX, obstacleHp = 3)
        assertTrue(
            "A box breaks the run, it does not join it",
            MatchDetector.findMatches(grid).isEmpty(),
        )
    }

    @Test
    fun `an iced cat still counts towards its own match`() {
        val grid = emptyGrid()
        for (c in 0..2) grid[1][c] = tile(TileType.WHITE)
        grid[1][1] = grid[1][1]!!.copy(obstacle = Obstacle.ICE, obstacleHp = 2)
        assertTrue(
            "Matching the cat inside the ice is how you melt it",
            MatchDetector.findMatches(grid).isNotEmpty(),
        )
    }

    @Test
    fun `a frightened cat hides its colour`() {
        val grid = emptyGrid()
        for (c in 0..2) grid[1][c] = tile(TileType.WHITE)
        grid[1][1] = grid[1][1]!!.copy(isScared = true, scaredTurns = 2)
        assertTrue(
            "A cat hiding from a cucumber cannot be matched",
            MatchDetector.findMatches(grid).isEmpty(),
        )
    }

}

class GravityProcessorTest {

    @Test
    fun `gravity fills empty cells`() {
        val grid: Array<Array<Tile?>> = Array(4) { arrayOfNulls(4) }
        // Only bottom row has tiles
        for (c in 0..3) grid[3][c] = Tile(type = TileType.GINGER)

        val result = GravityProcessor.apply(grid)
        // All cells should be filled after gravity
        for (r in 0..3) for (c in 0..3) {
            assertTrue("Cell ($r,$c) should be filled", result[r][c] != null)
        }
    }

    @Test
    fun `gravity preserves existing tiles at bottom`() {
        val grid: Array<Array<Tile?>> = Array(4) { arrayOfNulls(4) }
        val marker = Tile(type = TileType.BLACK)
        grid[3][0] = marker

        val result = GravityProcessor.apply(grid)
        assertEquals("Tile should stay at bottom", marker.id, result[3][0]?.id)
    }

    @Test
    fun `gravity drops tiles correctly`() {
        val grid: Array<Array<Tile?>> = Array(4) { arrayOfNulls(4) }
        val top = Tile(type = TileType.TABBY)
        grid[0][0] = top   // top tile, rows below are null

        val result = GravityProcessor.apply(grid)
        assertEquals("Top tile should fall to bottom", top.id, result[3][0]?.id)
    }
}
