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
    CARDBOARD_BOX,
    ICE,
    SCARY_CUCUMBER,
    ROOMBA,
    CHATTY_PARROT,
    DOG,
    YARN_BALL,
    COBWEB,
}
