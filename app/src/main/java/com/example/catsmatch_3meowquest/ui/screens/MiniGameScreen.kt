package com.example.catsmatch_3meowquest.ui.screens

import com.example.catsmatch_3meowquest.ui.safeAreaPadding

import com.example.catsmatch_3meowquest.data.LanguageManager

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.ui.components.GlowButton

@Composable
fun MiniGameScreen(
    onTown: () -> Unit,
    onGame: () -> Unit
) {
    var pin1Pulled by remember { mutableStateOf(false) }
    var pin2Pulled by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        SceneBackground(Location.FLOWER_MEADOW, modifier = Modifier.fillMaxSize())

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeAreaPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlowButton(LanguageManager.get("mini.back_town", "← Городок"), Color(0xFFFF9800), Modifier.height(40.dp)) { onTown() }
                Text(LanguageManager.get("mini.title", "📌 МИНИ-ИГРА: СПАСИ КОТИКА"), style = MaterialTheme.typography.titleMedium, color = Color(0xFFFFD700), fontWeight = FontWeight.Bold)
                GlowButton(LanguageManager.get("mini.match3", "🎮 3-в-Ряд"), Color(0xFF00ACC1), Modifier.height(40.dp)) { onGame() }
            }

            // Main Interactive Rescue Puzzle Area
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(420.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1B1D38))
                    .border(3.dp, Color(0xFFFFD700), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(LanguageManager.get("mini.hint", "Нажмите на штифты 📌, чтобы накормить котика!"), fontSize = 12.sp, color = Color.White)

                    // TOP AREA: FISH & WATER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Danger Water
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF0277BD)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(LanguageManager.get("mini.water", "🌊 Вода"), fontSize = 11.sp, color = Color.White)
                        }

                        // Yummy Fish
                        val fishYAnim by animateFloatAsState(
                            targetValue = if (pin1Pulled && pin2Pulled) 180f else 0f,
                            animationSpec = tween(1000),
                            label = "fish_fall"
                        )
                        Box(
                            modifier = Modifier
                                .graphicsLayer { translationY = fishYAnim }
                                .size(70.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFF7043)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(LanguageManager.get("mini.fish", "🐟 Рыбка"), fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    // PINS BARRIERS
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Pin 1
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!pin1Pulled) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.8f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(Color(0xFFFFD700))
                                        .clickable {
                                            pin1Pulled = true
                                            if (pin2Pulled) isSuccess = true
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(LanguageManager.get("mini.pin1", "📌 Штифт 1 (Нажмите для извлечения)"), fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Text(LanguageManager.get("mini.pin1_done", "✅ Штифт 1 извлечен!"), fontSize = 10.sp, color = Color(0xFFAED581))
                            }
                        }

                        // Pin 2
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!pin2Pulled) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.8f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(Color(0xFFFF9800))
                                        .clickable {
                                            pin2Pulled = true
                                            if (pin1Pulled) isSuccess = true
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(LanguageManager.get("mini.pin2", "📌 Штифт 2 (Нажмите для извлечения)"), fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Text(LanguageManager.get("mini.pin2_done", "✅ Штифт 2 извлечен!"), fontSize = 10.sp, color = Color(0xFFAED581))
                            }
                        }
                    }

                    // BOTTOM AREA: CAT
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF381F59))
                            .border(3.dp, Color(0xFFFFD700), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isSuccess) "😻" else "🐱", fontSize = 48.sp)
                    }
                }
            }

            // SUCCESS DIALOG / REWARD
            if (isSuccess) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF2E7D32))
                        .padding(16.dp)
                ) {
                    Text(LanguageManager.get("mini.win", "🎉 ПОБЕДА! Котик сыт и счастлив!"), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(LanguageManager.get("mini.reward", "Награда: +500 🪙 Монет, +10 💎 Рубинов, +1 🌿 Мята!"), fontSize = 12.sp, color = Color(0xFFFFD700))
                    Spacer(modifier = Modifier.height(10.dp))
                    GlowButton(LanguageManager.get("mini.to_town", "🏰 Перейти в Городок"), Color(0xFFFFD700), Modifier.height(44.dp)) { onTown() }
                }
            } else {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
