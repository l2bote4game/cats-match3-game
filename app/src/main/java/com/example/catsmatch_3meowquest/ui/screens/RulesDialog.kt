package com.example.catsmatch_3meowquest.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.engine.model.Obstacle
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import com.example.catsmatch_3meowquest.theme.BackgroundSurface
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonPink
import com.example.catsmatch_3meowquest.theme.TextPrimary
import com.example.catsmatch_3meowquest.ui.components.GlowButton

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(24.dp))
                .background(BackgroundSurface)
                .border(2.5.dp, Brush.verticalGradient(listOf(NeonGold, NeonPink)), RoundedCornerShape(24.dp)),
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = LanguageManager.get("rules_title"),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = NeonGold,
            )

            // ── how to play ──────────────────────────────────────────────────
            RuleSectionTitle(LanguageManager.get("rules_how_to_play_title"))
            RuleBody(LanguageManager.get("rules_how_to_play_body"))

            // ── the five breeds ──────────────────────────────────────────────
            RuleSectionTitle(LanguageManager.get("rules_cats_title"))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                CatRuleItem(R.drawable.cat_ginger, LanguageManager.get("cat_ginger_name"))
                CatRuleItem(R.drawable.cat_white,  LanguageManager.get("cat_white_name"))
                CatRuleItem(R.drawable.cat_black,  LanguageManager.get("cat_black_name"))
                CatRuleItem(R.drawable.cat_gray,   LanguageManager.get("cat_gray_name"))
                CatRuleItem(R.drawable.cat_tabby,  LanguageManager.get("cat_tabby_name"))
            }

            // ── super cats ───────────────────────────────────────────────────
            RuleSectionTitle(LanguageManager.get("rules.super_title", "✨ СУПЕР-КОТИКИ"))
            SuperRow(SpecialEffect.LINE_H, "rules.super_line", "rules.super_line_d")
            SuperRow(SpecialEffect.BOMB, "rules.super_bomb", "rules.super_bomb_d")
            SuperRow(SpecialEffect.ELECTRO, "rules.super_electro", "rules.super_electro_d")
            SuperRow(SpecialEffect.HUNTER, "rules.super_hunter", "rules.super_hunter_d")
            RuleBody(LanguageManager.get("rules.super_hint", ""))

            // ── two-super-cat combos ─────────────────────────────────────────
            RuleSectionTitle(LanguageManager.get("rules.combo_title", "💥 КОМБО"))
            RuleBody(LanguageManager.get("rules.combo_body", ""))

            // ── barriers ─────────────────────────────────────────────────────
            RuleSectionTitle(LanguageManager.get("rules_obstacles_title"))
            BarrierRow(Obstacle.CARDBOARD_BOX, "rules.barrier_box", "rules.barrier_box_d")
            BarrierRow(Obstacle.ICE, "rules.barrier_ice", "rules.barrier_ice_d")
            BarrierRow(Obstacle.SCARY_CUCUMBER, "rules.barrier_cucumber", "rules.barrier_cucumber_d")
            BarrierRow(Obstacle.ROOMBA, "rules.barrier_roomba", "rules.barrier_roomba_d")
            BarrierRow(Obstacle.CHATTY_PARROT, "rules.barrier_parrot", "rules.barrier_parrot_d")
            BarrierRow(Obstacle.DOG, "rules.barrier_dog", "rules.barrier_dog_d")
            RuleBody(LanguageManager.get("rules.barrier_hint", ""))

            // ── goals ────────────────────────────────────────────────────────
            RuleSectionTitle(LanguageManager.get("rules.goals_title", "🎯 ЦЕЛИ УРОВНЯ"))
            RuleBody(LanguageManager.get("rules.goals_body", ""))

            // ── boosters ─────────────────────────────────────────────────────
            RuleSectionTitle(LanguageManager.get("rules_boosters_title"))
            RuleBody(LanguageManager.get("rules_boosters_body"))

            Spacer(modifier = Modifier.height(6.dp))

            GlowButton(
                label = LanguageManager.get("common.ok", "ОК"),
                color = NeonGold,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                onClick = onDismiss,
            )
        }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(NeonPink, Color(0xFF9C1458))))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Text("✕", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun RuleSectionTitle(title: String) {
    Text(
        text = title,
        color = NeonPink,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun RuleBody(text: String) {
    if (text.isBlank()) return
    Text(text = text, color = TextPrimary, fontSize = 12.5.sp, lineHeight = 17.sp)
}

@Composable
private fun SuperRow(effect: SpecialEffect, nameKey: String, descKey: String) {
    val sprite: ImageBitmap = when (effect) {
        SpecialEffect.ELECTRO -> ImageBitmap.imageResource(R.drawable.cat_electro)
        SpecialEffect.HUNTER  -> ImageBitmap.imageResource(R.drawable.cat_hunter)
        SpecialEffect.BOMB    -> ImageBitmap.imageResource(R.drawable.cat_bomb)
        else -> ImageBitmap.imageResource(R.drawable.cat_ginger)
    }
    val pulse = rememberInfiniteTransition(label = "rules_$effect")
    val phase by pulse.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "phase",
    )

    RuleRow(nameKey, descKey) {
        Canvas(modifier = Modifier.size(46.dp)) {
            val cell = size.minDimension
            val cx = size.width / 2f
            val cy = size.height / 2f
            drawSpecialAura(effect, cx, cy, cell, phase, 0)
            val side = cell * 0.72f * specialBreath(effect, phase, 0)
            drawImage(
                image = sprite,
                dstOffset = IntOffset((cx - side / 2f).toInt(), (cy - side / 2f).toInt()),
                dstSize = IntSize(side.toInt().coerceAtLeast(1), side.toInt().coerceAtLeast(1)),
            )
            drawSpecialBadge(effect, cx, cy, cell, phase, 0)
        }
    }
}

/**
 * One prop, drawn by the very same code the board uses and animating exactly as it
 * will in play. Showing a still picture here would be a second thing to keep in sync
 * with the art — and it would not show the dog's countdown, which is the whole point.
 */
@Composable
private fun BarrierRow(obstacle: Obstacle, nameKey: String, descKey: String) {
    val cache = rememberCatBitmapCache()
    val pulse = rememberInfiniteTransition(label = "rules_$obstacle")
    val phase by pulse.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "phase",
    )
    RuleRow(nameKey, descKey) {
        Canvas(modifier = Modifier.size(46.dp)) {
            val cell = size.minDimension
            drawBarrier(
                obstacle = obstacle,
                obstacleHp = if (obstacle == Obstacle.CARDBOARD_BOX) 3 else 2,
                turnTimer = 3,
                moveDir = 0,
                phase = phase,
                punch = 1f,
                seed = 0,
                bitmapCache = cache,
                left = 0f,
                top = 0f,
                cell = cell,
                corner = CornerRadius(cell * 0.2f, cell * 0.2f),
            )
        }
    }
}

@Composable
private fun RuleRow(nameKey: String, descKey: String, icon: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        icon()
        Column {
            Text(
                text = LanguageManager.get(nameKey, nameKey),
                color = NeonGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = LanguageManager.get(descKey, ""),
                color = TextPrimary,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
            )
        }
    }
}

@Composable
private fun CatRuleItem(iconRes: Int, name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = name,
            modifier = Modifier.size(36.dp),
        )
        Text(text = name, fontSize = 10.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
    }
}
