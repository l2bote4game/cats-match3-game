package com.example.catsmatch_3meowquest.engine.model

/** Special power granted to a tile when 4+ are matched */
enum class SpecialEffect {
    NONE,
    LINE_H,    // 4 in a row horizontally  → clears entire row
    LINE_V,    // 4 in a column vertically → clears entire column
    BOMB,      // L/T shape (5 tiles)      → clears 3×3 area
    RAINBOW,   // 5 in a row              → clears all tiles of chosen type
}
