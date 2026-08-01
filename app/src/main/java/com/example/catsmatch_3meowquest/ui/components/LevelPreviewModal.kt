package com.example.catsmatch_3meowquest.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.data.LivesManager
import com.example.catsmatch_3meowquest.data.UserPreferences
import com.example.catsmatch_3meowquest.engine.model.LevelGoal
import com.example.catsmatch_3meowquest.engine.model.LevelRepository
import com.example.catsmatch_3meowquest.theme.BackgroundSurface
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldMain
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonGreen
import com.example.catsmatch_3meowquest.theme.NeonRed
import com.example.catsmatch_3meowquest.theme.TextPrimary
import com.example.catsmatch_3meowquest.theme.TextSecondary

@Composable
fun LevelPreviewModal(
    levelId: Int,
    onStartGame: () -> Unit,
    onDismiss: () -> Unit,
    onOpenShop: () -> Unit,
) {
    val levelConfig = LevelRepository.getLevel(levelId)
    val bestStars = UserPreferences.getStarsForLevel(levelId)
    val bestScore = UserPreferences.getScoreForLevel(levelId)
    val lives by LivesManager.lives.collectAsState()

    val goalDesc = when (val g = levelConfig.goal) {
        is LevelGoal.ReachScore -> "${LanguageManager.get("reach_score")}: ${g.targetScore} ${LanguageManager.get("pts")}"
        is LevelGoal.CollectTiles -> "${LanguageManager.get("cats_goal")}: ${g.count} 🐈"
        is LevelGoal.ClearObstacles -> "${LanguageManager.get("clear_boxes")}: ${g.count}"
    }

    val difficultyBadge = when {
        levelId % 10 == 0 -> LanguageManager.get("lvl.boss", "🔥 БОСС-УРОВЕНЬ")
        levelId > 30 -> LanguageManager.get("lvl.next", "⚡ СЛЕДУЮЩИЙ УРОВЕНЬ")
        levelId > 15 -> LanguageManager.get("lvl.medium", "🎯 СРЕДНИЙ")
        else -> LanguageManager.get("lvl.normal", "⭐ ОБЫЧНЫЙ")
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BackgroundSurface),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .border(
                    width = 3.dp,
                    brush = Brush.verticalGradient(
                        listOf(BoardFrameGoldMain, Color(0xFF6A1B9A))
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header Banner & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = difficultyBadge,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x40FFD54F))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✖", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Level Title
                Text(
                    text = "${LanguageManager.get("level")} $levelId",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Text(
                    text = levelConfig.worldName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stars & Best Score Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E1133))
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(LanguageManager.get("lvl.stars", "Звёзды"), fontSize = 12.sp, color = TextSecondary)
                        Row {
                            for (i in 1..3) {
                                Text(
                                    text = if (i <= bestStars) "★" else "☆",
                                    fontSize = 20.sp,
                                    color = if (i <= bestStars) NeonGold else Color.Gray
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(LanguageManager.get("lvl.best", "Лучший счёт"), fontSize = 12.sp, color = TextSecondary)
                        Text(
                            text = if (bestScore > 0) "$bestScore" else "—",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Goals & Move Limit Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x30FFFFFF))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = LanguageManager.get("lvl.goal", "🎯 ЦЕЛЬ УРОВНЯ"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = goalDesc,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(LanguageManager.get("lvl.moves", "⏳ Лимит ходов: "), fontSize = 13.sp, color = TextSecondary)
                            Text(
                                text = "${levelConfig.movesAllowed}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = NeonGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Play Button or Out of Lives Refill Option
                if (lives > 0) {
                    GlowButton(
                        label = LanguageManager.get("lvl.play", "ИГРАТЬ (❤️ 1)"),
                        color = Color(0xFFFF5722),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        onClick = {
                            if (LivesManager.consumeLife()) {
                                onStartGame()
                            }
                        }
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = LanguageManager.get("lvl.no_lives", "💔 Закончились жизни!"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonRed
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        GlowButton(
                            label = LanguageManager.get("lvl.refill_lives", "ПОПОЛНИТЬ ЖИЗНИ 🪙 200"),
                            color = Color(0xFF4CAF50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            onClick = {
                                if (LivesManager.refillLives()) {
                                    // Successfully refilled!
                                } else {
                                    onOpenShop()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
