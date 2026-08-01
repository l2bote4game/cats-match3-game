package com.example.catsmatch_3meowquest

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.catsmatch_3meowquest.audio.MusicManager
import com.example.catsmatch_3meowquest.audio.SoundManager
import com.example.catsmatch_3meowquest.audio.VibrationManager
import com.example.catsmatch_3meowquest.data.UserPreferences
import com.example.catsmatch_3meowquest.theme.BackgroundDeep
import com.example.catsmatch_3meowquest.theme.CATSMatch3MeowQuestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserPreferences.init(this)
        com.example.catsmatch_3meowquest.data.LivesManager.init(this)
        SoundManager.init(this)
        VibrationManager.init(this)
        MusicManager.init(this)

        // Request Unlocked Maximum High Refresh Rate (90Hz / 120Hz / 144Hz) from Display Hardware
        unlockMaximumRefreshRate()

        enableEdgeToEdge()
        setContent {
            CATSMatch3MeowQuestTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundDeep,
                ) {
                    MainNavigation()
                }
            }
        }
    }

    private fun unlockMaximumRefreshRate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val disp = this.display
                val maxMode = disp?.supportedModes?.maxByOrNull { it.refreshRate }
                if (maxMode != null) {
                    window.attributes = window.attributes.apply {
                        preferredDisplayModeId = maxMode.modeId
                    }
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                @Suppress("DEPRECATION")
                val disp = windowManager.defaultDisplay
                @Suppress("DEPRECATION")
                val maxMode = disp?.supportedModes?.maxByOrNull { it.refreshRate }
                if (maxMode != null) {
                    @Suppress("DEPRECATION")
                    window.attributes = window.attributes.apply {
                        preferredRefreshRate = maxMode.refreshRate
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore display mode switch errors
        }
    }

    override fun onResume() {
        super.onResume()
        com.example.catsmatch_3meowquest.data.LivesManager.updateLivesFromStorage()
        MusicManager.resume()
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }
}
