package com.example.catsmatch_3meowquest.shelter.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.catsmatch_3meowquest.shelter.core.lerp
import com.example.catsmatch_3meowquest.shelter.model.CatPalette
import com.example.catsmatch_3meowquest.shelter.model.FurPattern
import com.example.catsmatch_3meowquest.shelter.sim.CatAgent
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  PROCEDURAL CAT
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  The cat is assembled from layered primitives every frame, driven entirely by
 *  the [com.example.catsmatch_3meowquest.shelter.sim.CatPose] the simulation produced.
 *  Nothing is baked, so the same rig covers walking, jumping, sleeping curled up,
 *  eating head-down, grooming, scratching and swatting things off a shelf.
 *
 *  Layer order (back to front):
 *    shadow → far tail → far legs → body → near legs → near tail → head → face → overlays
 *
 *  `u` is the cat's body length in pixels; every proportion below is expressed
 *  as a fraction of `u`, so the whole rig scales with perspective depth for free.
 */
    private const val OUTLINE_W = 0.030f

    fun DrawScope.drawCat(cat: CatAgent, cx: Float, feetY: Float, u: Float) {
        val p = cat.pose
        val pal = cat.palette
        val f = if (cat.facing >= 0f) 1f else -1f
        val sit = p.sitting.coerceIn(0f, 1f)
        val curl = p.curled.coerceIn(0f, 1f)
        val squash = p.squash
        val bob = p.bodyBob * u

        val outline = Color(0xFF2E2118)
        val ow = (u * OUTLINE_W).coerceAtLeast(1.1f)

        fun mix(stand: Float, seated: Float, curled: Float): Float =
            lerp(lerp(stand, seated, sit), curled, curl)

        // ── contact shadow: two stacked ovals fake a soft penumbra ─────────
        drawOval(
            color = Color.Black.copy(alpha = 0.10f),
            topLeft = Offset(cx - u * 0.52f, feetY - u * 0.075f),
            size = Size(u * 1.04f, u * 0.15f),
        )
        drawOval(
            color = Color.Black.copy(alpha = 0.14f),
            topLeft = Offset(cx - u * 0.36f, feetY - u * 0.050f),
            size = Size(u * 0.72f, u * 0.10f),
        )

        // ── anchors ────────────────────────────────────────────────────────
        val bodyW = u * mix(1.06f, 0.84f, 1.00f)
        val bodyH = u * mix(0.50f, 0.66f, 0.84f) * squash
        val bodyCy = feetY - u * mix(0.42f, 0.44f, 0.44f) * squash - bob

        val headR = u * mix(0.265f, 0.270f, 0.255f)
        var headCx = cx + f * u * mix(0.46f, 0.33f, 0.31f)
        var headCy = feetY - u * mix(0.78f, 0.94f, 0.55f) * squash - bob
        // head-down (eating / drinking / grooming)
        headCy += p.headDown * u * 0.40f
        headCx += f * p.headDown * u * 0.13f
        // look up (waiting for the lift, watching the window)
        headCy -= p.lookUp * u * 0.10f

        val tilt = (p.headTilt + p.bodyTilt * 0.4f)

        // ── far tail ───────────────────────────────────────────────────────
        if (curl < 0.6f) drawTail(cx, bodyCy, u, f, p.tailPhase, p.tailCurl, pal.furDark, outline, ow, far = true)

        // ── legs (far pair) ────────────────────────────────────────────────
        if (curl < 0.55f) {
            drawLegPair(cx, feetY, u, f, p, sit, pal.furDark, outline, ow, far = true, alpha = 1f - curl * 1.6f)
        }

        // ── body ───────────────────────────────────────────────────────────
        rotate(degrees = p.bodyTilt * 18f, pivot = Offset(cx, bodyCy)) {
            drawOval(
                color = outline,
                topLeft = Offset(cx - bodyW / 2f - ow, bodyCy - bodyH / 2f - ow),
                size = Size(bodyW + ow * 2, bodyH + ow * 2),
            )
            drawOval(
                color = pal.fur,
                topLeft = Offset(cx - bodyW / 2f, bodyCy - bodyH / 2f),
                size = Size(bodyW, bodyH),
            )
            // belly highlight
            drawOval(
                color = pal.belly.copy(alpha = 0.85f),
                topLeft = Offset(cx - bodyW * 0.30f + f * bodyW * 0.06f, bodyCy - bodyH * 0.02f),
                size = Size(bodyW * 0.58f, bodyH * 0.46f),
            )
            // top light
            drawOval(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(cx - bodyW * 0.34f, bodyCy - bodyH * 0.44f),
                size = Size(bodyW * 0.62f, bodyH * 0.30f),
            )
            drawPattern(cx, bodyCy, bodyW, bodyH, f, pal, ow)
        }

        // ── legs (near pair) ───────────────────────────────────────────────
        if (curl < 0.55f) {
            drawLegPair(cx, feetY, u, f, p, sit, pal.fur, outline, ow, far = false, alpha = 1f - curl * 1.6f)
        }

        // ── near tail ──────────────────────────────────────────────────────
        drawTail(cx, bodyCy, u, f, p.tailPhase, p.tailCurl + curl * 0.9f, pal.fur, outline, ow, far = false)

        // ── paw reach (playing / swatting / grooming) ──────────────────────
        if (p.pawReach > 0.02f && curl < 0.5f) {
            val reach = p.pawReach
            val px = cx + f * u * (0.42f + reach * 0.34f)
            val py = feetY - u * (0.26f + reach * 0.30f) - bob
            drawLine(outline, Offset(cx + f * u * 0.30f, feetY - u * 0.30f), Offset(px, py),
                strokeWidth = u * 0.135f + ow * 2f)
            drawLine(pal.fur, Offset(cx + f * u * 0.30f, feetY - u * 0.30f), Offset(px, py),
                strokeWidth = u * 0.135f)
            drawCircle(outline, u * 0.085f + ow, Offset(px, py))
            drawCircle(pal.belly, u * 0.085f, Offset(px, py))
        }

        // ── head ───────────────────────────────────────────────────────────
        rotate(degrees = tilt * 26f, pivot = Offset(headCx, headCy)) {
            drawEars(headCx, headCy, headR, f, p.earTwitch, pal, outline, ow)

            drawCircle(outline, headR + ow, Offset(headCx, headCy))
            drawCircle(pal.fur, headR, Offset(headCx, headCy))
            // cheeks / muzzle
            drawOval(
                color = pal.belly,
                topLeft = Offset(headCx + f * headR * 0.02f - headR * 0.52f, headCy + headR * 0.10f),
                size = Size(headR * 1.04f, headR * 0.76f),
            )
            drawCircle(Color.White.copy(alpha = 0.13f), headR * 0.55f,
                Offset(headCx - f * headR * 0.22f, headCy - headR * 0.34f))

            if (pal.pattern == FurPattern.TABBY) {
                val sw = headR * 0.14f
                for (i in 0..2) {
                    val yy = headCy - headR * (0.66f - i * 0.16f)
                    drawLine(pal.stripe, Offset(headCx - headR * 0.26f, yy),
                        Offset(headCx + headR * 0.26f, yy), strokeWidth = sw)
                }
            }

            drawFace(headCx, headCy, headR, f, p.eyeOpen, pal, outline, ow, curl)
        }

        // ── carried item (baking event) ────────────────────────────────────
        cat.carrying?.let {
            val ix = headCx + f * headR * 0.85f
            val iy = headCy + headR * 0.55f
            drawCircle(outline, u * 0.115f + ow, Offset(ix, iy))
            drawCircle(Color(0xFFF3D9A4), u * 0.115f, Offset(ix, iy))
            drawCircle(Color(0xFFCFA76A), u * 0.055f, Offset(ix - u * 0.03f, iy - u * 0.02f))
        }

        // ── sleep particles ────────────────────────────────────────────────
        if (curl > 0.6f) {
            val t = cat.animTime
            for (i in 0..2) {
                val ph = (t * 0.55f + i * 0.34f) % 1f
                val a = (1f - ph) * 0.75f
                val zx = headCx + f * headR * (0.9f + ph * 1.1f)
                val zy = headCy - headR * (0.5f + ph * 1.6f)
                drawZ(zx, zy, headR * (0.30f + ph * 0.20f), Color(0xFF6EA8D8).copy(alpha = a))
            }
        }
    }

    // ── sub-renderers ──────────────────────────────────────────────────────

    private fun DrawScope.drawPattern(
        cx: Float, cy: Float, w: Float, h: Float, f: Float, pal: CatPalette, ow: Float,
    ) {
        when (pal.pattern) {
            FurPattern.TABBY -> {
                for (i in 0..3) {
                    val t = 0.22f + i * 0.17f
                    val x = cx - w * 0.5f + w * t
                    val path = Path().apply {
                        moveTo(x, cy - h * 0.42f)
                        quadraticTo(x + w * 0.035f, cy - h * 0.16f, x - w * 0.01f, cy + h * 0.04f)
                    }
                    drawPath(path, pal.stripe.copy(alpha = 0.75f), style = Stroke(width = h * 0.11f))
                }
            }
            FurPattern.PATCHED -> {
                drawOval(pal.stripe.copy(alpha = 0.5f),
                    Offset(cx - w * 0.42f, cy - h * 0.34f), Size(w * 0.30f, h * 0.42f))
                drawOval(pal.stripe.copy(alpha = 0.42f),
                    Offset(cx + w * 0.10f, cy - h * 0.12f), Size(w * 0.26f, h * 0.36f))
            }
            FurPattern.TUXEDO -> {
                drawOval(pal.belly,
                    Offset(cx + f * w * 0.16f - w * 0.16f, cy - h * 0.14f), Size(w * 0.34f, h * 0.62f))
            }
            FurPattern.SOCKS, FurPattern.SOLID -> Unit
        }
    }

    private fun DrawScope.drawEars(
        hx: Float, hy: Float, r: Float, f: Float, twitch: Float,
        pal: CatPalette, outline: Color, ow: Float,
    ) {
        val tw = twitch * 0.35f
        listOf(-1f, 1f).forEach { side ->
            val bx = hx + side * r * 0.62f
            val by = hy - r * 0.60f
            val tipX = bx + side * r * 0.30f + (if (side > 0) tw * r * 0.4f else 0f)
            val tipY = by - r * 0.76f - (if (side > 0) tw * r * 0.18f else 0f)
            val outer = Path().apply {
                moveTo(bx - side * r * 0.30f, by + r * 0.22f)
                lineTo(tipX, tipY)
                lineTo(bx + side * r * 0.34f, by + r * 0.26f)
                close()
            }
            drawPath(outer, outline, style = Stroke(width = ow * 2.4f))
            drawPath(outer, pal.fur)
            val inner = Path().apply {
                moveTo(bx - side * r * 0.13f, by + r * 0.16f)
                lineTo(tipX - side * r * 0.02f, tipY + r * 0.26f)
                lineTo(bx + side * r * 0.20f, by + r * 0.18f)
                close()
            }
            drawPath(inner, Color(0xFFE79EA8).copy(alpha = 0.9f))
        }
    }

    private fun DrawScope.drawFace(
        hx: Float, hy: Float, r: Float, f: Float, eyeOpen: Float,
        pal: CatPalette, outline: Color, ow: Float, curl: Float,
    ) {
        val open = if (curl > 0.55f) 0f else eyeOpen
        val eyeY = hy - r * 0.06f
        val eyeDx = r * 0.36f
        val eyeR = r * 0.155f

        listOf(-1f, 1f).forEach { side ->
            val ex = hx + side * eyeDx + f * r * 0.06f
            if (open < 0.18f) {
                // closed / blinking — happy arc
                val path = Path().apply {
                    moveTo(ex - eyeR * 1.15f, eyeY)
                    quadraticTo(ex, eyeY - eyeR * 1.15f, ex + eyeR * 1.15f, eyeY)
                }
                drawPath(path, outline, style = Stroke(width = r * 0.075f))
            } else {
                drawOval(outline,
                    Offset(ex - eyeR - ow * 0.6f, eyeY - eyeR * 1.25f * open - ow * 0.6f),
                    Size((eyeR + ow * 0.6f) * 2f, (eyeR * 1.25f * open + ow * 0.6f) * 2f))
                drawOval(Color.White,
                    Offset(ex - eyeR, eyeY - eyeR * 1.25f * open),
                    Size(eyeR * 2f, eyeR * 2.5f * open))
                drawOval(pal.eye,
                    Offset(ex - eyeR * 0.72f, eyeY - eyeR * 1.05f * open),
                    Size(eyeR * 1.44f, eyeR * 2.1f * open))
                // slit pupil
                drawOval(Color(0xFF1B1B22),
                    Offset(ex - eyeR * 0.22f + f * eyeR * 0.16f, eyeY - eyeR * 0.95f * open),
                    Size(eyeR * 0.44f, eyeR * 1.9f * open))
                drawCircle(Color.White.copy(alpha = 0.9f), eyeR * 0.28f,
                    Offset(ex - eyeR * 0.30f, eyeY - eyeR * 0.62f * open))
            }
        }

        // nose
        val nx = hx + f * r * 0.06f
        val ny = hy + r * 0.30f
        val nose = Path().apply {
            moveTo(nx - r * 0.11f, ny - r * 0.05f)
            lineTo(nx + r * 0.11f, ny - r * 0.05f)
            lineTo(nx, ny + r * 0.10f)
            close()
        }
        drawPath(nose, Color(0xFFE58BA0))
        drawPath(nose, outline, style = Stroke(width = ow * 0.9f))

        // mouth
        val mouth = Path().apply {
            moveTo(nx, ny + r * 0.10f)
            lineTo(nx, ny + r * 0.20f)
            moveTo(nx - r * 0.20f, ny + r * 0.30f)
            quadraticTo(nx - r * 0.09f, ny + r * 0.20f, nx, ny + r * 0.20f)
            quadraticTo(nx + r * 0.09f, ny + r * 0.20f, nx + r * 0.20f, ny + r * 0.30f)
        }
        drawPath(mouth, outline, style = Stroke(width = ow * 0.85f))

        // whiskers
        val wAlpha = outline.copy(alpha = 0.55f)
        listOf(-1f, 1f).forEach { side ->
            for (i in 0..2) {
                val y0 = ny - r * 0.02f + i * r * 0.11f
                val len = r * (0.72f - i * 0.06f)
                drawLine(wAlpha,
                    Offset(nx + side * r * 0.14f, y0),
                    Offset(nx + side * (r * 0.14f + len), y0 - r * 0.10f + i * r * 0.09f),
                    strokeWidth = ow * 0.7f)
            }
        }
    }

    private fun DrawScope.drawLegPair(
        cx: Float, feetY: Float, u: Float, f: Float,
        p: com.example.catsmatch_3meowquest.shelter.sim.CatPose,
        sit: Float, color: Color, outline: Color, ow: Float, far: Boolean, alpha: Float,
    ) {
        if (alpha <= 0.02f) return
        val phase = p.legPhase + (if (far) PI.toFloat() else 0f)
        val amp = 0.16f * u * (if (p.legPhase == 0f) 0f else 1f)
        val zOff = if (far) -u * 0.055f else u * 0.02f
        val legLen = u * lerp(0.34f, 0.22f, sit) * p.legLift
        val lw = u * 0.105f

        // front leg
        val fx = cx + f * u * 0.30f + zOff
        val fSwing = sin(phase) * amp
        val fLift = (abs(sin(phase)) * amp * 0.55f) * (if (p.legPhase == 0f) 0f else 1f)
        drawLegSegment(fx, feetY - legLen - u * 0.06f, fx + fSwing, feetY - fLift,
            lw, color.copy(alpha = alpha), outline.copy(alpha = alpha), ow)

        // back leg (folded when sitting)
        val bx = cx - f * u * 0.32f + zOff
        val bSwing = sin(phase + PI.toFloat()) * amp
        val bLift = (abs(sin(phase + PI.toFloat())) * amp * 0.55f) * (if (p.legPhase == 0f) 0f else 1f)
        val backLen = legLen * lerp(1f, 0.55f, sit)
        drawLegSegment(bx, feetY - backLen - u * 0.06f, bx + bSwing, feetY - bLift,
            lw * lerp(1f, 1.35f, sit), color.copy(alpha = alpha), outline.copy(alpha = alpha), ow)
    }

    private fun DrawScope.drawLegSegment(
        x0: Float, y0: Float, x1: Float, y1: Float,
        w: Float, color: Color, outline: Color, ow: Float,
    ) {
        drawLine(outline, Offset(x0, y0), Offset(x1, y1), strokeWidth = w + ow * 2f)
        drawLine(color, Offset(x0, y0), Offset(x1, y1), strokeWidth = w)
        drawCircle(outline, w * 0.58f + ow * 0.8f, Offset(x1, y1))
        drawCircle(color, w * 0.58f, Offset(x1, y1))
    }

    private fun DrawScope.drawTail(
        cx: Float, bodyCy: Float, u: Float, f: Float,
        phase: Float, curl: Float, color: Color, outline: Color, ow: Float, far: Boolean,
    ) {
        if (far) return   // the far tail is hidden behind the body in this camera
        val baseX = cx - f * u * 0.50f
        val baseY = bodyCy + u * 0.06f
        val wag = sin(phase * 2.1f) * u * 0.10f
        val up = curl.coerceIn(-0.5f, 1.2f)

        val c1x = baseX - f * u * 0.34f
        val c1y = baseY - u * (0.10f + up * 0.30f) + wag * 0.4f
        val c2x = baseX - f * u * 0.52f
        val c2y = baseY - u * (0.34f + up * 0.62f) + wag
        val ex = baseX - f * u * (0.34f - up * 0.24f)
        val ey = baseY - u * (0.58f + up * 0.74f) + wag * 0.7f

        val path = Path().apply {
            moveTo(baseX, baseY)
            cubicTo(c1x, c1y, c2x, c2y, ex, ey)
        }
        drawPath(path, outline, style = Stroke(width = u * 0.155f + ow * 2f))
        drawPath(path, color, style = Stroke(width = u * 0.155f))
        drawCircle(outline, u * 0.088f + ow, Offset(ex, ey))
        drawCircle(color, u * 0.088f, Offset(ex, ey))
    }

    private fun DrawScope.drawZ(x: Float, y: Float, s: Float, color: Color) {
        val path = Path().apply {
            moveTo(x - s * 0.5f, y - s * 0.5f)
            lineTo(x + s * 0.5f, y - s * 0.5f)
            lineTo(x - s * 0.5f, y + s * 0.5f)
            lineTo(x + s * 0.5f, y + s * 0.5f)
        }
        drawPath(path, color, style = Stroke(width = s * 0.22f))
    }

