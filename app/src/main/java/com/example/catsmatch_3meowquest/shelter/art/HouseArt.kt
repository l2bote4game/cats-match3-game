package com.example.catsmatch_3meowquest.shelter.art

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.catsmatch_3meowquest.shelter.core.Persp
import com.example.catsmatch_3meowquest.shelter.core.RoomGeometry
import com.example.catsmatch_3meowquest.shelter.core.lerp
import com.example.catsmatch_3meowquest.shelter.model.FloorDef
import com.example.catsmatch_3meowquest.shelter.sim.ElevPhase
import com.example.catsmatch_3meowquest.shelter.sim.Elevator
import kotlin.math.abs
import kotlin.math.sin

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  THE HOUSE SHELL
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Timber-framed cutaway matching the reference art: dark structural beams,
 *  warm plaster walls, plank floors drawn with converging perspective seams,
 *  night-blue windows and a full-height elevator shaft on the right.
 */
    val BEAM_DARK = Color(0xFF2A1810)
    val BEAM_MAIN = Color(0xFF5A3418)
    val BEAM_TRIM = Color(0xFF7E5326)
    val PLANK = Color(0xFF9A5F2E)
    val PLANK_DARK = Color(0xFF7A4520)
    val PLANK_LIGHT = Color(0xFFB4783F)
    val GLASS = Color(0xFF2C5BA8)
    val GLASS_LIGHT = Color(0xFF4C86D8)
    val NIGHT = Color(0xFF0B0E17)

    // ── ROOF ───────────────────────────────────────────────────────────────

    fun DrawScope.drawRoof(left: Float, right: Float, baseY: Float, height: Float) {
        val cx = (left + right) / 2f
        val over = (right - left) * 0.045f
        val outer = Path().apply {
            moveTo(left - over, baseY)
            lineTo(cx, baseY - height)
            lineTo(right + over, baseY)
            close()
        }
        drawPath(outer, BEAM_MAIN)
        drawPath(outer, BEAM_DARK, style = Stroke(width = (right - left) * 0.012f))

        // rafter planks following the pitch
        val inner = Path().apply {
            moveTo(left + over * 1.6f, baseY)
            lineTo(cx, baseY - height * 0.80f)
            lineTo(right - over * 1.6f, baseY)
            close()
        }
        drawPath(inner, Color(0xFF6B7280).copy(alpha = 0.35f))
        for (i in 1..4) {
            val t = i / 5f
            val y = baseY - height * 0.80f * t
            val hw = (right - left) * 0.5f * (1f - t) * 0.92f
            drawLine(BEAM_DARK.copy(alpha = 0.35f), Offset(cx - hw, y), Offset(cx + hw, y),
                strokeWidth = height * 0.022f)
        }
        // ridge beam
        drawLine(BEAM_DARK, Offset(cx, baseY - height), Offset(cx, baseY - height * 0.20f),
            strokeWidth = (right - left) * 0.016f)
    }

    // ── ONE FLOOR ──────────────────────────────────────────────────────────

    /**
     * @param geo      geometry of this floor's interior
     * @param beamY    top of the structural beam under this floor
     * @param beamH    beam thickness
     */
    fun DrawScope.drawRoomShell(
        geo: RoomGeometry, def: FloorDef, beamY: Float, beamH: Float, time: Float,
    ) {
        val b = geo.bounds

        // ── rear wall ──────────────────────────────────────────────────────
        drawRect(
            Brush.verticalGradient(
                listOf(def.wallColor.copy(alpha = 0.55f), def.wallColor),
                startY = b.top, endY = geo.floorTopY
            ),
            Offset(b.left, b.top), Size(b.width, geo.floorTopY - b.top)
        )
        // soft vignette in the corners so the room feels enclosed
        drawRect(
            Brush.horizontalGradient(
                0f to Color.Black.copy(alpha = 0.22f),
                0.18f to Color.Transparent,
                0.82f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.22f),
                startX = b.left, endX = b.right
            ),
            Offset(b.left, b.top), Size(b.width, geo.floorTopY - b.top)
        )

        // ── windows ────────────────────────────────────────────────────────
        if (def.hasWindows) {
            listOf(0.072f, 0.928f).forEach { wx ->
                drawWindow(geo, wx, time)
            }
        }

        // ── plank floor in perspective ─────────────────────────────────────
        val fTop = geo.floorTopY
        val fBot = geo.floorBottomY
        drawRect(
            Brush.verticalGradient(listOf(PLANK_DARK, PLANK, PLANK_LIGHT), startY = fTop, endY = fBot),
            Offset(b.left, fTop), Size(b.width, fBot - fTop)
        )
        // horizontal plank seams get closer together towards the back wall
        for (i in 1..5) {
            val t = (i / 6f)
            val y = lerp(fTop, fBot, t * t)
            drawLine(PLANK_DARK.copy(alpha = 0.55f), Offset(b.left, y), Offset(b.right, y),
                strokeWidth = 1.4f)
        }
        // converging vertical seams — the strongest perspective cue in the scene
        for (i in 0..9) {
            val xn = i / 9f
            val xTop = geo.projectX(xn, 0f)
            val xBot = geo.projectX(xn, 1f)
            drawLine(PLANK_DARK.copy(alpha = 0.30f), Offset(xTop, fTop), Offset(xBot, fBot),
                strokeWidth = 1.2f)
        }
        // where the wall meets the floor
        drawLine(Color.Black.copy(alpha = 0.35f), Offset(b.left, fTop), Offset(b.right, fTop),
            strokeWidth = 2.4f)

        // ── skirting / structural beam under the floor ─────────────────────
        drawRect(BEAM_MAIN, Offset(b.left - b.width * 0.02f, beamY),
            Size(b.width * 1.04f, beamH))
        drawRect(BEAM_TRIM.copy(alpha = 0.55f), Offset(b.left - b.width * 0.02f, beamY),
            Size(b.width * 1.04f, beamH * 0.28f))
        drawRect(BEAM_DARK.copy(alpha = 0.7f), Offset(b.left - b.width * 0.02f, beamY + beamH * 0.78f),
            Size(b.width * 1.04f, beamH * 0.22f))
    }

    private fun DrawScope.drawWindow(geo: RoomGeometry, xn: Float, time: Float) {
        val b = geo.bounds
        val w = b.width * 0.058f
        val h = (geo.floorTopY - b.top) * 0.46f
        val cx = geo.projectX(xn, 0f)
        val top = b.top + (geo.floorTopY - b.top) * 0.24f
        val frame = w * 0.20f

        drawRoundRect(BEAM_MAIN, Offset(cx - w / 2 - frame, top - frame),
            Size(w + frame * 2, h + frame * 2), CornerRadius(frame * 0.6f, frame * 0.6f))
        drawRoundRect(BEAM_TRIM, Offset(cx - w / 2 - frame * 0.55f, top - frame * 0.55f),
            Size(w + frame * 1.1f, h + frame * 1.1f), CornerRadius(frame * 0.5f, frame * 0.5f))
        drawRect(
            Brush.verticalGradient(listOf(GLASS_LIGHT, GLASS, NIGHT)),
            Offset(cx - w / 2, top), Size(w, h)
        )
        // mullions
        drawLine(BEAM_MAIN, Offset(cx, top), Offset(cx, top + h), strokeWidth = w * 0.13f)
        drawLine(BEAM_MAIN, Offset(cx - w / 2, top + h * 0.5f), Offset(cx + w / 2, top + h * 0.5f),
            strokeWidth = w * 0.13f)
        // a moon-lit glint that drifts slowly
        val g = (sin(time * 0.35f + xn * 6f) * 0.5f + 0.5f)
        drawRect(Color.White.copy(alpha = 0.10f + 0.10f * g),
            Offset(cx - w * 0.42f, top + h * 0.06f), Size(w * 0.30f, h * 0.34f))
    }

    // ── STRUCTURAL FRAME ───────────────────────────────────────────────────

    fun DrawScope.drawPillars(left: Float, right: Float, top: Float, bottom: Float, thickness: Float) {
        drawRect(BEAM_MAIN, Offset(left - thickness, top), Size(thickness, bottom - top))
        drawRect(BEAM_MAIN, Offset(right, top), Size(thickness, bottom - top))
        drawRect(BEAM_TRIM.copy(alpha = 0.4f), Offset(left - thickness * 0.8f, top),
            Size(thickness * 0.25f, bottom - top))
        drawRect(BEAM_TRIM.copy(alpha = 0.4f), Offset(right + thickness * 0.55f, top),
            Size(thickness * 0.25f, bottom - top))
    }

    // ── ELEVATOR ───────────────────────────────────────────────────────────

    /**
     * Screen rect of the shaft opening on this floor. Shared by the shaft, the doors and
     * the clip used when drawing a cat that is standing inside the cab.
     */
    fun shaftRect(geo: RoomGeometry): Rect {
        val cx = geo.projectX(Elevator.SHAFT_X, 0f)
        val w = geo.width * Elevator.DOOR_W * 1.05f
        val h = (geo.floorTopY - geo.bounds.top) * 0.82f
        return Rect(cx - w / 2f, geo.floorTopY - h, cx + w / 2f, geo.floorTopY)
    }

    /** Shaft recess + cab interior, drawn behind everything else on the floor. */
    fun DrawScope.drawElevatorShaft(geo: RoomGeometry, cabHere: Float) {
        val cx = geo.projectX(Elevator.SHAFT_X, 0f)
        val w = geo.width * Elevator.DOOR_W * 1.05f
        val h = (geo.floorTopY - geo.bounds.top) * 0.82f
        val top = geo.floorTopY - h
        val frame = w * 0.16f

        // door frame
        drawRoundRect(BEAM_MAIN, Offset(cx - w / 2 - frame, top - frame),
            Size(w + frame * 2, h + frame), CornerRadius(frame * 0.4f, frame * 0.4f))
        drawRoundRect(BEAM_TRIM, Offset(cx - w / 2 - frame * 0.5f, top - frame * 0.5f),
            Size(w + frame, h + frame * 0.5f), CornerRadius(frame * 0.3f, frame * 0.3f))

        // shaft void
        drawRect(Color(0xFF14171E), Offset(cx - w / 2, top), Size(w, h))

        // cab interior, faded in by how close the cab is to this floor
        if (cabHere > 0.02f) {
            drawRect(Color(0xFF6E747E).copy(alpha = cabHere), Offset(cx - w / 2, top), Size(w, h))
            drawRect(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF0C4).copy(alpha = 0.30f * cabHere), Color.Transparent)
                ),
                Offset(cx - w / 2, top), Size(w, h * 0.55f)
            )
            // handrail
            drawLine(Color(0xFF9BA2AC).copy(alpha = cabHere),
                Offset(cx - w * 0.38f, top + h * 0.56f), Offset(cx + w * 0.38f, top + h * 0.56f),
                strokeWidth = w * 0.055f)
        }
    }

    /** Sliding doors + call panel + floor indicator, drawn in front of the cats. */
    fun DrawScope.drawElevatorDoors(
        geo: RoomGeometry, openness: Float, called: Boolean, elevator: Elevator,
        floorIndex: Int, time: Float,
    ) {
        val cx = geo.projectX(Elevator.SHAFT_X, 0f)
        val w = geo.width * Elevator.DOOR_W * 1.05f
        val h = (geo.floorTopY - geo.bounds.top) * 0.82f
        val top = geo.floorTopY - h

        val open = openness.coerceIn(0f, 1f)
        val leafW = w / 2f * (1f - open)

        listOf(-1f, 1f).forEach { side ->
            if (leafW <= 0.6f) return@forEach
            val l = if (side < 0) cx - w / 2f else cx + w / 2f - leafW
            drawRect(
                Brush.horizontalGradient(
                    listOf(Color(0xFF8D949E), Color(0xFFB6BDC6), Color(0xFF7C838C)),
                    startX = l, endX = l + leafW
                ),
                Offset(l, top), Size(leafW, h)
            )
            // vertical brushed-metal grooves
            var gx = l + leafW * 0.22f
            while (gx < l + leafW * 0.95f) {
                drawLine(Color(0xFF6C737C).copy(alpha = 0.55f), Offset(gx, top + h * 0.04f),
                    Offset(gx, top + h * 0.96f), strokeWidth = 1.1f)
                gx += leafW * 0.26f
            }
            drawRect(Color(0xFF5C636C), Offset(l, top), Size(leafW, h), style = Stroke(width = 1.6f))
        }
        // centre seam shadow
        if (open < 0.05f) {
            drawLine(Color(0xFF4A5058), Offset(cx, top), Offset(cx, top + h), strokeWidth = 2f)
        }

        // ── call panel ─────────────────────────────────────────────────────
        val pw = w * 0.30f
        val ph = h * 0.30f
        val px = cx + w / 2f + w * 0.22f
        val py = top + h * 0.30f
        drawRoundRect(BEAM_MAIN, Offset(px - pw / 2 - 2f, py - 2f), Size(pw + 4f, ph + 4f),
            CornerRadius(4f, 4f))
        drawRoundRect(Color(0xFF3A2E22), Offset(px - pw / 2, py), Size(pw, ph),
            CornerRadius(3f, 3f))

        val pulse = 0.65f + 0.35f * abs(sin(time * 3.4f))
        listOf(0, 1).forEach { i ->
            val by = py + ph * (0.26f + i * 0.44f)
            val lit = called && (if (i == 0) elevator.currentFloor <= floorIndex else elevator.currentFloor >= floorIndex)
            val c = if (called) Color(0xFFFFB74D).copy(alpha = if (lit) pulse else 0.55f * pulse)
            else Color(0xFF6E5C46)
            val s = pw * 0.24f
            val tri = Path().apply {
                if (i == 0) {
                    moveTo(px, by - s); lineTo(px - s, by + s * 0.7f); lineTo(px + s, by + s * 0.7f)
                } else {
                    moveTo(px, by + s); lineTo(px - s, by - s * 0.7f); lineTo(px + s, by - s * 0.7f)
                }
                close()
            }
            drawPath(tri, c)
            if (called) drawPath(tri, Color(0xFFFFE0A3).copy(alpha = 0.5f * pulse),
                style = Stroke(width = 1.4f))
        }

        // ── floor indicator above the doors ────────────────────────────────
        val iw = w * 0.62f
        val ih = h * 0.13f
        val ix = cx - iw / 2f
        val iy = top - ih * 1.5f
        drawRoundRect(BEAM_DARK, Offset(ix - 2f, iy - 2f), Size(iw + 4f, ih + 4f),
            CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFF161A1F), Offset(ix, iy), Size(iw, ih), CornerRadius(2f, 2f))
        val dir = elevator.direction
        val arrowC = when {
            dir > 0 -> Color(0xFF7ED957)
            dir < 0 -> Color(0xFFFF8A65)
            else -> Color(0xFF4B535C)
        }
        val ax = ix + iw * 0.22f
        val ay = iy + ih * 0.5f
        val s = ih * 0.30f
        val arrow = Path().apply {
            if (dir >= 0) { moveTo(ax, ay - s); lineTo(ax - s, ay + s); lineTo(ax + s, ay + s) }
            else { moveTo(ax, ay + s); lineTo(ax - s, ay - s); lineTo(ax + s, ay - s) }
            close()
        }
        drawPath(arrow, arrowC)
    }

    /** Small overlay for a locked floor. */
    fun DrawScope.drawLockedOverlay(rect: Rect) {
        drawRect(Color(0xFF07090E).copy(alpha = 0.62f), Offset(rect.left, rect.top),
            Size(rect.width, rect.height))
    }

    /** Perspective factor helper re-exported for the object layer. */
    fun narrow(d: Float) = Persp.narrowAt(d)

