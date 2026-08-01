package com.example.catsmatch_3meowquest.engine.model

/**
 * Obstacle types from Cat Crush reference:
 * - NONE
 * - WOODEN_BOX (2 hits to destroy)
 * - ICE (clear by matching adjacent cat)
 * - YARN_BALL (cut by adjacent match)
 * - COBWEB (traps cat inside, free by matching)
 */
enum class Obstacle {
    NONE,
    CARDBOARD_BOX,   // 3 HP stages (ribbon, closed, open)
    ICE,             // free cat by match-3 or booster
    SCARY_CUCUMBER,  // spooks 4 adjacent cats for 2 turns
    ROOMBA,          // moves 1 cell per turn
    CHATTY_PARROT,   // 2 HP, shuffles 4 adjacent cells
    DOG,             // timer to steal booster
    YARN_BALL,       // yarn ball
    COBWEB,          // cobweb
}
