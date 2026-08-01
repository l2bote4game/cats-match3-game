package com.example.catsmatch_3meowquest.shelter.core

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  2.5D SIDE-CUTAWAY PROJECTION
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Room space is described by three normalised coordinates:
 *
 *    x : 0..1   left  -> right  across the room
 *    d : 0..1   BACK wall (0) -> FRONT edge of the floor (1)      << the depth axis
 *    h : 0..    height above the floor, in units of room height   (0 = standing on floor)
 *
 *  The floor is NOT a line: it is a band on screen. `d` slides the actor up and down
 *  inside that band, which is what gives the scene its 2.5D feel — exactly the white
 *  trajectory lines the designer sketched.
 *
 *  Everything further away is drawn smaller and the room visually narrows towards the
 *  back wall, which sells the perspective without needing a real 3D pipeline.
 */
object Persp {
    /** Horizontal narrowing of the room at the back wall. */
    const val BACK_NARROW = 0.855f

    /** Sprite scale at the back wall and at the very front of the floor band. */
    const val SCALE_BACK = 0.76f
    const val SCALE_FRONT = 1.06f

    /** Fraction of the room height taken up by the walkable floor band. */
    const val FLOOR_BAND = 0.34f

    /** Room height as a fraction of the room's interior width (drives HouseLayout). */
    const val ROOM_H_FACTOR = 0.355f

    /**
     * One "height unit" (the wall height) expressed as a fraction of the room width.
     *
     * Sprites are sized in room-*width* fractions but the cat's `h` is in height units,
     * so this constant converts between the two. Without it, a cat asked to stand on a
     * table would float somewhere below the tabletop.
     */
    const val HEIGHT_UNIT_K = ROOM_H_FACTOR * (1f - FLOOR_BAND)

    fun narrowAt(d: Float): Float = lerp(BACK_NARROW, 1f, d.coerceIn(0f, 1f))
    fun scaleAt(d: Float): Float = lerp(SCALE_BACK, SCALE_FRONT, d.coerceIn(0f, 1f))
}

fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

fun invLerp(a: Float, b: Float, v: Float): Float =
    if (abs(b - a) < 1e-6f) 0f else ((v - a) / (b - a))

fun Float.clamp01(): Float = coerceIn(0f, 1f)

/**
 * Screen-space description of a single floor of the house.
 *
 * @param bounds       full rectangle of the room interior (walls included)
 * @param floorTopY    screen Y where the back wall meets the floor  (d = 0)
 * @param floorBottomY screen Y of the front edge of the floor band  (d = 1)
 */
data class RoomGeometry(
    val bounds: Rect,
    val floorTopY: Float,
    val floorBottomY: Float,
) {
    val centerX: Float get() = bounds.center.x
    val width: Float get() = bounds.width
    val height: Float get() = bounds.height

    /** Vertical span used as the "one unit of height" reference when lifting things off the floor. */
    val heightUnit: Float get() = floorTopY - bounds.top

    /** Project a room-space point into screen space. */
    fun project(x: Float, d: Float, h: Float = 0f): Offset {
        val dd = d.coerceIn(0f, 1f)
        val halfW = width * 0.5f * Persp.narrowAt(dd)
        val sx = centerX + (x - 0.5f) * 2f * halfW
        val floorY = lerp(floorTopY, floorBottomY, dd)
        val sy = floorY - h * heightUnit * Persp.scaleAt(dd)
        return Offset(sx, sy)
    }

    fun projectX(x: Float, d: Float): Float {
        val halfW = width * 0.5f * Persp.narrowAt(d.coerceIn(0f, 1f))
        return centerX + (x - 0.5f) * 2f * halfW
    }

    fun floorY(d: Float): Float = lerp(floorTopY, floorBottomY, d.coerceIn(0f, 1f))

    fun scale(d: Float): Float = Persp.scaleAt(d)

    /** Convert a horizontal room-space length into pixels at the given depth. */
    fun lenX(fraction: Float, d: Float): Float = width * Persp.narrowAt(d) * fraction

    /** Inverse projection: screen point -> (x, d). Used by build-mode drag & drop. */
    fun unproject(screen: Offset): Pair<Float, Float> {
        val d = invLerp(floorTopY, floorBottomY, screen.y).coerceIn(0f, 1f)
        val halfW = width * 0.5f * Persp.narrowAt(d)
        val x = if (halfW < 1e-3f) 0.5f else ((screen.x - centerX) / (2f * halfW) + 0.5f)
        return x.coerceIn(0f, 1f) to d
    }

    /** Screen rect of the wall area where wall decor may hang. */
    val wallRect: Rect
        get() = Rect(bounds.left, bounds.top, bounds.right, floorTopY)
}

/** Axis-aligned bounding box in room space (x, d). */
data class Footprint(val w: Float, val depth: Float) {
    companion object {
        val NONE = Footprint(0f, 0f)
    }
}

data class RoomRect(val x0: Float, val d0: Float, val x1: Float, val d1: Float) {
    val cx: Float get() = (x0 + x1) * 0.5f
    val cd: Float get() = (d0 + d1) * 0.5f
    val w: Float get() = x1 - x0
    val h: Float get() = d1 - d0

    fun contains(x: Float, d: Float) = x in x0..x1 && d in d0..d1

    fun intersects(o: RoomRect) = x0 < o.x1 && x1 > o.x0 && d0 < o.d1 && d1 > o.d0

    fun inflate(px: Float, pd: Float = px) = RoomRect(x0 - px, d0 - pd, x1 + px, d1 + pd)

    /** Nearest point on the rect border to (x, d). */
    fun nearestBorderPoint(x: Float, d: Float): Pair<Float, Float> {
        val cx = x.coerceIn(x0, x1)
        val cd = d.coerceIn(d0, d1)
        // if the point is inside, push it out through the closest edge
        if (contains(x, d)) {
            val dl = x - x0; val dr = x1 - x; val db = d - d0; val df = d1 - d
            val m = minOf(dl, dr, db, df)
            return when (m) {
                dl -> x0 to d
                dr -> x1 to d
                db -> x to d0
                else -> x to d1
            }
        }
        return cx to cd
    }

    companion object {
        fun around(x: Float, d: Float, fp: Footprint) = RoomRect(
            x - fp.w * 0.5f, d - fp.depth * 0.5f,
            x + fp.w * 0.5f, d + fp.depth * 0.5f,
        )
    }
}

fun dist(x0: Float, d0: Float, x1: Float, d1: Float): Float {
    // depth counts a bit less than width because the band is visually shallow
    return hypot((x1 - x0), (d1 - d0) * 0.7f)
}

fun approach(current: Float, target: Float, maxDelta: Float): Float {
    val diff = target - current
    return if (abs(diff) <= maxDelta) target else current + maxDelta * (if (diff > 0) 1f else -1f)
}

fun smoothstep(t: Float): Float {
    val c = t.clamp01()
    return c * c * (3f - 2f * c)
}

fun minOf4(a: Float, b: Float, c: Float, e: Float) = min(min(a, b), min(c, e))
fun maxOf4(a: Float, b: Float, c: Float, e: Float) = max(max(a, b), max(c, e))
