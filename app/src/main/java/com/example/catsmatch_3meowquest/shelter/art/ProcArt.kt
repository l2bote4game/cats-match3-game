package com.example.catsmatch_3meowquest.shelter.art

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.catsmatch_3meowquest.shelter.model.PlacedObject
import com.example.catsmatch_3meowquest.shelter.model.ProcKind
import kotlin.math.abs
import kotlin.math.sin

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  PROCEDURAL FURNITURE
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  The player's asset pack has no fridge, oven, sofa, armchair or table, so those
 *  are drawn in code — matching the pack's storybook look: soft fills, a dark
 *  2 px outline (#3A2A1E) and a single top-light highlight.
 *
 *  Every piece reads its animated state straight off the [PlacedObject], so a
 *  fridge door or an oven hatch opens as a real, continuously interpolated value
 *  rather than a two-frame toggle.
 */
    val OUTLINE = Color(0xFF3A2A1E)

    fun DrawScope.drawProc(
        kind: ProcKind,
        o: PlacedObject,
        cx: Float,
        baseY: Float,
        w: Float,
        h: Float,
        time: Float,
    ) {
        when (kind) {
            ProcKind.FRIDGE -> drawFridge(o, cx, baseY, w, h)
            ProcKind.STOVE -> drawStove(o, cx, baseY, w, h, time)
            ProcKind.SOFA -> drawSofa(o, cx, baseY, w, h)
            ProcKind.ARMCHAIR -> drawArmchair(o, cx, baseY, w, h)
            ProcKind.TABLE -> drawTable(o, cx, baseY, w, h)
            ProcKind.BOOKCASE -> drawSofa(o, cx, baseY, w, h)
            ProcKind.WINDOW -> Unit   // windows belong to the house shell
        }
    }

    // ── helpers ────────────────────────────────────────────────────────────

    private fun DrawScope.soft(
        l: Float, t: Float, w: Float, h: Float,
        fill: Color, radius: Float, ow: Float,
        outline: Color = OUTLINE, highlight: Boolean = true,
    ) {
        drawRoundRect(outline, Offset(l - ow, t - ow), Size(w + ow * 2, h + ow * 2),
            CornerRadius(radius + ow, radius + ow))
        drawRoundRect(fill, Offset(l, t), Size(w, h), CornerRadius(radius, radius))
        if (highlight) {
            drawRoundRect(Color.White.copy(alpha = 0.16f), Offset(l + w * 0.06f, t + h * 0.05f),
                Size(w * 0.88f, h * 0.20f), CornerRadius(radius * 0.7f, radius * 0.7f))
        }
    }

    private fun DrawScope.quad(p: List<Offset>, fill: Color, ow: Float) {
        val path = Path().apply {
            moveTo(p[0].x, p[0].y)
            for (i in 1 until p.size) lineTo(p[i].x, p[i].y)
            close()
        }
        drawPath(path, fill)
        drawPath(path, OUTLINE, style = Stroke(width = ow * 1.6f))
    }

    // ── FRIDGE ─────────────────────────────────────────────────────────────

    private fun DrawScope.drawFridge(o: PlacedObject, cx: Float, baseY: Float, w: Float, h: Float) {
        val ow = (w * 0.022f).coerceAtLeast(1.2f)
        val l = cx - w / 2f
        val t = baseY - h
        val r = w * 0.11f
        val open = o.door.coerceIn(0f, 1f)

        val bodyLight = Color(0xFFEFEAE0)
        val bodyMid = Color(0xFFDCD5C7)
        val cavity = Color(0xFF7E8A8F)

        // carcass
        soft(l, t, w, h, bodyMid, r, ow, highlight = false)

        // ── interior, revealed as the door swings ──────────────────────────
        if (open > 0.02f) {
            val il = l + w * 0.06f
            val iw = w * 0.88f
            val it0 = t + h * 0.05f
            val ih = h * 0.90f
            drawRoundRect(cavity, Offset(il, it0), Size(iw, ih), CornerRadius(r * 0.6f, r * 0.6f))
            // interior light spill
            drawRect(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF3C4).copy(alpha = 0.55f * open), Color.Transparent)
                ),
                Offset(il, it0), Size(iw, ih * 0.6f)
            )
            // shelves
            for (i in 1..3) {
                val sy = it0 + ih * (0.20f + i * 0.20f)
                drawLine(Color(0xFFB9C4C9), Offset(il + iw * 0.06f, sy), Offset(il + iw * 0.94f, sy),
                    strokeWidth = h * 0.016f)
            }
            // food boxes — one per portion in stock
            val boxes = o.stock.coerceIn(0, 6)
            val colors = listOf(Color(0xFFE07A5F), Color(0xFF81B29A), Color(0xFFF2CC8F),
                Color(0xFFB392AC), Color(0xFF7FB3D5), Color(0xFFE9A178))
            for (i in 0 until boxes) {
                val row = i / 2
                val col = i % 2
                val bx = il + iw * (0.16f + col * 0.40f)
                val by = it0 + ih * (0.30f + row * 0.20f)
                val bw = iw * 0.28f
                val bh = ih * 0.11f
                drawRoundRect(colors[i % colors.size], Offset(bx, by - bh), Size(bw, bh),
                    CornerRadius(bw * 0.18f, bw * 0.18f))
                drawRoundRect(OUTLINE.copy(alpha = 0.55f), Offset(bx, by - bh), Size(bw, bh),
                    CornerRadius(bw * 0.18f, bw * 0.18f), style = Stroke(width = ow * 0.8f))
            }
        }

        // ── doors: upper (freezer) + lower (fridge), hinged on the left ────
        val splitY = t + h * 0.36f
        drawDoorPanel(l, t, w, splitY - t, open, bodyLight, r, ow)
        drawDoorPanel(l, splitY + h * 0.012f, w, (t + h) - splitY - h * 0.012f, open, bodyLight, r, ow)

        // handles (they travel with the door)
        val hx = l + w * (0.80f) - open * w * 0.60f
        val handleW = w * 0.045f
        if (open < 0.85f) {
            drawRoundRect(Color(0xFFA9A297), Offset(hx, t + h * 0.10f), Size(handleW, h * 0.18f),
                CornerRadius(handleW, handleW))
            drawRoundRect(Color(0xFFA9A297), Offset(hx, splitY + h * 0.06f), Size(handleW, h * 0.22f),
                CornerRadius(handleW, handleW))
        }

        // a little cat magnet, because of course
        if (open < 0.4f) {
            val mx = l + w * 0.30f
            val my = t + h * 0.56f
            drawCircle(Color(0xFFF3B562), w * 0.055f, Offset(mx, my))
            drawCircle(OUTLINE, w * 0.055f, Offset(mx, my), style = Stroke(width = ow * 0.8f))
            listOf(-1f, 1f).forEach { s ->
                val e = Path().apply {
                    moveTo(mx + s * w * 0.045f, my - w * 0.030f)
                    lineTo(mx + s * w * 0.062f, my - w * 0.078f)
                    lineTo(mx + s * w * 0.012f, my - w * 0.052f)
                    close()
                }
                drawPath(e, Color(0xFFF3B562))
                drawPath(e, OUTLINE, style = Stroke(width = ow * 0.7f))
            }
        }
    }

    /** A door that swings towards the viewer: it foreshortens and reveals its inner face. */
    private fun DrawScope.drawDoorPanel(
        l: Float, t: Float, w: Float, h: Float, open: Float,
        fill: Color, r: Float, ow: Float,
    ) {
        val visW = w * (1f - 0.86f * open)
        if (visW <= w * 0.06f) return
        soft(l, t, visW, h, fill, r * 0.8f, ow)
        if (open > 0.05f) {
            // the inner (cold) face catching the light at an angle
            val edge = w * 0.10f * open
            quad(
                listOf(
                    Offset(l + visW, t + h * 0.03f),
                    Offset(l + visW + edge, t + h * 0.10f),
                    Offset(l + visW + edge, t + h * 0.90f),
                    Offset(l + visW, t + h * 0.97f),
                ),
                Color(0xFFC9D2D6), ow * 0.7f
            )
        }
    }

    // ── STOVE / OVEN ───────────────────────────────────────────────────────

    private fun DrawScope.drawStove(
        o: PlacedObject, cx: Float, baseY: Float, w: Float, h: Float, time: Float,
    ) {
        val ow = (w * 0.022f).coerceAtLeast(1.2f)
        val l = cx - w / 2f
        val t = baseY - h
        val r = w * 0.08f
        val open = o.door.coerceIn(0f, 1f)
        val baking = o.bakeProgress in 0f..1f
        val ready = o.treatsLeft > 0

        val body = Color(0xFFCFCBC2)
        val bodyDark = Color(0xFFAFAAA0)

        soft(l, t, w, h, body, r, ow, highlight = false)

        // ── cooktop ────────────────────────────────────────────────────────
        val topH = h * 0.16f
        soft(l, t, w, topH, Color(0xFF44464B), r * 0.7f, ow, highlight = false)
        for (i in 0..3) {
            val col = i % 2
            val row = i / 2
            val bx = l + w * (0.28f + col * 0.44f)
            val by = t + topH * (0.34f + row * 0.40f)
            drawOval(Color(0xFF2C2E32), Offset(bx - w * 0.10f, by - topH * 0.16f),
                Size(w * 0.20f, topH * 0.32f))
            drawOval(Color(0xFF5A5D63), Offset(bx - w * 0.075f, by - topH * 0.115f),
                Size(w * 0.15f, topH * 0.23f))
        }

        // ── oven cavity + door ─────────────────────────────────────────────
        val dl = l + w * 0.08f
        val dw = w * 0.84f
        val dt = t + h * 0.30f
        val dh = h * 0.56f

        // cavity (visible when the hatch drops)
        val glow = when {
            ready -> 1f
            baking -> 0.55f + 0.45f * sin(time * 3.1f).let { abs(it) }
            else -> 0f
        }
        drawRoundRect(Color(0xFF2A2622), Offset(dl, dt), Size(dw, dh), CornerRadius(r * 0.6f, r * 0.6f))
        if (glow > 0f || open > 0.05f) {
            drawRoundRect(
                Color(0xFFFFB347).copy(alpha = 0.20f + 0.55f * glow),
                Offset(dl + dw * 0.05f, dt + dh * 0.08f),
                Size(dw * 0.90f, dh * 0.84f),
                CornerRadius(r * 0.5f, r * 0.5f)
            )
            // baking tray with treats
            if (baking || ready) {
                val trayY = dt + dh * 0.72f
                drawRoundRect(Color(0xFF8A7B6B), Offset(dl + dw * 0.14f, trayY),
                    Size(dw * 0.72f, dh * 0.10f), CornerRadius(dh * 0.03f, dh * 0.03f))
                for (i in 0..2) {
                    val tx = dl + dw * (0.26f + i * 0.24f)
                    drawCircle(Color(0xFFD9A05B), dw * 0.055f, Offset(tx, trayY - dh * 0.01f))
                    drawCircle(Color(0xFF7A4A22), dw * 0.014f, Offset(tx - dw * 0.015f, trayY - dh * 0.02f))
                }
            }
        }

        // the hatch itself, hinged along its bottom edge
        val closedH = dh * (1f - open)
        if (closedH > dh * 0.05f) {
            soft(dl, dt + (dh - closedH), dw, closedH, bodyDark, r * 0.5f, ow, highlight = false)
            // glass window
            val gInset = dw * 0.10f
            val gH = closedH * 0.62f
            if (gH > 2f) {
                drawRoundRect(
                    Color(0xFF3A3A3E).copy(alpha = 0.92f),
                    Offset(dl + gInset, dt + (dh - closedH) + closedH * 0.20f),
                    Size(dw - gInset * 2, gH), CornerRadius(r * 0.4f, r * 0.4f)
                )
                if (glow > 0f) {
                    drawRoundRect(
                        Color(0xFFFFC46B).copy(alpha = 0.35f + 0.4f * glow),
                        Offset(dl + gInset, dt + (dh - closedH) + closedH * 0.20f),
                        Size(dw - gInset * 2, gH), CornerRadius(r * 0.4f, r * 0.4f)
                    )
                }
                drawRoundRect(
                    Color.White.copy(alpha = 0.14f),
                    Offset(dl + gInset * 1.4f, dt + (dh - closedH) + closedH * 0.24f),
                    Size((dw - gInset * 2) * 0.42f, gH * 0.34f), CornerRadius(r * 0.3f, r * 0.3f)
                )
            }
            // handle bar
            drawRoundRect(Color(0xFF8E8880),
                Offset(dl + dw * 0.06f, dt + (dh - closedH) + closedH * 0.045f),
                Size(dw * 0.88f, closedH * 0.10f),
                CornerRadius(closedH * 0.05f, closedH * 0.05f))
        }
        // dropped hatch drawn as a foreshortened slab in front of the oven
        if (open > 0.05f) {
            val drop = dh * open
            quad(
                listOf(
                    Offset(dl, dt + dh),
                    Offset(dl + dw, dt + dh),
                    Offset(dl + dw * 1.04f, dt + dh + drop * 0.34f),
                    Offset(dl - dw * 0.04f, dt + dh + drop * 0.34f),
                ),
                bodyDark, ow
            )
        }

        // ── knobs ──────────────────────────────────────────────────────────
        for (i in 0..1) {
            val kx = l + w * (0.20f + i * 0.60f)
            val ky = t + h * 0.245f
            drawCircle(Color(0xFF6E6A64), w * 0.045f, Offset(kx, ky))
            drawCircle(OUTLINE, w * 0.045f, Offset(kx, ky), style = Stroke(width = ow * 0.8f))
            drawLine(Color(0xFFECE7DF), Offset(kx, ky), Offset(kx, ky - w * 0.032f),
                strokeWidth = ow * 1.1f)
        }

        // ── steam while baking ─────────────────────────────────────────────
        if (baking) {
            for (i in 0..2) {
                val ph = ((time * 0.42f) + i * 0.33f) % 1f
                val a = (1f - ph) * 0.45f
                val sx = cx + (i - 1) * w * 0.20f + sin((time + i) * 1.7f) * w * 0.05f
                val sy = t - h * 0.02f - ph * h * 0.42f
                drawCircle(Color.White.copy(alpha = a), w * (0.05f + ph * 0.06f), Offset(sx, sy))
            }
        }
    }

    // ── SOFA ───────────────────────────────────────────────────────────────

    private fun DrawScope.drawSofa(o: PlacedObject, cx: Float, baseY: Float, w: Float, h: Float) {
        val ow = (w * 0.014f).coerceAtLeast(1.2f)
        val l = cx - w / 2f
        val t = baseY - h
        val fabric = Color(0xFFB4785E)
        val fabricLight = Color(0xFFCE9375)
        val fabricDark = Color(0xFF95614A)
        val wood = Color(0xFF7A5230)

        // legs
        listOf(0.10f, 0.90f).forEach { fx ->
            val lx = l + w * fx
            soft(lx - w * 0.018f, baseY - h * 0.16f, w * 0.036f, h * 0.16f, wood, w * 0.008f, ow * 0.7f,
                highlight = false)
        }
        // back rest
        soft(l + w * 0.03f, t, w * 0.94f, h * 0.62f, fabric, w * 0.05f, ow)
        // back cushions
        for (i in 0..2) {
            val bw = w * 0.28f
            val bx = l + w * 0.06f + i * (w * 0.295f)
            soft(bx, t + h * 0.07f, bw, h * 0.44f, fabricLight, w * 0.04f, ow * 0.8f, highlight = false)
        }
        // seat slab
        soft(l + w * 0.02f, t + h * 0.52f, w * 0.96f, h * 0.32f, fabricDark, w * 0.045f, ow)
        // seat cushions
        for (i in 0..2) {
            val bw = w * 0.29f
            val bx = l + w * 0.045f + i * (w * 0.303f)
            soft(bx, t + h * 0.50f, bw, h * 0.22f, fabricLight, w * 0.035f, ow * 0.8f)
        }
        // arms
        listOf(l + w * 0.005f, l + w * 0.895f).forEach { ax ->
            soft(ax, t + h * 0.34f, w * 0.10f, h * 0.50f, fabric, w * 0.05f, ow)
        }
    }

    // ── ARMCHAIR ───────────────────────────────────────────────────────────

    private fun DrawScope.drawArmchair(o: PlacedObject, cx: Float, baseY: Float, w: Float, h: Float) {
        val ow = (w * 0.024f).coerceAtLeast(1.2f)
        val l = cx - w / 2f
        val t = baseY - h
        val fabric = Color(0xFF8FA98C)
        val fabricLight = Color(0xFFAFC5A9)
        val fabricDark = Color(0xFF748C71)
        val wood = Color(0xFF7A5230)

        listOf(0.16f, 0.84f).forEach { fx ->
            val lx = l + w * fx
            soft(lx - w * 0.03f, baseY - h * 0.14f, w * 0.06f, h * 0.14f, wood, w * 0.012f, ow * 0.7f,
                highlight = false)
        }
        soft(l + w * 0.08f, t, w * 0.84f, h * 0.66f, fabric, w * 0.10f, ow)
        soft(l + w * 0.16f, t + h * 0.08f, w * 0.68f, h * 0.46f, fabricLight, w * 0.08f, ow * 0.8f,
            highlight = false)
        soft(l + w * 0.04f, t + h * 0.56f, w * 0.92f, h * 0.32f, fabricDark, w * 0.08f, ow)
        soft(l + w * 0.12f, t + h * 0.54f, w * 0.76f, h * 0.22f, fabricLight, w * 0.07f, ow * 0.8f)
        listOf(l, l + w * 0.86f).forEach { ax ->
            soft(ax, t + h * 0.38f, w * 0.14f, h * 0.50f, fabric, w * 0.07f, ow)
        }
    }

    // ── TABLE ──────────────────────────────────────────────────────────────

    private fun DrawScope.drawTable(o: PlacedObject, cx: Float, baseY: Float, w: Float, h: Float) {
        val ow = (w * 0.016f).coerceAtLeast(1.2f)
        val l = cx - w / 2f
        val topY = baseY - h
        val topH = h * 0.16f
        val woodTop = Color(0xFFC08A50)
        val woodSide = Color(0xFF9A6835)
        val woodLeg = Color(0xFF8A5C2E)

        // rear legs first (they read as further away)
        listOf(0.14f, 0.86f).forEach { fx ->
            val lx = l + w * fx
            soft(lx - w * 0.022f, topY + topH * 0.5f, w * 0.044f, h - topH * 0.5f - h * 0.06f,
                woodLeg.copy(alpha = 0.85f), w * 0.008f, ow * 0.6f, highlight = false)
        }
        // near legs, slightly wider apart for the perspective
        listOf(0.07f, 0.93f).forEach { fx ->
            val lx = l + w * fx
            soft(lx - w * 0.026f, topY + topH * 0.7f, w * 0.052f, h - topH * 0.7f,
                woodLeg, w * 0.009f, ow * 0.7f, highlight = false)
        }
        // apron
        soft(l + w * 0.06f, topY + topH * 0.92f, w * 0.88f, h * 0.10f, woodSide, w * 0.01f, ow * 0.7f,
            highlight = false)
        // table top — a shallow slab with a visible front edge
        soft(l, topY, w, topH, woodTop, topH * 0.35f, ow)
        drawRoundRect(woodSide, Offset(l, topY + topH * 0.62f), Size(w, topH * 0.42f),
            CornerRadius(topH * 0.2f, topH * 0.2f))
        // grain
        for (i in 0..2) {
            val gy = topY + topH * (0.22f + i * 0.14f)
            drawLine(woodSide.copy(alpha = 0.35f), Offset(l + w * 0.10f, gy), Offset(l + w * 0.90f, gy),
                strokeWidth = ow * 0.7f)
        }
    }

