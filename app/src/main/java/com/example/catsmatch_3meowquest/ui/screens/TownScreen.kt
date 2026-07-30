package com.example.catsmatch_3meowquest.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import com.example.catsmatch_3meowquest.ui.components.GlowButton
import com.example.catsmatch_3meowquest.ui.viewmodel.ExpressOrder
import com.example.catsmatch_3meowquest.ui.viewmodel.TownBuilding
import com.example.catsmatch_3meowquest.ui.viewmodel.TownViewModel

@Composable
fun TownScreen(
    onGame: () -> Unit,
    onMap: () -> Unit,
    onMiniGames: () -> Unit,
    viewModel: TownViewModel = viewModel()
) {
    val state by viewModel.townState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Town background scene
        Image(
            painter = painterResource(id = R.drawable.bg_home),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ─── TOP RESOURCE BAR ──────────────────────────────────────────────
            TownResourceHeader(state.coins, state.gems, state.catnip, state.tuna, state.milk, state.townLevel)

            Spacer(modifier = Modifier.height(10.dp))

            // ─── ACTION NAV BUTTONS ───────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlowButton("🎮 3-в-Ряд", Color(0xFFFF9800), Modifier.weight(1f).height(44.dp)) { onGame() }
                GlowButton("🚂 Заказы", Color(0xFF00ACC1), Modifier.weight(1f).height(44.dp)) { viewModel.openModal("orders") }
                GlowButton("📌 Мини-Игры", Color(0xFF9C27B0), Modifier.weight(1f).height(44.dp)) { onMiniGames() }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ─── TOWN BUILDINGS GRID ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1E1E38).copy(alpha = 0.85f))
                    .border(2.dp, Color(0xFF4A4B8C), RoundedCornerShape(24.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏰 Ваша Кото-Империя",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFD700),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Нажмите на здание для сбора урожая!",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.buildings) { building ->
                            BuildingCard(
                                building = building,
                                canUpgrade = state.coins >= building.upgradeCostCoins,
                                onHarvest = { viewModel.harvestBuilding(building.id) },
                                onUpgrade = { viewModel.upgradeBuilding(building.id) }
                            )
                        }
                    }
                }
            }
        }

        // ─── ORDERS DIALOG MODAL ────────────────────────────────────────────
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

@Composable
private fun TownResourceHeader(coins: Int, gems: Int, catnip: Int, tuna: Int, milk: Int, level: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF2C2B7A), Color(0xFF1A1060))))
            .border(2.dp, Color(0xFF6A6BAC), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⭐ Уровень Города $level", style = MaterialTheme.typography.titleSmall, color = Color(0xFFFFD700))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🪙 $coins", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFD700))
                Text("💎 $gems", style = MaterialTheme.typography.labelLarge, color = Color(0xFF80DEEA))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text("🌿 Мята: $catnip", fontSize = 11.sp, color = Color(0xFFAED581))
            Text("🥫 Тунец: $tuna", fontSize = 11.sp, color = Color(0xFFFF8A65))
            Text("🥛 Молоко: $milk", fontSize = 11.sp, color = Color.White)
        }
    }
}

@Composable
private fun BuildingCard(
    building: TownBuilding,
    canUpgrade: Boolean,
    onHarvest: () -> Unit,
    onUpgrade: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (building.readyToHarvest) 1.05f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "harvest_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    if (building.readyToHarvest) listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))
                    else listOf(Color(0xFF3B3A7E), Color(0xFF252466))
                )
            )
            .border(
                width = if (building.readyToHarvest) 2.5.dp else 1.dp,
                color = if (building.readyToHarvest) Color(0xFFFFD700) else Color(0xFF4A4B8C),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable {
                if (building.readyToHarvest) onHarvest()
            }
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
                        .background(Color(0xFFFF9800))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Ур. ${building.level}", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(building.name, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text(building.description, fontSize = 9.sp, color = Color.White.copy(alpha = 0.7f), maxLines = 1)

            Spacer(modifier = Modifier.height(8.dp))

            if (building.readyToHarvest) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFD700))
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✨ Собрать урожай!", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (canUpgrade) Color(0xFF0277BD) else Color.Gray)
                        .clickable(enabled = canUpgrade) { onUpgrade() }
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⬆ Улучшить (${building.upgradeCostCoins} 🪙)", fontSize = 10.sp, color = Color.White)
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
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF252466))
                .border(2.dp, Color(0xFFFFD700), RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🚂 КОТО-ЭКСПРЕСС: ЗАКАЗЫ", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFFD700))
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
                            Text(order.title, style = MaterialTheme.typography.labelMedium, color = Color.White)
                            Text("Нужно: 🌿${order.reqCatnip}  🥫${order.reqTuna}  🥛${order.reqMilk}", fontSize = 10.sp, color = Color(0xFFAED581))
                            Text("Награда: ${order.rewardCoins}🪙 + ${order.rewardGems}💎 ${order.rewardBooster?.let { "+ $it" } ?: ""}", fontSize = 10.sp, color = Color(0xFFFFD700))
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (canFulfill) Color(0xFF2E7D32) else Color.Gray)
                                .clickable(enabled = canFulfill) { onFulfill(order.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(if (canFulfill) "Отправить 🚂" else "Недостаточно", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
