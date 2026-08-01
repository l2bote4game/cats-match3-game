package com.example.catsmatch_3meowquest.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.min

/**
 * Manages player Lives (Hearts) ❤️ with 30-minute auto-recharge timer
 * and coin refill capability.
 */
object LivesManager {

    private const val PREFS_NAME = "cats_lives_prefs"
    private const val KEY_LIVES = "current_lives"
    private const val KEY_LAST_RECHARGE_TIME = "last_recharge_time"

    const val MAX_LIVES = 5
    const val RECHARGE_INTERVAL_MS = 30 * 60 * 1000L // 30 minutes in ms

    private var prefs: SharedPreferences? = null

    private val _lives = MutableStateFlow(MAX_LIVES)
    val lives = _lives.asStateFlow()

    private val _timeToNextHeartMs = MutableStateFlow(0L)
    val timeToNextHeartMs = _timeToNextHeartMs.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            updateLivesFromStorage()
        }
    }

    fun updateLivesFromStorage() {
        val p = prefs ?: return
        var current = p.getInt(KEY_LIVES, MAX_LIVES)
        var lastTime = p.getLong(KEY_LAST_RECHARGE_TIME, System.currentTimeMillis())

        if (current < MAX_LIVES) {
            val now = System.currentTimeMillis()
            val elapsed = now - lastTime
            if (elapsed >= RECHARGE_INTERVAL_MS) {
                val heartsToAdd = (elapsed / RECHARGE_INTERVAL_MS).toInt()
                current = min(MAX_LIVES, current + heartsToAdd)
                val remainingTime = elapsed % RECHARGE_INTERVAL_MS
                lastTime = now - remainingTime
                saveState(current, lastTime)
            }
        }

        _lives.value = current
        calculateRemainingTime(lastTime, current)
    }

    private fun calculateRemainingTime(lastTime: Long, currentLives: Int) {
        if (currentLives >= MAX_LIVES) {
            _timeToNextHeartMs.value = 0L
        } else {
            val now = System.currentTimeMillis()
            val elapsed = now - lastTime
            val remaining = (RECHARGE_INTERVAL_MS - elapsed).coerceAtLeast(0L)
            _timeToNextHeartMs.value = remaining
        }
    }

    fun consumeLife(): Boolean {
        updateLivesFromStorage()
        if (_lives.value <= 0) return false

        val newLives = _lives.value - 1
        val now = System.currentTimeMillis()
        val lastTime = if (_lives.value == MAX_LIVES) now else prefs?.getLong(KEY_LAST_RECHARGE_TIME, now) ?: now
        saveState(newLives, lastTime)
        _lives.value = newLives
        calculateRemainingTime(lastTime, newLives)
        return true
    }

    fun refillLives(): Boolean {
        if (ShelterRepository.coins.value < 200) return false
        ShelterRepository.addCoins(-200)

        val now = System.currentTimeMillis()
        saveState(MAX_LIVES, now)
        _lives.value = MAX_LIVES
        _timeToNextHeartMs.value = 0L
        return true
    }

    fun addSingleLife(costCoins: Int = 10): Boolean {
        updateLivesFromStorage()
        if (_lives.value >= MAX_LIVES) return false
        if (ShelterRepository.coins.value < costCoins) return false

        ShelterRepository.addCoins(-costCoins)
        val newLives = min(MAX_LIVES, _lives.value + 1)
        val now = System.currentTimeMillis()
        val lastTime = if (newLives >= MAX_LIVES) now else prefs?.getLong(KEY_LAST_RECHARGE_TIME, now) ?: now

        saveState(newLives, lastTime)
        _lives.value = newLives
        calculateRemainingTime(lastTime, newLives)
        return true
    }

    private fun saveState(livesCount: Int, lastTime: Long) {
        prefs?.edit()
            ?.putInt(KEY_LIVES, livesCount)
            ?.putLong(KEY_LAST_RECHARGE_TIME, lastTime)
            ?.apply()
    }
}
