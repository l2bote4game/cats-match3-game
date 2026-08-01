package com.example.catsmatch_3meowquest.ui.screens

import com.example.catsmatch_3meowquest.ui.safeAreaPadding

import com.example.catsmatch_3meowquest.ui.safeTopPadding

import com.example.catsmatch_3meowquest.data.LanguageManager

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldMain
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonGreen
import com.example.catsmatch_3meowquest.theme.TextPrimary
import com.example.catsmatch_3meowquest.theme.TextSecondary
import com.example.catsmatch_3meowquest.ui.components.GlowButton
import com.example.catsmatch_3meowquest.ui.viewmodel.ExpressOrder
import com.example.catsmatch_3meowquest.ui.viewmodel.TownBuilding
import com.example.catsmatch_3meowquest.ui.viewmodel.TownViewModel

@Composable
fun TownScreen(
    onGame: () -> Unit,
    onMap: () -> Unit,
    viewModel: TownViewModel = viewModel()
) {
    val state by viewModel.townState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        SceneBackground(Location.SUNNY_BEACH, modifier = Modifier.fillMaxSize())
        // A light wash only — the town used to sit under a heavy black veil and a
        // slab of dark purple, which had nothing to do with the rest of the game.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0x1A1B2A5A), Color(0x591B2A5A)))
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeAreaPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            TownEmpireHeader(
                coins = state.coins,
                gems = state.gems,
                catnip = state.catnip,
                tuna = state.tuna,
                milk = state.milk,
                castleLevel = state.townLevel,
                multiplier = state.empireMultiplier,
                onBack = onMap,
                onHarvestAll = { viewModel.harvestAll() }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                TownAction("🎮", LanguageManager.get("town.match3", "3-в-Ряд"), Color(0xFFFFB347), Color(0xFFE4622F), Modifier.weight(1f), onGame)
                TownAction("🚂", LanguageManager.get("town.orders", "Заказы"), Color(0xFF63D2E8), Color(0xFF0F86AE), Modifier.weight(1f)) { viewModel.openModal("orders") }
                TownAction("🗺️", LanguageManager.get("town.map", "Карта"), Color(0xFFC98BE8), Color(0xFF7B2FB0), Modifier.weight(1f), onMap)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFFBF0), Color(0xFFFFF0D8))))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LanguageManager.get("town.title", "🏰 КОТО-ИМПЕРИЯ"),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFE8630A),
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = LanguageManager.get("town.tap_hint", "Нажмите на здание для сбора!"),
                        fontSize = 9.5.sp,
                        color = Color(0xFF8D6E63),
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.buildings) { building ->
                        BuildingEmpireCard(
                            building = building,
                            canUpgrade = state.coins >= building.upgradeCostCoins,
                            onHarvest = { viewModel.harvestBuilding(building.id) },
                            onUpgrade = { viewModel.upgradeBuilding(building.id) }
                        )
                    }
                }
            }
        }

        if (state.activeModal == "orders") {
            OrdersDialog(
                orders = state.orders,
                catnip = state.catnip,
                tuna = state.tuna,
                milk = state.milk,
                onFulfill = { viewModel.fulfillOrder(it) },
                onClose = { viewModel.openModal(null) }
            )
        }
    }
}

/** A candy action button: white rim, gradient body, glyph over a label. */
@Composable
private fun TownAction(
    icon: String,
    label: String,
    top: Color,
    bottom: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.92f))
            .padding(2.5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(icon, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
    }
}

@Composable
private fun TownChip(icon: String, value: String, tint: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.75f))))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(icon, fontSize = 12.sp)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
    }
}

@Composable
private fun TownEmpireHeader(
    coins: Int,
    gems: Int,
    catnip: Int,
    tuna: Int,
    milk: Int,
    castleLevel: Int,
    multiplier: Float,
    onBack: () -> Unit,
    onHarvestAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.92f))
            .padding(3.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFBF0), Color(0xFFFFEFD4))))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFB347), Color(0xFFE4622F))))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("←", fontSize = 17.sp, color = Color.White, fontWeight = FontWeight.Black)
                }
                Column {
                    Text(
                        text = LanguageManager.get("town.castle", "🏰 Замок Ур.") + " $castleLevel",
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE8630A),
                        fontSize = 15.sp
                    )
                    Text(
                        text = "×" + String.format("%.2f", multiplier),
                        fontSize = 10.sp,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFD166), Color(0xFFEF8C1F))))
                    .clickable(onClick = onHarvestAll)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    text = LanguageManager.get("town.collect_all", "💰 Собрать всё"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF5D3A05)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TownChip("🪙", "$coins", Color(0xFFFFC24D))
            TownChip("💎", "$gems", Color(0xFF7FC8F5))
            TownChip("🌿", "$catnip", Color(0xFF8BD48F))
            TownChip("🥫", "$tuna", Color(0xFFFF9E7A))
            TownChip("🥛", "$milk", Color(0xFFB9C7E8))
        }
    }
}

@Composable
private fun BuildingEmpireCard(
    building: TownBuilding,
    canUpgrade: Boolean,
    onHarvest: () -> Unit,
    onUpgrade: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (building.readyToHarvest) 1.03f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "harvest_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (building.readyToHarvest) Brush.verticalGradient(listOf(Color(0xFFFFD166), Color(0xFFF29D2E)))
                else androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.92f))
            )
            .padding(2.5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (building.readyToHarvest) Brush.verticalGradient(listOf(Color(0xFFFFFCEF), Color(0xFFFFF0C9)))
                else Brush.verticalGradient(listOf(Color(0xFFFFFDF8), Color(0xFFF3F0E6)))
            )
            .clickable { if (building.readyToHarvest) onHarvest() }
            .padding(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(building.emoji, fontSize = 28.sp)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFB347), Color(0xFFE4622F))))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        LanguageManager.get("town.level_short", "Ур.") + " ${building.level}",
                        fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(building.name, fontWeight = FontWeight.Black, fontSize = 13.sp, color = Color(0xFF4E342E))
            Text(
                building.description, fontSize = 9.sp, color = Color(0xFF8D6E63),
                maxLines = 2, minLines = 2
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = building.bonusPerLevelDesc,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (building.readyToHarvest) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFF5B301))))
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        LanguageManager.get("town.harvest", "✨ Собрать урожай!"),
                        fontSize = 11.sp, color = Color(0xFF5D3A05), fontWeight = FontWeight.Black
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = building.nextLevelBonusDesc,
                        fontSize = 8.5.sp,
                        color = Color(0xFFB1651A),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (canUpgrade) Brush.verticalGradient(listOf(Color(0xFF63D2E8), Color(0xFF0F86AE)))
                                else Brush.verticalGradient(listOf(Color(0xFFCFCFCF), Color(0xFFA9A9A9)))
                            )
                            .clickable(enabled = canUpgrade) { onUpgrade() }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            LanguageManager.get("town.upgrade", "⬆ Улучшить") + " (${building.upgradeCostCoins} 🪙)",
                            fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrdersDialog(
    orders: List<ExpressOrder>,
    catnip: Int,
    tuna: Int,
    milk: Int,
    onFulfill: (String) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF252466))
                .border(2.dp, BoardFrameGoldMain, RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(LanguageManager.get("town.orders_title", "🚂 КОТО-ЭКСПРЕСС: ЗАКАЗЫ"), style = MaterialTheme.typography.titleMedium, color = NeonGold, fontWeight = FontWeight.Black)
                Text("✕", fontSize = 20.sp, color = Color.White, modifier = Modifier.clickable { onClose() })
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                orders.forEach { order ->
                    val canFulfill = catnip >= order.reqCatnip && tuna >= order.reqTuna && milk >= order.reqMilk
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1E1E38))
                            .border(1.dp, Color(0xFF4A4B8C), RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(order.title, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(LanguageManager.get("town.need", "Нужно:") + " 🌿${order.reqCatnip}  🥫${order.reqTuna}  🥛${order.reqMilk}", fontSize = 10.sp, color = Color(0xFFAED581))
                            Text("Награда: ${order.rewardCoins}🪙 + ${order.rewardGems}💎 ${order.rewardBooster?.let { "+ $it" } ?: ""}", fontSize = 10.sp, color = NeonGold, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (canFulfill) Color(0xFF2E7D32) else Color.Gray)
                                .clickable(enabled = canFulfill) { onFulfill(order.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(if (canFulfill) LanguageManager.get("town.send", "Отправить 🚂") else LanguageManager.get("town.not_enough", "Мало ресурсов"), fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
