package com.example.catsmatch_3meowquest.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

/**
 * Provides crisp haptic feedback / vibration for all game interactions.
 * Vibrations are dispatched asynchronously on a background thread pool to keep the UI thread at 60 FPS.
 */
object VibrationManager {

    private var vibrator: Vibrator? = null
    private val executor = Executors.newSingleThreadExecutor()
    private val _vibrationEnabled = MutableStateFlow(true)
    val vibrationEnabled = _vibrationEnabled.asStateFlow()

    fun init(context: Context) {
        if (vibrator == null) {
            val appCtx = context.applicationContext
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appCtx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator ?: (@Suppress("DEPRECATION") appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
            } else {
                @Suppress("DEPRECATION")
                appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        _vibrationEnabled.value = enabled
    }

    fun isEnabled(): Boolean = _vibrationEnabled.value

    fun vibrateClick() {
        if (!_vibrationEnabled.value) return
        vibrate(30, 80)
    }

    fun vibrateSwap() {
        if (!_vibrationEnabled.value) return
        vibrate(40, 120)
    }

    fun vibrateMatch() {
        if (!_vibrationEnabled.value) return
        vibrate(60, 180)
    }

    fun vibrateBooster() {
        if (!_vibrationEnabled.value) return
        vibrate(80, 200)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        executor.execute {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val amp = amplitude.coerceIn(1, 255)
                    val effect = VibrationEffect.createOneShot(durationMs, amp)
                    v.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(durationMs)
                }
            } catch (e: Exception) {
                // Ignore silent vibration failures
            }
        }
    }
}
