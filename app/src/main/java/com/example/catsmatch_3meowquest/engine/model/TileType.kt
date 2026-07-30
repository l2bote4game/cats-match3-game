package com.example.catsmatch_3meowquest.engine.model

/**
 * The 5 user-provided cat types matching the 5 custom images:
 * - GINGER  (cat_ginger.png)
 * - WHITE   (cat_white.png)
 * - BLACK   (cat_black.png)
 * - GRAY    (cat_gray.png)
 * - TABBY   (cat_tabby.png)
 */
enum class TileType {
    GINGER, WHITE, BLACK, GRAY, TABBY;

    companion object {
        val playable = entries.toTypedArray()
        fun random() = playable.random()
    }
}
