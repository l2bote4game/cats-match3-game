package com.example.catsmatch_3meowquest.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val RAINBOW_COLORS = listOf(
    Color(0xFFFF5F6D), Color(0xFFFF9A44), Color(0xFFFFE066),
    Color(0xFF7BE495), Color(0xFF4FC3F7), Color(0xFFB388FF),
)

private val ELECTRO_COLORS = listOf(
    Color(0xFF00E5FF), Color(0xFF18FFFF), Color(0xFF80D8FF), Color(0xFFFFFFFF)
)

/** Extra scale the sprite should get this frame, so the tile itself feels alive. */
fun specialBreath(effect: SpecialEffect, phase: Float, seed: Int): Float = when (effect) {
    SpecialEffect.NONE -> 1f
    SpecialEffect.ELECTRO -> 1f + 0.07f * sin((phase * 4f + seed * 0.2f) * PI.toFloat())
    SpecialEffect.HUNTER -> 1f + 0.08f * sin((phase * 3f + seed * 0.15f) * PI.toFloat())
    SpecialEffect.BOMB -> {
        val t = (phase * 2f) % 1f
        1f + 0.10f * (kotlin.math.max(0f, sin(t * PI.toFloat() * 2f)) +
            0.5f * kotlin.math.max(0f, sin((t - 0.18f) * PI.toFloat() * 2f)))
    }
    SpecialEffect.LINE_H -> 1f + 0.05f * sin(phase * 2f * PI.toFloat())
    SpecialEffect.LINE_V -> 1f + 0.05f * cos(phase * 2f * PI.toFloat())
}

/** Aura painted UNDER the cat sprite. */
fun DrawScope.drawSpecialAura(
    effect: SpecialEffect,
    cx: Float,
    cy: Float,
    cell: Float,
    phase: Float,
    seed: Int,
) {
    when (effect) {
        SpecialEffect.NONE -> Unit

        SpecialEffect.ELECTRO -> {
            val spin = phase * 720f + seed * 30f
            val r = cell * 0.52f
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF00E5FF).copy(alpha = 0.6f), Color.Transparent),
                    center = Offset(cx, cy), radius = cell * 0.65f,
                ),
                radius = cell * 0.65f, center = Offset(cx, cy),
            )
            withTransform({ rotate(degrees = spin, pivot = Offset(cx, cy)) }) {
                ELECTRO_COLORS.forEachIndexed { i, col ->
                    drawArc(
                        color = col.copy(alpha = 0.9f),
                        startAngle = i * 90f,
                        sweepAngle = 45f,
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = cell * 0.09f),
                    )
                }
            }
        }

        SpecialEffect.HUNTER -> {
            val glow = 0.4f + 0.2f * sin(phase * 3f * PI.toFloat())
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFFFFD54F).copy(alpha = glow), Color.Transparent),
                    center = Offset(cx, cy), radius = cell * 0.6f,
                ),
                radius = cell * 0.6f, center = Offset(cx, cy),
            )
            drawCircle(
                color = Color(0xFFFF9800).copy(alpha = 0.8f),
                radius = cell * 0.48f, center = Offset(cx, cy),
                style = Stroke(width = cell * 0.06f),
            )
        }

        SpecialEffect.BOMB -> {
            val t = (phase * 2f) % 1f
            val ring = cell * (0.34f + 0.16f * t)
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFFFFC46B).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx, cy), radius = cell * 0.62f,
                ),
                radius = cell * 0.62f, center = Offset(cx, cy),
            )
            drawCircle(
                color = Color(0xFFFF7043).copy(alpha = (1f - t) * 0.9f),
                radius = ring, center = Offset(cx, cy),
                style = Stroke(width = cell * 0.075f * (1f - t * 0.6f)),
            )
        }

        SpecialEffect.LINE_H, SpecialEffect.LINE_V -> {
            val spin = phase * 360f + seed * 45f
            val r = cell * 0.46f
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF00E5FF).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx, cy), radius = r,
                ),
                radius = r, center = Offset(cx, cy),
            )
            withTransform({ rotate(degrees = spin, pivot = Offset(cx, cy)) }) {
                drawCircle(
                    color = Color(0xFF8CE1FF).copy(alpha = 0.8f),
                    radius = r * 0.8f, center = Offset(cx, cy),
                    style = Stroke(width = cell * 0.08f),
                )
            }
        }
    }
}

/** Marks painted OVER the cat sprite. */
fun DrawScope.drawSpecialBadge(
    effect: SpecialEffect,
    cx: Float,
    cy: Float,
    cell: Float,
    phase: Float,
    seed: Int,
) {
    when (effect) {
        SpecialEffect.NONE -> Unit

        SpecialEffect.ELECTRO -> {
            // Lightning bolt badge ⚡️
            val p = Path().apply {
                moveTo(cx + cell * 0.05f, cy - cell * 0.35f)
                lineTo(cx - cell * 0.20f, cy + cell * 0.05f)
                lineTo(cx, cy + cell * 0.05f)
                lineTo(cx - cell * 0.05f, cy + cell * 0.35f)
                lineTo(cx + cell * 0.20f, cy - cell * 0.05f)
                lineTo(cx, cy - cell * 0.05f)
                close()
            }
            drawPath(p, Color(0xFF00E5FF))
            drawPath(p, Color.White, style = Stroke(width = cell * 0.03f))
        }

        SpecialEffect.HUNTER -> {
            // Target reticle badge 🎯
            drawCircle(Color(0xFFFF3D00), cell * 0.22f, Offset(cx, cy), style = Stroke(width = cell * 0.05f))
            drawCircle(Color(0xFFFF3D00), cell * 0.08f, Offset(cx, cy))
            drawLine(Color(0xFFFF3D00), Offset(cx - cell * 0.28f, cy), Offset(cx + cell * 0.28f, cy), strokeWidth = cell * 0.04f)
            drawLine(Color(0xFFFF3D00), Offset(cx, cy - cell * 0.28f), Offset(cx, cy + cell * 0.28f), strokeWidth = cell * 0.04f)
        }

        SpecialEffect.BOMB -> {
            val a = (phase * 2f * PI.toFloat()) + seed
            val r = cell * 0.36f
            val sx = cx + cos(a) * r
            val sy = cy - r * 0.72f + sin(a * 2f) * cell * 0.05f
            drawCircle(Color(0xFFFFF3B0), cell * 0.07f, Offset(sx, sy))
            drawCircle(Color(0xFFFF7043).copy(alpha = 0.7f), cell * 0.12f, Offset(sx, sy))
        }

        SpecialEffect.LINE_H, SpecialEffect.LINE_V -> {
            val horizontal = effect == SpecialEffect.LINE_H
            val travel = ((phase * 2f) % 1f)
            val d = (travel - 0.5f) * cell * 0.9f
            val s = cell * 0.17f
            val col = Color.White.copy(alpha = 0.55f + 0.45f * sin(travel * PI.toFloat()))
            listOf(1f, -1f).forEach { dir ->
                val px = if (horizontal) cx + d * dir else cx
                val py = if (horizontal) cy else cy + d * dir
                val rot = if (horizontal) (if (dir > 0) 0f else 180f) else (if (dir > 0) 90f else 270f)
                withTransform({ rotate(degrees = rot, pivot = Offset(px, py)) }) {
                    val p = Path().apply {
                        moveTo(px - s * 0.5f, py - s)
                        lineTo(px + s * 0.6f, py)
                        lineTo(px - s * 0.5f, py + s)
                    }
                    drawPath(p, col, style = Stroke(width = cell * 0.075f))
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
//  ACTIVATION BLASTS
// ═════════════════════════════════════════════════════════════════════════════

data class SpecialBlast(
    val id: Long,
    val effect: SpecialEffect,
    val row: Int,
    val col: Int,
    val startTime: Long = System.currentTimeMillis(),
)

const val BLAST_MS = 620

internal fun DrawScope.drawSpecialBlast(
    effect: SpecialEffect,
    m: BoardMetrics,
    rows: Int,
    cols: Int,
    row: Int,
    col: Int,
    t: Float,
) {
    val cx = m.centerX(col)
    val cy = m.centerY(row)
    val cell = m.cell
    val fade = (1f - t).coerceIn(0f, 1f)

    when (effect) {
        SpecialEffect.NONE -> Unit

        SpecialEffect.ELECTRO -> {
            // Electric bolts fanning out to targets
            for (i in 0 until 9) {
                val a = i * 40f * (PI.toFloat() / 180f)
                val dist = cell * (0.8f + t * 4f)
                val px = cx + cos(a) * dist
                val py = cy + sin(a) * dist
                drawLine(
                    Color(0xFF00E5FF).copy(alpha = fade),
                    Offset(cx, cy), Offset(px, py),
                    strokeWidth = cell * 0.12f * fade
                )
                drawCircle(Color.White.copy(alpha = fade), cell * 0.15f * fade, Offset(px, py))
            }
            drawCircle(Color(0xFF18FFFF).copy(alpha = fade * 0.9f), cell * (0.5f + t * 1.5f), Offset(cx, cy))
        }

        SpecialEffect.HUNTER -> {
            // Hunter parabolic jump arc
            val jumpT = (t * 2f).coerceIn(0f, 1f)
            val arcY = cy - cell * 2.5f * sin(jumpT * PI.toFloat())
            drawCircle(Color(0xFFFF3D00).copy(alpha = fade), cell * 0.4f * (1f - jumpT * 0.5f), Offset(cx, arcY))
            drawCircle(Color(0xFFFFD54F).copy(alpha = fade * 0.8f), cell * 0.6f * fade, Offset(cx, cy))
        }

        SpecialEffect.BOMB -> {
            val r = cell * (0.5f + t * 2.6f)
            drawCircle(
                Brush.radialGradient(
                    listOf(
                        Color(0xFFFFF3B0).copy(alpha = fade * 0.95f),
                        Color(0xFFFF7043).copy(alpha = fade * 0.55f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy), radius = r,
                ),
                radius = r, center = Offset(cx, cy),
            )
            drawCircle(
                Color(0xFFFFD54F).copy(alpha = fade * 0.9f),
                radius = r * 0.82f, center = Offset(cx, cy),
                style = Stroke(width = cell * 0.16f * fade),
            )
        }

        SpecialEffect.LINE_H, SpecialEffect.LINE_V -> {
            val horizontal = effect == SpecialEffect.LINE_H
            val head = t * 1.25f
            val thick = cell * (0.86f - 0.3f * t)
            if (horizontal) {
                val halfW = (m.left(cols - 1) + m.cell - m.left(0)) * 0.5f * head.coerceAtMost(1f)
                val l = cx - halfW
                val r = cx + halfW
                drawRect(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0xFF9BE7FF).copy(alpha = fade), Color.White.copy(alpha = fade), Color(0xFF9BE7FF).copy(alpha = fade), Color.Transparent),
                        startX = l, endX = r,
                    ),
                    topLeft = Offset(l, cy - thick / 2f), size = Size(r - l, thick),
                )
            } else {
                val halfH = (m.top(rows - 1) + m.cell - m.top(0)) * 0.5f * head.coerceAtMost(1f)
                val tp = cy - halfH
                val bt = cy + halfH
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xFF9BE7FF).copy(alpha = fade), Color.White.copy(alpha = fade), Color(0xFF9BE7FF).copy(alpha = fade), Color.Transparent),
                        startY = tp, endY = bt,
                    ),
                    topLeft = Offset(cx - thick / 2f, tp), size = Size(thick, bt - tp),
                )
            }
            drawCircle(Color.White.copy(alpha = fade * 0.9f), cell * 0.5f * fade, Offset(cx, cy))
        }
    }
}
