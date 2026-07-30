package com.example.catsmatch_3meowquest.engine.model

/**
 * The level goal type determines what the player must achieve to win.
 */
sealed class LevelGoal {
    /** Collect [count] tiles of [type] */
    data class CollectTiles(val type: TileType, val count: Int) : LevelGoal()
    /** Reach [targetScore] within the allowed moves */
    data class ReachScore(val targetScore: Int) : LevelGoal()
    /** Destroy every obstacle on the board */
    object ClearObstacles : LevelGoal()
}

/**
 * Tracks how far along the goal we are.
 */
data class GoalProgress(
    val goal: LevelGoal,
    val current: Int = 0,
) {
    val target: Int get() = when (goal) {
        is LevelGoal.CollectTiles -> goal.count
        is LevelGoal.ReachScore   -> goal.targetScore
        LevelGoal.ClearObstacles  -> 0
    }

    val fraction: Float get() = if (target == 0) 1f else (current / target.toFloat()).coerceIn(0f, 1f)
    val isCompleted: Boolean get() = when (goal) {
        is LevelGoal.CollectTiles -> current >= goal.count
        is LevelGoal.ReachScore   -> current >= goal.targetScore
        LevelGoal.ClearObstacles  -> current <= 0   // current = remaining obstacle count
    }
}
