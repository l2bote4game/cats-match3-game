package com.example.catsmatch_3meowquest.engine.model

/**
 * Full configuration for a single level in the 50-level campaign.
 */
data class LevelConfig(
    val levelNumber: Int,
    val worldName: String,
    val movesAllowed: Int,
    val goal: LevelGoal,
    val rows: Int = 6,
    val cols: Int = 6,
    val catPool: List<TileType> = TileType.playable.toList(),
    val initialObstacles: Map<Position, Obstacle> = emptyMap(),
    val boardMask: Array<BooleanArray>? = null, // null = full rectangular board
)
