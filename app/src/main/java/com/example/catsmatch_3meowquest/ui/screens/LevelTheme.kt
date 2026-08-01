package com.example.catsmatch_3meowquest.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  LOCATIONS
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Every backdrop here is drawn in code. The photo backdrops that used to sit
 *  behind the board were stock screenshots — they carried another game's grid and
 *  UI, which showed through and made the board hard to read. Painting the scenes
 *  procedurally means there is nothing behind the board except what belongs there,
 *  the palette can be tuned to keep the cats readable, and adding a new location
 *  costs a few lines instead of an asset hunt.
 *
 *  Ten locations, five levels each, in the order the player meets them.
 */
enum class Location {
    COSY_HOME,      // 1–5    soft morning sky over little roofs
    FLOWER_MEADOW,  // 6–10   lilac dawn over a flower field
    CAT_GARDEN,     // 11–15  mint garden with hedges and tulips
    SUNNY_BEACH,    // 16–20  turquoise sea, warm sand
    RAINY_WINDOW,   // 21–25  cosy grey rain
    AUTUMN_PARK,    // 26–30  amber trees, falling leaves
    WINTER_NIGHT,   // 31–35  blue snow under a big moon
    PUMPKIN_EVE,    // 36–40  purple halloween sky
    AURORA_PEAKS,   // 41–45  northern lights over mountains
    CAT_SPACE,      // 46–50  nebula, stars and a ringed planet
}

data class LevelTheme(
    val location: Location,
    /** Board panel — tinted from the scene so the board belongs to the place. */
    val panelTop: Color,
    val panelBottom: Color,
    val panelEdge: Color,
    val slotFill: Color,
    val slotEdge: Color,
    /** Accent used by HUD chips and the booster tray. */
    val accent: Color,
    val accentDark: Color,
)

private fun themeOf(loc: Location): LevelTheme = when (loc) {
    Location.COSY_HOME -> LevelTheme(loc,
        Color(0xFF9FB0EC), Color(0xFF7F90D0), Color(0xFFFFF6E4),
        Color(0x2E1B245C), Color(0x66FFFFFF), Color(0xFFFFB74D), Color(0xFFE65100))
    Location.FLOWER_MEADOW -> LevelTheme(loc,
        Color(0xFFC49BE0), Color(0xFFA57BC8), Color(0xFFFFF0FA),
        Color(0x2E3A1B54), Color(0x66FFFFFF), Color(0xFFF06292), Color(0xFFAD1457))
    Location.CAT_GARDEN -> LevelTheme(loc,
        Color(0xFF8FCFA8), Color(0xFF6DB48C), Color(0xFFF4FFE9),
        Color(0x2E12402C), Color(0x66FFFFFF), Color(0xFF66BB6A), Color(0xFF2E7D32))
    Location.SUNNY_BEACH -> LevelTheme(loc,
        Color(0xFF7CCBDD), Color(0xFF57A8BE), Color(0xFFFFF7E0),
        Color(0x2E0C3A46), Color(0x66FFFFFF), Color(0xFFFFCA28), Color(0xFFEF6C00))
    Location.RAINY_WINDOW -> LevelTheme(loc,
        Color(0xFF95A8C4), Color(0xFF7688A6), Color(0xFFF2F7FF),
        Color(0x2E17233A), Color(0x66FFFFFF), Color(0xFF90CAF9), Color(0xFF1565C0))
    Location.AUTUMN_PARK -> LevelTheme(loc,
        Color(0xFFD9A06B), Color(0xFFB87F4E), Color(0xFFFFF1DC),
        Color(0x2E4A2611), Color(0x66FFFFFF), Color(0xFFFF8A65), Color(0xFFBF360C))
    Location.WINTER_NIGHT -> LevelTheme(loc,
        Color(0xFF7E93C8), Color(0xFF5F73A8), Color(0xFFEAF3FF),
        Color(0x2E101B36), Color(0x66FFFFFF), Color(0xFF80DEEA), Color(0xFF00838F))
    Location.PUMPKIN_EVE -> LevelTheme(loc,
        Color(0xFF7E5EA8), Color(0xFF5E428A), Color(0xFFFFDCA8),
        Color(0x331A0F33), Color(0x66FFE0B2), Color(0xFFFFA726), Color(0xFFE65100))
    Location.AURORA_PEAKS -> LevelTheme(loc,
        Color(0xFF5F8FB0), Color(0xFF467291), Color(0xFFE6FFF6),
        Color(0x2E0A2333), Color(0x66FFFFFF), Color(0xFF4DD0E1), Color(0xFF00695C))
    Location.CAT_SPACE -> LevelTheme(loc,
        Color(0xFF6E7BD4), Color(0xFF4C57A6), Color(0xFFE7DCFF),
        Color(0x330A0F3C), Color(0x66D5CBFF), Color(0xFFB388FF), Color(0xFF4527A0))
}

/** Five levels per location, so the scenery changes ten times across the campaign. */
fun locationFor(levelNumber: Int): Location =
    Location.entries[((levelNumber.coerceIn(1, 50) - 1) / 5).coerceIn(0, Location.entries.lastIndex)]

fun levelTheme(levelNumber: Int): LevelTheme = themeOf(locationFor(levelNumber))

// ═════════════════════════════════════════════════════════════════════════════
//  SCENE
// ═════════════════════════════════════════════════════════════════════════════

@Composable
fun LevelBackground(theme: LevelTheme, modifier: Modifier = Modifier) =
    SceneBackground(theme.location, modifier)

/**
 * Draws a location. Static geometry is generated once from a per-location seed and
 * remembered, so only the drift value changes between frames.
 */
@Composable
fun SceneBackground(location: Location, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "scene")
    val drift by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(30_000, easing = LinearEasing)),
        label = "drift",
    )
    val spec = remember(location) { SceneSpec.of(location) }

    Canvas(modifier = modifier) {
        drawRect(Brush.verticalGradient(spec.sky))
        spec.draw(this, drift)
    }
}

// ── scene description ────────────────────────────────────────────────────────

private class Blob(val x: Float, val y: Float, val s: Float, val k: Int, val speed: Float)

private class SceneSpec(
    val sky: List<Color>,
    val hills: List<Triple<Float, Color, Float>>,   // baselineY, colour, bumpiness
    val blobs: List<Blob>,
    val extras: DrawScope.(Float) -> Unit,
) {
    fun draw(scope: DrawScope, t: Float) = with(scope) {
        hills.forEach { (baseline, colour, bump) -> drawHill(baseline, colour, bump) }
        extras(t)
        blobs.forEach { b -> drawBlob(b, t) }
    }

    companion object {
        fun of(loc: Location): SceneSpec {
            val rng = Random(loc.ordinal * 8191 + 17)
            fun blobs(n: Int, kinds: IntRange, yTop: Float, yBottom: Float, sMin: Float, sMax: Float) =
                List(n) {
                    Blob(
                        x = rng.nextFloat(),
                        y = yTop + rng.nextFloat() * (yBottom - yTop),
                        s = sMin + rng.nextFloat() * (sMax - sMin),
                        k = kinds.random(rng),
                        speed = 0.3f + rng.nextFloat() * 0.9f,
                    )
                }

            return when (loc) {
                Location.COSY_HOME -> SceneSpec(
                    sky = listOf(Color(0xFFBFE4FA), Color(0xFFE8F5FF), Color(0xFFFFF3D9)),
                    hills = listOf(
                        Triple(0.70f, Color(0xFFB7E0A8), 0.045f),
                        Triple(0.80f, Color(0xFF9AD08C), 0.03f),
                    ),
                    blobs = blobs(7, 0..0, 0.06f, 0.34f, 0.07f, 0.14f),
                    extras = { drawCottages(0.70f) },
                )
                Location.FLOWER_MEADOW -> SceneSpec(
                    sky = listOf(Color(0xFFE7C7F5), Color(0xFFFBDCEC), Color(0xFFFFF0DC)),
                    hills = listOf(
                        Triple(0.72f, Color(0xFFC7A3E0), 0.05f),
                        Triple(0.82f, Color(0xFFA8CE8E), 0.025f),
                    ),
                    blobs = blobs(6, 0..0, 0.05f, 0.30f, 0.08f, 0.15f),
                    extras = { drawFlowerField(0.80f) },
                )
                Location.CAT_GARDEN -> SceneSpec(
                    sky = listOf(Color(0xFFCDEFDC), Color(0xFFEFFBE9), Color(0xFFFFF6E0)),
                    hills = listOf(
                        Triple(0.66f, Color(0xFF8FCFA8), 0.035f),
                        Triple(0.78f, Color(0xFF6FB88C), 0.02f),
                    ),
                    blobs = blobs(5, 0..0, 0.05f, 0.28f, 0.07f, 0.13f),
                    extras = { drawHedges(0.66f); drawFlowerField(0.86f) },
                )
                Location.SUNNY_BEACH -> SceneSpec(
                    sky = listOf(Color(0xFF9BDCF0), Color(0xFFD9F3FA), Color(0xFFFFF0C9)),
                    hills = emptyList(),
                    blobs = blobs(5, 0..0, 0.04f, 0.24f, 0.07f, 0.13f),
                    extras = { t -> drawSun(0.80f, 0.16f); drawSea(0.58f, t); drawSand(0.78f) },
                )
                Location.RAINY_WINDOW -> SceneSpec(
                    sky = listOf(Color(0xFF9FB3CC), Color(0xFFC3D3E4), Color(0xFFE3ECF6)),
                    hills = listOf(
                        Triple(0.74f, Color(0xFF8FA6BF), 0.04f),
                        Triple(0.84f, Color(0xFF7C93AD), 0.02f),
                    ),
                    blobs = blobs(8, 0..0, 0.03f, 0.30f, 0.09f, 0.17f),
                    extras = { t -> drawRain(t) },
                )
                Location.AUTUMN_PARK -> SceneSpec(
                    sky = listOf(Color(0xFFF7D9A8), Color(0xFFFBE8C6), Color(0xFFFFF3DD)),
                    hills = listOf(
                        Triple(0.72f, Color(0xFFD9A06B), 0.04f),
                        Triple(0.83f, Color(0xFFBE854F), 0.02f),
                    ),
                    blobs = blobs(4, 0..0, 0.04f, 0.22f, 0.07f, 0.12f),
                    extras = { t -> drawTrees(0.72f, Color(0xFFE07A3C), Color(0xFF8D5524)); drawLeaves(t) },
                )
                Location.WINTER_NIGHT -> SceneSpec(
                    sky = listOf(Color(0xFF2E4372), Color(0xFF4C6699), Color(0xFF8FA9CE)),
                    hills = listOf(
                        Triple(0.74f, Color(0xFFCFE0F5), 0.05f),
                        Triple(0.85f, Color(0xFFEAF2FF), 0.025f),
                    ),
                    blobs = emptyList(),
                    extras = { t -> drawStars(60, 0.55f); drawMoon(0.24f, 0.18f, 0.11f); drawSnow(t) },
                )
                Location.PUMPKIN_EVE -> SceneSpec(
                    sky = listOf(Color(0xFF3B2159), Color(0xFF6B3A7A), Color(0xFFE08A46)),
                    hills = listOf(
                        Triple(0.76f, Color(0xFF3A2352), 0.05f),
                        Triple(0.86f, Color(0xFF271539), 0.02f),
                    ),
                    blobs = emptyList(),
                    extras = { t -> drawMoon(0.74f, 0.17f, 0.12f); drawBats(t); drawPumpkins(0.86f) },
                )
                Location.AURORA_PEAKS -> SceneSpec(
                    sky = listOf(Color(0xFF17324A), Color(0xFF2A5A72), Color(0xFF6FA8B8)),
                    hills = listOf(
                        Triple(0.72f, Color(0xFF20455E), 0.12f),
                        Triple(0.84f, Color(0xFF163449), 0.06f),
                    ),
                    blobs = emptyList(),
                    extras = { t -> drawStars(45, 0.45f); drawAurora(t) },
                )
                Location.CAT_SPACE -> SceneSpec(
                    sky = listOf(Color(0xFF130E33), Color(0xFF2A1C5E), Color(0xFF4A2A75)),
                    hills = emptyList(),
                    blobs = emptyList(),
                    extras = { t -> drawNebula(); drawStars(90, 0.95f); drawPlanet(0.76f, 0.22f, 0.10f); drawPlanet(0.20f, 0.78f, 0.06f) },
                )
            }
        }
    }
}

// ── drawing vocabulary ───────────────────────────────────────────────────────

private fun DrawScope.drawHill(baselineY: Float, colour: Color, bump: Float) {
    val w = size.width
    val h = size.height
    val p = Path()
    p.moveTo(0f, h)
    p.lineTo(0f, h * baselineY)
    var x = 0f
    var i = 0
    while (x < w) {
        val next = x + w * 0.26f
        val peak = h * (baselineY - bump * (if (i % 2 == 0) 1f else 0.55f))
        p.quadraticTo((x + next) / 2f, peak, next, h * baselineY)
        x = next
        i++
    }
    p.lineTo(w, h)
    p.close()
    drawPath(p, colour)
    drawPath(p, Color.White.copy(alpha = 0.10f), style = Stroke(width = h * 0.004f))
}

private fun DrawScope.drawBlob(b: Blob, t: Float) {
    // soft cloud: three overlapping lobes
    val w = size.width
    val h = size.height
    val x = ((b.x + t * b.speed * 0.25f) % 1.25f - 0.12f) * w
    val y = b.y * h
    val s = b.s * w
    val col = Color.White.copy(alpha = 0.62f)
    drawOval(col, Offset(x - s * 0.9f, y - s * 0.30f), Size(s * 1.8f, s * 0.62f))
    drawCircle(col, s * 0.42f, Offset(x - s * 0.34f, y - s * 0.14f))
    drawCircle(col, s * 0.52f, Offset(x + s * 0.10f, y - s * 0.22f))
    drawCircle(col, s * 0.34f, Offset(x + s * 0.56f, y - s * 0.08f))
}

private fun DrawScope.drawCottages(baselineY: Float) {
    val w = size.width
    val h = size.height
    val y = h * baselineY
    listOf(0.13f to 0.075f, 0.34f to 0.055f, 0.62f to 0.085f, 0.86f to 0.06f).forEach { (cx, sc) ->
        val s = w * sc
        val x = w * cx
        drawRect(Color(0xFFFFF0DA), Offset(x - s * 0.5f, y - s * 0.9f), Size(s, s * 0.9f))
        val roof = Path().apply {
            moveTo(x - s * 0.66f, y - s * 0.88f)
            lineTo(x, y - s * 1.45f)
            lineTo(x + s * 0.66f, y - s * 0.88f)
            close()
        }
        drawPath(roof, Color(0xFFE38A6E))
        drawRect(Color(0xFF9AD3F0), Offset(x - s * 0.18f, y - s * 0.62f), Size(s * 0.36f, s * 0.32f))
    }
}

private fun DrawScope.drawHedges(baselineY: Float) {
    val w = size.width
    val h = size.height
    val y = h * baselineY
    for (i in 0..7) {
        val x = w * (0.06f + i * 0.126f)
        val s = w * (0.055f + (i % 3) * 0.012f)
        drawCircle(Color(0xFF5FA57C), s, Offset(x, y - s * 0.35f))
        drawCircle(Color(0xFF74BC90), s * 0.72f, Offset(x - s * 0.22f, y - s * 0.55f))
    }
}

private fun DrawScope.drawFlowerField(baselineY: Float) {
    val w = size.width
    val h = size.height
    val rng = Random(4242)
    val colours = listOf(Color(0xFFFF8FB1), Color(0xFFFFD166), Color(0xFFB388FF), Color(0xFFFFFFFF))
    repeat(46) {
        val x = rng.nextFloat() * w
        val y = h * (baselineY + rng.nextFloat() * (1f - baselineY) * 0.95f)
        val s = w * (0.008f + rng.nextFloat() * 0.010f)
        val c = colours[rng.nextInt(colours.size)].copy(alpha = 0.9f)
        drawLine(Color(0xFF6FA86A), Offset(x, y), Offset(x, y + s * 2.6f), strokeWidth = s * 0.34f)
        repeat(5) { k ->
            val a = k * 72f * (PI.toFloat() / 180f)
            drawCircle(c, s * 0.52f, Offset(x + cos(a) * s * 0.62f, y + sin(a) * s * 0.62f))
        }
        drawCircle(Color(0xFFFFF3B0), s * 0.42f, Offset(x, y))
    }
}

private fun DrawScope.drawSun(cx: Float, r: Float) {
    val w = size.width
    val c = Offset(w * cx, size.height * 0.16f)
    drawCircle(
        Brush.radialGradient(
            listOf(Color(0xFFFFF3B0).copy(alpha = 0.85f), Color.Transparent),
            center = c, radius = w * r * 2.1f,
        ),
        radius = w * r * 2.1f, center = c,
    )
    drawCircle(Color(0xFFFFE082), w * r * 0.55f, c)
}

private fun DrawScope.drawSea(topY: Float, t: Float) {
    val w = size.width
    val h = size.height
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF4FC3E0), Color(0xFF2E9BC4)),
            startY = h * topY, endY = h * 0.80f,
        ),
        topLeft = Offset(0f, h * topY), size = Size(w, h * (0.80f - topY)),
    )
    for (i in 0..5) {
        val y = h * (topY + 0.03f + i * 0.035f)
        val off = ((t * (0.4f + i * 0.1f)) % 1f) * w * 0.2f
        val p = Path().apply {
            moveTo(-w * 0.2f + off, y)
            var x = -w * 0.2f + off
            while (x < w * 1.2f) {
                quadraticTo(x + w * 0.05f, y - h * 0.012f, x + w * 0.1f, y)
                x += w * 0.1f
            }
        }
        drawPath(p, Color.White.copy(alpha = 0.28f), style = Stroke(width = h * 0.004f))
    }
}

private fun DrawScope.drawSand(topY: Float) {
    val w = size.width
    val h = size.height
    val p = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * topY)
        quadraticTo(w * 0.5f, h * (topY - 0.03f), w, h * topY)
        lineTo(w, h)
        close()
    }
    drawPath(p, Color(0xFFF7E0A8))
    drawPath(p, Color(0xFFEBCB84).copy(alpha = 0.6f), style = Stroke(width = h * 0.005f))
}

private fun DrawScope.drawRain(t: Float) {
    val w = size.width
    val h = size.height
    val rng = Random(31)
    repeat(70) {
        val x0 = rng.nextFloat()
        val speed = 1.4f + rng.nextFloat()
        val y = ((t * speed * 6f + rng.nextFloat()) % 1f) * 1.15f - 0.1f
        val len = h * (0.03f + rng.nextFloat() * 0.03f)
        val x = (x0 + y * 0.05f) * w
        drawLine(
            Color(0xFFDCEBFB).copy(alpha = 0.55f),
            Offset(x, y * h), Offset(x - w * 0.012f, y * h + len),
            strokeWidth = w * 0.0035f,
        )
    }
}

private fun DrawScope.drawTrees(baselineY: Float, crown: Color, trunk: Color) {
    val w = size.width
    val h = size.height
    val y = h * baselineY
    listOf(0.10f to 0.10f, 0.30f to 0.075f, 0.68f to 0.11f, 0.90f to 0.08f).forEach { (cx, sc) ->
        val s = w * sc
        val x = w * cx
        drawRect(trunk, Offset(x - s * 0.09f, y - s * 0.9f), Size(s * 0.18f, s * 0.9f))
        drawCircle(crown, s * 0.52f, Offset(x, y - s * 1.05f))
        drawCircle(crown.copy(alpha = 0.85f), s * 0.38f, Offset(x - s * 0.36f, y - s * 0.86f))
        drawCircle(crown.copy(alpha = 0.85f), s * 0.34f, Offset(x + s * 0.38f, y - s * 0.9f))
    }
}

private fun DrawScope.drawLeaves(t: Float) {
    val w = size.width
    val h = size.height
    val rng = Random(77)
    val colours = listOf(Color(0xFFE07A3C), Color(0xFFD94F2B), Color(0xFFF2B134))
    repeat(22) {
        val x0 = rng.nextFloat()
        val sp = 0.4f + rng.nextFloat() * 0.7f
        val p = (t * sp + rng.nextFloat()) % 1f
        val x = (x0 + sin(p * 6.28f + x0 * 9f) * 0.06f) * w
        val y = p * h * 1.1f - h * 0.05f
        val s = w * (0.010f + rng.nextFloat() * 0.008f)
        withTransform({ rotate(degrees = p * 540f, pivot = Offset(x, y)) }) {
            val leaf = Path().apply {
                moveTo(x, y - s)
                quadraticTo(x + s, y, x, y + s)
                quadraticTo(x - s, y, x, y - s)
                close()
            }
            drawPath(leaf, colours[rng.nextInt(colours.size)].copy(alpha = 0.85f))
        }
    }
}

private fun DrawScope.drawStars(count: Int, alpha: Float) {
    val rng = Random(count * 13)
    repeat(count) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height * 0.72f
        val s = size.width * (0.0015f + rng.nextFloat() * 0.0035f)
        drawCircle(Color.White.copy(alpha = alpha * (0.4f + rng.nextFloat() * 0.6f)), s, Offset(x, y))
    }
}

private fun DrawScope.drawMoon(cx: Float, cy: Float, r: Float) {
    val c = Offset(size.width * cx, size.height * cy)
    val rr = size.width * r
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFFF6D0).copy(alpha = 0.45f), Color.Transparent), center = c, radius = rr * 2.4f),
        radius = rr * 2.4f, center = c,
    )
    drawCircle(Color(0xFFFFF6D0), rr, c)
    drawCircle(Color(0xFFEFE3B8).copy(alpha = 0.55f), rr * 0.20f, Offset(c.x - rr * 0.30f, c.y - rr * 0.18f))
    drawCircle(Color(0xFFEFE3B8).copy(alpha = 0.45f), rr * 0.13f, Offset(c.x + rr * 0.26f, c.y + rr * 0.22f))
}

private fun DrawScope.drawSnow(t: Float) {
    val w = size.width
    val h = size.height
    val rng = Random(1234)
    repeat(55) {
        val x0 = rng.nextFloat()
        val sp = 0.25f + rng.nextFloat() * 0.5f
        val p = (t * sp + rng.nextFloat()) % 1f
        val x = (x0 + sin(p * 6.28f + x0 * 12f) * 0.03f) * w
        val y = p * h * 1.1f - h * 0.05f
        drawCircle(Color.White.copy(alpha = 0.75f), w * (0.002f + rng.nextFloat() * 0.004f), Offset(x, y))
    }
}

private fun DrawScope.drawBats(t: Float) {
    val w = size.width
    val h = size.height
    listOf(0.18f to 0.22f, 0.36f to 0.13f, 0.55f to 0.28f).forEachIndexed { i, (bx, by) ->
        val flap = sin((t * 8f + i) * 2f * PI.toFloat())
        val x = w * (bx + ((t * (0.12f + i * 0.04f)) % 1f) * 0.6f)
        val y = h * by + sin(t * 6.28f + i) * h * 0.02f
        val s = w * 0.026f
        val p = Path().apply {
            moveTo(x, y)
            quadraticTo(x - s, y - s * (0.9f + flap * 0.5f), x - s * 2f, y + s * 0.15f)
            quadraticTo(x - s, y + s * 0.35f, x, y + s * 0.1f)
            quadraticTo(x + s, y + s * 0.35f, x + s * 2f, y + s * 0.15f)
            quadraticTo(x + s, y - s * (0.9f + flap * 0.5f), x, y)
            close()
        }
        drawPath(p, Color(0xFF1C1030).copy(alpha = 0.85f))
    }
}

private fun DrawScope.drawPumpkins(baselineY: Float) {
    val w = size.width
    val h = size.height
    val y = h * baselineY
    listOf(0.12f to 0.055f, 0.30f to 0.04f, 0.74f to 0.05f, 0.90f to 0.035f).forEach { (cx, sc) ->
        val s = w * sc
        val x = w * cx
        drawOval(Color(0xFFE87A1E), Offset(x - s, y - s * 0.9f), Size(s * 2f, s * 1.5f))
        drawOval(Color(0xFFD4650F).copy(alpha = 0.5f), Offset(x - s * 0.42f, y - s * 0.9f), Size(s * 0.84f, s * 1.5f))
        drawRect(Color(0xFF4E7A32), Offset(x - s * 0.08f, y - s * 1.16f), Size(s * 0.16f, s * 0.3f))
        // glowing eyes
        listOf(-1f, 1f).forEach { d ->
            val e = Path().apply {
                moveTo(x + d * s * 0.42f, y - s * 0.42f)
                lineTo(x + d * s * 0.14f, y - s * 0.10f)
                lineTo(x + d * s * 0.62f, y - s * 0.10f)
                close()
            }
            drawPath(e, Color(0xFFFFE082))
        }
    }
}

private fun DrawScope.drawAurora(t: Float) {
    val w = size.width
    val h = size.height
    val bands = listOf(
        Color(0xFF6BE8B8) to 0.16f,
        Color(0xFF7FC9F0) to 0.24f,
        Color(0xFFB894F0) to 0.32f,
    )
    bands.forEachIndexed { i, (c, baseY) ->
        val p = Path()
        val amp = h * (0.05f + i * 0.012f)
        val phase = t * 6.28f * (0.4f + i * 0.15f)
        p.moveTo(0f, h * baseY)
        var x = 0f
        while (x <= w) {
            p.lineTo(x, h * baseY + sin(x / w * 6.28f * 1.4f + phase) * amp)
            x += w / 40f
        }
        p.lineTo(w, 0f)
        p.lineTo(0f, 0f)
        p.close()
        drawPath(
            p,
            Brush.verticalGradient(
                listOf(Color.Transparent, c.copy(alpha = 0.30f), Color.Transparent),
                startY = 0f, endY = h * (baseY + 0.18f),
            ),
        )
    }
}

private fun DrawScope.drawNebula() {
    val w = size.width
    val h = size.height
    listOf(
        Triple(0.24f, 0.28f, Color(0xFF7B4BC9)),
        Triple(0.72f, 0.46f, Color(0xFF3E6BD1)),
        Triple(0.48f, 0.14f, Color(0xFFC05BB0)),
    ).forEach { (cx, cy, c) ->
        val centre = Offset(w * cx, h * cy)
        val r = w * 0.55f
        drawCircle(
            Brush.radialGradient(listOf(c.copy(alpha = 0.38f), Color.Transparent), center = centre, radius = r),
            radius = r, center = centre,
        )
    }
}

private fun DrawScope.drawPlanet(cx: Float, cy: Float, r: Float) {
    val c = Offset(size.width * cx, size.height * cy)
    val rr = size.width * r
    drawCircle(
        Brush.radialGradient(
            listOf(Color(0xFFFFD79A), Color(0xFFE08A5B)),
            center = Offset(c.x - rr * 0.3f, c.y - rr * 0.3f), radius = rr * 1.6f,
        ),
        radius = rr, center = c,
    )
    drawCircle(Color(0xFFB86A45).copy(alpha = 0.35f), rr * 0.32f, Offset(c.x + rr * 0.28f, c.y + rr * 0.22f))
    withTransform({ rotate(degrees = -18f, pivot = c) }) {
        drawOval(
            Color(0xFFFFE9C4).copy(alpha = 0.55f),
            Offset(c.x - rr * 1.75f, c.y - rr * 0.28f),
            Size(rr * 3.5f, rr * 0.56f),
            style = Stroke(width = rr * 0.14f),
        )
    }
}

/** Tiny helper kept for callers that want a paw silhouette on top of a scene. */
fun DrawScope.drawScenePaw(cx: Float, cy: Float, s: Float, color: Color) {
    drawOval(color, Offset(cx - s * 0.55f, cy - s * 0.18f), Size(s * 1.1f, s * 0.9f))
    for (k in -1..1) {
        drawCircle(color, s * 0.24f, Offset(cx + k * s * 0.40f, cy - s * 0.52f + abs(k) * s * 0.12f))
    }
}
