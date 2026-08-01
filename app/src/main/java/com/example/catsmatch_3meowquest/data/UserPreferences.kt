package com.example.catsmatch_3meowquest.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages persistent user progress, level unlocks, high scores, and earned stars (1-3)
 * backed by Android SharedPreferences.
 */
object UserPreferences {

    private const val PREFS_NAME = "cats_match3_prefs"
    private const val KEY_UNLOCKED_LEVEL = "unlocked_level"
    private const val KEY_LEVEL_STARS_PREFIX = "level_stars_"
    private const val KEY_LEVEL_SCORE_PREFIX = "level_score_"

    private var prefs: SharedPreferences? = null

    private val _unlockedLevel = MutableStateFlow(1)
    val unlockedLevel = _unlockedLevel.asStateFlow()

    private val _progressVersion = MutableStateFlow(0)
    val progressVersion = _progressVersion.asStateFlow()

    private const val KEY_LANGUAGE = "app_language"

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _unlockedLevel.value = prefs?.getInt(KEY_UNLOCKED_LEVEL, 1) ?: 1
            // restore the chosen interface language before any screen is composed
            LanguageManager.restore(prefs?.getString(KEY_LANGUAGE, null))
        }
    }

    /** Persist the interface language so it survives an app restart. */
    fun saveLanguage(code: String) {
        prefs?.edit()?.putString(KEY_LANGUAGE, code)?.apply()
    }

    fun getUnlockedLevel(): Int {
        return prefs?.getInt(KEY_UNLOCKED_LEVEL, 1) ?: _unlockedLevel.value
    }

    fun getStarsForLevel(levelId: Int): Int {
        return prefs?.getInt("$KEY_LEVEL_STARS_PREFIX$levelId", 0) ?: 0
    }

    fun getScoreForLevel(levelId: Int): Int {
        return prefs?.getInt("$KEY_LEVEL_SCORE_PREFIX$levelId", 0) ?: 0
    }

    fun saveLevelCompleted(levelId: Int, stars: Int, score: Int) {
        val p = prefs ?: return
        val currentStars = getStarsForLevel(levelId)
        val currentScore = getScoreForLevel(levelId)

        val newStars = maxOf(currentStars, stars)
        val newScore = maxOf(currentScore, score)
        val nextUnlocked = maxOf(getUnlockedLevel(), levelId + 1).coerceAtMost(50)

        p.edit()
            .putInt("$KEY_LEVEL_STARS_PREFIX$levelId", newStars)
            .putInt("$KEY_LEVEL_SCORE_PREFIX$levelId", newScore)
            .putInt(KEY_UNLOCKED_LEVEL, nextUnlocked)
            .apply()

        _unlockedLevel.value = nextUnlocked
        _progressVersion.value++
    }

    fun getBoosterCount(boosterType: String): Int {
        return prefs?.getInt("booster_$boosterType", 5) ?: 5
    }

    fun addBoosterCount(boosterType: String, amount: Int) {
        val current = getBoosterCount(boosterType)
        prefs?.edit()?.putInt("booster_$boosterType", current + amount)?.apply()
        _progressVersion.value++
    }

    fun getToyCount(toyId: String): Int {
        return prefs?.getInt("toy_$toyId", 0) ?: 0
    }

    fun addToyCount(toyId: String, amount: Int) {
        val current = getToyCount(toyId)
        prefs?.edit()?.putInt("toy_$toyId", current + amount)?.apply()
        _progressVersion.value++
    }

    fun useToy(toyId: String): Boolean {
        val current = getToyCount(toyId)
        if (current <= 0) return false
        prefs?.edit()?.putInt("toy_$toyId", current - 1)?.apply()
        _progressVersion.value++
        return true
    }
}
