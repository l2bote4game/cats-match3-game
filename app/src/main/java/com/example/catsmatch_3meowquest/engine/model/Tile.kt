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
 * @param obstacle      Obstacle occupying (or encasing) this cell.
 * @param obstacleHp    Hits the obstacle still needs. Drives which sprite stage is drawn.
 * @param isScared      A cucumber next door: the cat hides its colour and cannot be matched.
 * @param scaredTurns   Turns of fright left.
 * @param turnTimer     Countdown used by the dog (steal) and the parrot (shuffle).
 * @param moveDir       Roomba heading: 0 → right, 1 → down, 2 → left, 3 → up.
 * @param hitPulse      Bumped every time the obstacle is damaged, so the board can
 *                      shake exactly the piece that was hit instead of the whole row.
 * @param fallDistance  Number of rows this tile fell down during gravity processing.
 */
@Immutable
data class Tile(
    val id: String              = UUID.randomUUID().toString(),
    val type: TileType,
    val special: SpecialEffect   = SpecialEffect.NONE,
    val obstacle: Obstacle       = Obstacle.NONE,
    val obstacleHp: Int          = 1,
    val isScared: Boolean        = false,
    val scaredTurns: Int         = 0,
    val turnTimer: Int           = 0,
    val moveDir: Int             = 0,
    val hitPulse: Int            = 0,
    val fallDistance: Int        = 0,
) {
    /**
     * A cell the player is not allowed to pick up. The ice is the interesting case:
     * the cat inside is still a full participant in matches (that is how you melt it),
     * it just cannot be dragged anywhere.
     */
    val isLocked: Boolean get() = obstacle != Obstacle.NONE

    /**
     * Can this tile take part in a match at all? A solid prop has no colour of its own,
     * and a frightened cat is hiding its colour behind its paws.
     */
    val isMatchable: Boolean
        get() = !isScared && when (obstacle) {
            Obstacle.NONE, Obstacle.ICE, Obstacle.COBWEB -> true
            else -> false
        }
}
