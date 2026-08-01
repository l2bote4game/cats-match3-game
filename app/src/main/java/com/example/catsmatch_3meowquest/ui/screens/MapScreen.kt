package com.example.catsmatch_3meowquest.ui.screens

import com.example.catsmatch_3meowquest.ui.safeAreaPadding

import com.example.catsmatch_3meowquest.ui.safeTopPadding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.engine.model.LevelGoal
import com.example.catsmatch_3meowquest.engine.model.LevelRepository
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldMain
import com.example.catsmatch_3meowquest.theme.GlassTint
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonGreen
import com.example.catsmatch_3meowquest.theme.TextPrimary
import com.example.catsmatch_3meowquest.theme.TextSecondary

private data class LevelNode(
    val id: Int,
    val worldKey: String,
    val stars: Int,
    val unlocked: Boolean,
    val goalDesc: String,
)

@Composable
fun MapScreen(
    onLevelClick: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val currentLang by LanguageManager.currentLanguage.collectAsState()
    val progressVersion by com.example.catsmatch_3meowquest.data.UserPreferences.progressVersion.collectAsState()
    val unlockedLevel = com.example.catsmatch_3meowquest.data.UserPreferences.getUnlockedLevel()
    val lives by com.example.catsmatch_3meowquest.data.LivesManager.lives.collectAsState()
    val coins by com.example.catsmatch_3meowquest.data.ShelterRepository.coins.collectAsState()

    var selectedLevelForPreview by remember { mutableStateOf<Int?>(null) }
    var showShopModal by remember { mutableStateOf(false) }

    val levels = androidx.compose.runtime.remember(progressVersion, currentLang) {
        (1..50).map { id ->
            val cfg = LevelRepository.getLevel(id)
            val goalText = when (val g = cfg.goal) {
                is LevelGoal.ReachScore -> "${g.targetScore} ${LanguageManager.get("pts")}"
                is LevelGoal.CollectTiles -> "${g.count} ${LanguageManager.get("cats_goal")}"
                is LevelGoal.ClearObstacles -> "${g.count} ${LanguageManager.get("clear_boxes")}"
            }
            val worldKey = when (cfg.worldName) {
                "🏡 Уютный Дом" -> "world_1"
                "🌸 Сад Котиков" -> "world_2"
                "🏖️ Солнечный Пляж" -> "world_3"
                "🎃 Хэллоуин" -> "world_4"
                else -> "world_5"
            }
            LevelNode(
                id        = id,
                worldKey  = worldKey,
                stars     = com.example.catsmatch_3meowquest.data.UserPreferences.getStarsForLevel(id),
                unlocked  = id <= unlockedLevel,
                goalDesc  = goalText,
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SceneBackground(Location.CAT_GARDEN, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeAreaPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            // ─── Prominent Top Bar ─────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Large Prominent 🏠 МЕНЮ Button
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFF9800), Color(0xFFFF5722))
                            )
                        )
                        .border(2.dp, Color(0xFFFFE082), RoundedCornerShape(22.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(text = "🏠", fontSize = 18.sp)
                        Text(
                            text = LanguageManager.get("menu"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White,
                        )
                    }
                }

                // Hearts / Coins Pill Button
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF281944).copy(alpha = 0.9f))
                            .border(1.5.dp, NeonGold, RoundedCornerShape(20.dp))
                            .clickable { showShopModal = true }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "❤️ $lives/5  🪙 $coins",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ─── Compact 2-Column Level Grid ──────────────────────────────────
            val groupedLevels = levels.groupBy { it.worldKey }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                groupedLevels.forEach { (worldKey, worldLevels) ->
                    item(span = { GridItemSpan(2) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xBB4A148C), Color(0xBB311B92))
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = LanguageManager.get(worldKey),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = NeonGold,
                            )
                        }
                    }

                    items(worldLevels.size) { index ->
                        val node = worldLevels[index]
                        CompactLevelCard(
                            level = node,
                            onClick = { selectedLevelForPreview = node.id }
                        )
                    }
                }
            }
        }

        // Render Modals
        selectedLevelForPreview?.let { lvlId ->
            com.example.catsmatch_3meowquest.ui.components.LevelPreviewModal(
                levelId = lvlId,
                onStartGame = {
                    selectedLevelForPreview = null
                    onLevelClick(lvlId)
                },
                onDismiss = { selectedLevelForPreview = null },
                onOpenShop = {
                    selectedLevelForPreview = null
                    showShopModal = true
                }
            )
        }

        if (showShopModal) {
            com.example.catsmatch_3meowquest.ui.components.ShopModal(
                onDismiss = { showShopModal = false }
            )
        }
    }
}

@Composable
private fun CompactLevelCard(level: LevelNode, onClick: () -> Unit) {
    val borderColor = when {
        level.stars >= 3 -> BoardFrameGoldMain
        level.stars >= 1 -> NeonGreen
        level.unlocked   -> NeonGold
        else             -> TextSecondary.copy(alpha = 0.3f)
    }
    val bgAlpha = if (level.unlocked) 0.95f else 0.4f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF281944).copy(alpha = bgAlpha))
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(listOf(borderColor, borderColor.copy(alpha = 0.4f))),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(enabled = level.unlocked, onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Level Cat Badge / Lock
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    if (level.unlocked)
                        Brush.radialGradient(listOf(BoardFrameGoldMain.copy(alpha = 0.6f), GlassTint))
                    else
                        Brush.radialGradient(listOf(GlassTint, Color.Transparent))
                )
                .border(1.5.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (level.unlocked) {
                Image(
                    painter = painterResource(id = R.drawable.cat_ginger),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Text(text = "🔒", fontSize = 16.sp)
            }
        }

        // Info Column
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${LanguageManager.get("level")} ${level.id}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = level.goalDesc,
                fontSize = 11.sp,
                color = NeonGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (level.stars > 0) {
                Row {
                    for (i in 1..3) {
                        Text(
                            text = if (i <= level.stars) "★" else "☆",
                            fontSize = 12.sp,
                            color = if (i <= level.stars) NeonGold else TextSecondary.copy(alpha = 0.4f),
                        )
                    }
                }
            }
        }
    }
}
