package com.example.catsmatch_3meowquest

import kotlinx.serialization.Serializable

/** All navigation destinations */
sealed class Screen {
    @Serializable object Menu : Screen()
    @Serializable object Map : Screen()
    @Serializable data class Game(val levelId: Int = 1) : Screen()
    @Serializable object Gallery : Screen()
    @Serializable object Leaderboard : Screen()
    @Serializable object Settings : Screen()
    @Serializable object Town : Screen()
    @Serializable object MiniGame : Screen()
    @Serializable object Shelter : Screen()
}
