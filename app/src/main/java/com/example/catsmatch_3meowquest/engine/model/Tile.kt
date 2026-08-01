package com.example.catsmatch_3meowquest.engine.model

import androidx.compose.runtime.Immutable
import java.util.UUID

/**
 * A single tile on the board.
 * Annotated with @Immutable for Compose Compiler Smart Skipping.
 *
 * @param id            Stable UUID – used as Compose key so animations track individual tiles.
 * @param type          Cat colour / species.
 * @param special       Any special power this tile carries.
 * @param obstacle      Obstacle overlay (ICE, WOODEN_BOX, YARN_BALL, COBWEB).
 * @param fallDistance  Number of rows this tile fell down during gravity processor.
 */
@Immutable
data class Tile(
    val id: String              = UUID.randomUUID().toString(),
    val type: TileType,
    val special: SpecialEffect   = SpecialEffect.NONE,
    val obstacle: Obstacle       = Obstacle.NONE,
    val obstacleHp: Int          = if (obstacle == Obstacle.CARDBOARD_BOX) 3 else 1,
    val isScared: Boolean        = false,
    val scaredTurns: Int         = 0,
    val turnTimer: Int           = 0,
    val fallDistance: Int        = 0,
)
