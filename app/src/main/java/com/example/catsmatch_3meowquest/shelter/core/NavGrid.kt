package com.example.catsmatch_3meowquest.shelter.core

import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  NAVIGATION GRID + A* + STRING PULLING
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  One grid per floor. Cells are blocked by the *footprints* of solid objects,
 *  inflated by the cat's body radius so the cat never clips a table leg.
 *
 *  The raw A* path is then smoothed with a line-of-sight pass ("string pulling"),
 *  so the cat walks in natural diagonal lines instead of stair-stepping around
 *  the grid — this is what makes the movement read as organic rather than tile-based.
 */
class NavGrid(
    val cols: Int = 56,
    val rows: Int = 18,
    /** Walkable depth range of the floor band. */
    val dMin: Float = 0.16f,
    val dMax: Float = 0.97f,
) {
    private val blocked = BooleanArray(cols * rows)
    private var dirty = true

    fun idx(c: Int, r: Int) = r * cols + c

    fun inBounds(c: Int, r: Int) = c in 0 until cols && r in 0 until rows

    fun isBlocked(c: Int, r: Int): Boolean =
        !inBounds(c, r) || blocked[idx(c, r)]

    fun cellToRoom(c: Int, r: Int): Pair<Float, Float> {
        val x = (c + 0.5f) / cols
        val d = dMin + (r + 0.5f) / rows * (dMax - dMin)
        return x to d
    }

    fun roomToCell(x: Float, d: Float): Pair<Int, Int> {
        val c = (x * cols).toInt().coerceIn(0, cols - 1)
        val r = (((d - dMin) / (dMax - dMin)) * rows).toInt().coerceIn(0, rows - 1)
        return c to r
    }

    fun clear() {
        blocked.fill(false)
        dirty = false
    }

    /** Block every cell whose centre falls inside the inflated rect. */
    fun block(rect: RoomRect, inflate: Float = 0f) {
        val r2 = rect.inflate(inflate, inflate * 0.55f)
        val (c0, r0) = roomToCell(r2.x0, r2.d0)
        val (c1, r1) = roomToCell(r2.x1, r2.d1)
        // widen by one cell so we never leave a hairline gap the cat could squeeze through
        for (r in max(0, r0 - 1)..min(rows - 1, r1 + 1)) {
            for (c in max(0, c0 - 1)..min(cols - 1, c1 + 1)) {
                val (x, d) = cellToRoom(c, r)
                if (r2.contains(x, d)) blocked[idx(c, r)] = true
            }
        }
    }

    fun markDirty() { dirty = true }
    fun isDirty() = dirty

    /** Nearest walkable cell to the given room point (spiral search). */
    fun nearestFree(x: Float, d: Float): Pair<Int, Int>? {
        val (c0, r0) = roomToCell(x, d)
        if (!isBlocked(c0, r0)) return c0 to r0
        for (radius in 1..max(cols, rows)) {
            for (dr in -radius..radius) {
                for (dc in -radius..radius) {
                    if (abs(dr) != radius && abs(dc) != radius) continue
                    val c = c0 + dc; val r = r0 + dr
                    if (inBounds(c, r) && !isBlocked(c, r)) return c to r
                }
            }
        }
        return null
    }

    // ── A* ──────────────────────────────────────────────────────────────────
    private val gScore = FloatArray(cols * rows)
    private val cameFrom = IntArray(cols * rows)
    private val closed = BooleanArray(cols * rows)

    private data class Node(val i: Int, val f: Float)

    /**
     * @return list of room-space waypoints (x, d), already smoothed, or null if unreachable.
     */
    fun findPath(
        fromX: Float, fromD: Float,
        toX: Float, toD: Float,
    ): List<Pair<Float, Float>>? {
        val start = nearestFree(fromX, fromD) ?: return null
        val goal = nearestFree(toX, toD) ?: return null
        val si = idx(start.first, start.second)
        val gi = idx(goal.first, goal.second)
        if (si == gi) return listOf(cellToRoom(goal.first, goal.second))

        gScore.fill(Float.MAX_VALUE)
        cameFrom.fill(-1)
        closed.fill(false)
        gScore[si] = 0f

        val open = PriorityQueue<Node>(64) { a, b -> a.f.compareTo(b.f) }
        open.add(Node(si, heuristic(start.first, start.second, goal.first, goal.second)))

        var guard = 0
        while (open.isNotEmpty() && guard++ < cols * rows * 4) {
            val cur = open.poll() ?: break
            if (closed[cur.i]) continue
            closed[cur.i] = true
            if (cur.i == gi) return buildPath(gi, si)

            val cc = cur.i % cols
            val cr = cur.i / cols
            for (dr in -1..1) for (dc in -1..1) {
                if (dc == 0 && dr == 0) continue
                val nc = cc + dc; val nr = cr + dr
                if (!inBounds(nc, nr) || isBlocked(nc, nr)) continue
                // do not cut corners diagonally through two blocked neighbours
                if (dc != 0 && dr != 0 && (isBlocked(cc + dc, cr) || isBlocked(cc, cr + dr))) continue
                val ni = idx(nc, nr)
                if (closed[ni]) continue
                val step = if (dc != 0 && dr != 0) 1.41421f else 1f
                val tentative = gScore[cur.i] + step
                if (tentative < gScore[ni]) {
                    gScore[ni] = tentative
                    cameFrom[ni] = cur.i
                    open.add(Node(ni, tentative + heuristic(nc, nr, goal.first, goal.second)))
                }
            }
        }
        return null
    }

    private fun heuristic(c: Int, r: Int, gc: Int, gr: Int): Float {
        val dx = abs(c - gc).toFloat()
        val dy = abs(r - gr).toFloat()
        // octile distance
        return (dx + dy) + (1.41421f - 2f) * min(dx, dy)
    }

    private fun buildPath(goalIdx: Int, startIdx: Int): List<Pair<Float, Float>> {
        val raw = ArrayList<Int>(32)
        var i = goalIdx
        var guard = 0
        while (i != -1 && guard++ < cols * rows) {
            raw.add(i)
            if (i == startIdx) break
            i = cameFrom[i]
        }
        raw.reverse()
        return smooth(raw)
    }

    /** String pulling: drop any waypoint that can be skipped with a clear straight line. */
    private fun smooth(raw: List<Int>): List<Pair<Float, Float>> {
        if (raw.size <= 2) return raw.map { cellToRoom(it % cols, it / cols) }
        val out = ArrayList<Pair<Float, Float>>(raw.size)
        var anchor = 0
        var probe = 1
        while (probe < raw.size) {
            val next = probe + 1
            if (next >= raw.size) break
            val a = raw[anchor]; val b = raw[next]
            if (!lineOfSight(a % cols, a / cols, b % cols, b / cols)) {
                out.add(cellToRoom(raw[probe] % cols, raw[probe] / cols))
                anchor = probe
            }
            probe = next
        }
        val last = raw.last()
        out.add(cellToRoom(last % cols, last / cols))
        return out
    }

    /** Bresenham-style supercover walk; blocked if any traversed cell is blocked. */
    fun lineOfSight(c0: Int, r0: Int, c1: Int, r1: Int): Boolean {
        var x = c0; var y = r0
        val dx = abs(c1 - c0); val dy = abs(r1 - r0)
        val sx = if (c1 > c0) 1 else -1
        val sy = if (r1 > r0) 1 else -1
        var err = dx - dy
        var guard = 0
        while (guard++ < cols + rows + 8) {
            if (isBlocked(x, y)) return false
            if (x == c1 && y == r1) return true
            val e2 = 2 * err
            if (e2 > -dy) { err -= dy; x += sx }
            if (e2 < dx) { err += dx; y += sy }
        }
        return false
    }

    fun debugBlockedCount(): Int = blocked.count { it }
}

fun euclid(ax: Float, ay: Float, bx: Float, by: Float): Float =
    sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay))
