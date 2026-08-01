package com.example.catsmatch_3meowquest

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.catsmatch_3meowquest.ui.screens.GameScreen
import com.example.catsmatch_3meowquest.ui.screens.GalleryScreen
import com.example.catsmatch_3meowquest.ui.screens.LeaderboardScreen
import com.example.catsmatch_3meowquest.ui.screens.MapScreen
import com.example.catsmatch_3meowquest.ui.screens.MenuScreen
import com.example.catsmatch_3meowquest.ui.screens.SettingsScreen

import com.example.catsmatch_3meowquest.ui.screens.TownScreen
import com.example.catsmatch_3meowquest.ui.screens.MiniGameScreen

@Composable
fun MainNavigation() {
    val backStack = remember { mutableStateListOf<Any>(Screen.Menu) }

    NavDisplay(
        backStack     = backStack,
        onBack        = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is Screen.Menu -> NavEntry(key) {
                    MenuScreen(
                        onPlayClick        = { backStack.add(Screen.Map) },
                        onShelterClick     = { backStack.add(Screen.Shelter) },
                        onGalleryClick     = { backStack.add(Screen.Gallery) },
                        onLeaderboardClick = { backStack.add(Screen.Leaderboard) },
                        onSettingsClick    = { backStack.add(Screen.Settings) },
                        onTownClick        = { backStack.add(Screen.Town) },
                        onMiniGamesClick   = { backStack.add(Screen.MiniGame) },
                    )
                }
                is Screen.Map -> NavEntry(key) {
                    MapScreen(
                        onLevelClick = { levelId -> backStack.add(Screen.Game(levelId)) },
                        onBack       = {
                            backStack.clear()
                            backStack.add(Screen.Menu)
                        },
                    )
                }
                is Screen.Game -> NavEntry(key) {
                    GameScreen(
                        levelId = key.levelId,
                        onBack  = {
                            backStack.clear()
                            backStack.add(Screen.Menu)
                        },
                        onMap   = {
                            backStack.clear()
                            backStack.add(Screen.Menu)
                            backStack.add(Screen.Map)
                        },
                    )
                }
                is Screen.Shelter -> NavEntry(key) {
                    // 2.5D shelter — full replacement for the old static building view
                    com.example.catsmatch_3meowquest.shelter.ui.ShelterScreen2(
                        onBack = {
                            backStack.removeLastOrNull()
                            if (backStack.isEmpty()) backStack.add(Screen.Menu)
                        },
                    )
                }
                is Screen.Town -> NavEntry(key) {
                    TownScreen(
                        onGame = { backStack.add(Screen.Game(1)) },
                        onMap  = { backStack.add(Screen.Map) },
                    )
                }
                is Screen.Gallery -> NavEntry(key) {
                    GalleryScreen(onBack = { backStack.removeLastOrNull() })
                }
                is Screen.Leaderboard -> NavEntry(key) {
                    LeaderboardScreen(onBack = { backStack.removeLastOrNull() })
                }
                is Screen.Settings -> NavEntry(key) {
                    SettingsScreen(onBack = { backStack.removeLastOrNull() })
                }
                else -> NavEntry(key) { }
            }
        },
    )
}
