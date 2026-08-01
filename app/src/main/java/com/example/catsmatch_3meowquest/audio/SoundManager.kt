package com.example.catsmatch_3meowquest.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.catsmatch_3meowquest.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages all game audio SFX and haptic vibration.
 * Sound toggle state is reactive via StateFlow.
 */
object SoundManager {

    private var pool: SoundPool? = null
    private val sounds = mutableMapOf<String, Int>()

    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled = _sfxEnabled.asStateFlow()

    fun init(context: Context) {
        VibrationManager.init(context)

        if (pool == null) {
            pool = SoundPool.Builder()
                .setMaxStreams(12)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()

            loadSafe("match", context, R.raw.sfx_match)
            // One voice per super cat, so the player hears which power fired even
            // when the screen is full of confetti.
            loadSafe("bomb", context, R.raw.sfx_bomb)
            loadSafe("rainbow", context, R.raw.sfx_rainbow)
            loadSafe("line", context, R.raw.sfx_line)
            loadSafe("combo", context, R.raw.sfx_combo)
            loadSafe("click", context, R.raw.sfx_click)
            loadSafe("swap", context, R.raw.sfx_swap)
            loadSafe("booster", context, R.raw.sfx_booster)
            loadSafe("land", context, R.raw.sfx_land)
            loadSafe("win", context, R.raw.sfx_win)
            loadSafe("lose", context, R.raw.sfx_lose)
        }
    }

    private fun loadSafe(key: String, context: Context, resId: Int) {
        try {
            sounds[key] = pool?.load(context, resId, 1) ?: return
        } catch (_: Exception) { }
    }

    fun play(key: String, volume: Float = 1f) {
        if (!_sfxEnabled.value) return
        val soundId = sounds[key]
        if (soundId != null) {
            pool?.play(soundId, volume, volume, 1, 0, 1f)
        }

        // Trigger matching haptic vibration
        when (key) {
            "match"   -> VibrationManager.vibrateMatch()
            "click"   -> VibrationManager.vibrateClick()
            "swap"    -> VibrationManager.vibrateSwap()
            "booster" -> VibrationManager.vibrateBooster()
        }
    }

    fun setEnabled(enabled: Boolean) {
        _sfxEnabled.value = enabled
    }

    fun isEnabled(): Boolean = _sfxEnabled.value

    fun release() {
        pool?.release()
        pool = null
    }
}
