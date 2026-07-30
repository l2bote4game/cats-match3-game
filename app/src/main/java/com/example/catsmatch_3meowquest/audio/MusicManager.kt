package com.example.catsmatch_3meowquest.audio

import android.content.Context
import android.media.MediaPlayer
import com.example.catsmatch_3meowquest.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages background cozy music playback with reactive StateFlow toggle.
 */
object MusicManager {

    private var mediaPlayer: MediaPlayer? = null
    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled = _musicEnabled.asStateFlow()

    fun init(context: Context) {
        if (mediaPlayer == null) {
            try {
                mediaPlayer = MediaPlayer.create(context.applicationContext, R.raw.bgm_cozy_lofi)?.apply {
                    isLooping = true
                    setVolume(0.50f, 0.50f)
                }
                if (_musicEnabled.value) {
                    mediaPlayer?.start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        _musicEnabled.value = enabled
        if (enabled) {
            if (mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        } else {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun isEnabled(): Boolean = _musicEnabled.value

    fun pause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    fun resume() {
        if (_musicEnabled.value && mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
        }
    }
}
