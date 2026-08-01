package com.example.catsmatch_3meowquest.engine.model

/**
 * The level goal type determines what the player must achieve to win.
 */
sealed class LevelGoal {
    /** Collect [count] tiles of [type] */
    data class CollectTiles(val type: TileType, val count: Int) : LevelGoal()
    /** Reach [targetScore] within the allowed moves */
    data class ReachScore(val targetScore: Int) : LevelGoal()
    /**
     * Break [count] barriers.
     *
     * The board deliberately holds more barriers than the goal asks for. Simulation of
     * 22-move levels showed a good player breaks around 90% of the barriers but clears
     * the very last one only about half the time — it tends to end up stranded where no
     * match can reach it. Asking for most of them keeps the pressure without the dead end.
     */
    data class ClearObstacles(val count: Int) : LevelGoal()
}

/**
 * Tracks how far along the goal we are.
 */
data class GoalProgress(
    val goal: LevelGoal,
    val current: Int = 0,
) {
    val target: Int get() = when (goal) {
        is LevelGoal.CollectTiles   -> goal.count
        is LevelGoal.ReachScore     -> goal.targetScore
        is LevelGoal.ClearObstacles -> goal.count
    }

    val fraction: Float get() = if (target == 0) 1f else (current / target.toFloat()).coerceIn(0f, 1f)
    val isCompleted: Boolean get() = current >= target
}
