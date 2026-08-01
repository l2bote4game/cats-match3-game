package com.example.catsmatch_3meowquest.ui.components

import com.example.catsmatch_3meowquest.data.LanguageManager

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.catsmatch_3meowquest.data.LivesManager
import com.example.catsmatch_3meowquest.data.ShelterRepository
import com.example.catsmatch_3meowquest.data.UserPreferences

@Composable
fun ShopModal(
    onDismiss: () -> Unit,
) {
    val coins by ShelterRepository.coins.collectAsState()
    val stars by ShelterRepository.stars.collectAsState()
    val lives by LivesManager.lives.collectAsState()
    val progressVersion by UserPreferences.progressVersion.collectAsState()

    val fishCount = UserPreferences.getToyCount("fresh_fish")
    val yarnCount = UserPreferences.getToyCount("yarn_ball")
    val laserCount = UserPreferences.getToyCount("laser_pointer")
    val milkCount = UserPreferences.getToyCount("milk_bowl")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFFFFFBF5))
                    .border(2.5.dp, Color(0xFFFFD54F), RoundedCornerShape(26.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ─── 1. HEADER ────────────────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0F2F1)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛒", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = LanguageManager.get("shop.title", "Уютный Магазин "),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF3E2723)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF009688))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Cozy Shop", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            Text(
                                text = LanguageManager.get("shop.subtitle", "Обменивайте ресурсы, пополняйте энергию и получайте награды!"),
                                fontSize = 10.sp,
                                color = Color(0xFF8D6E63)
                            )
                        }
                    }

                    // Top-right Home Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFB300), Color(0xFFFF8F00))))
                            .border(2.dp, Color.Black, RoundedCornerShape(18.dp))
                            .clickable { onDismiss() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🏠", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(LanguageManager.get("shop.to_shelter", "В приют"), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ─── 2. TOP RESOURCE HUD ─────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.5.dp, Color(0xFFF5EBE0), RoundedCornerShape(18.dp))
                        .padding(vertical = 10.dp, horizontal = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Coins
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🪙", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(LanguageManager.get("shop.coins", "МОНЕТКИ"), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8D6E63))
                                Text("$coins", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
                            }
                        }

                        // Stars
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(LanguageManager.get("shop.meta_stars", "МЕТА-ЗВЕЗДЫ"), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8D6E63))
                                Text("$stars", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
                            }
                        }

                        // Energy
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⚡", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(LanguageManager.get("shop.energy", "ЭНЕРГИЯ"), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8D6E63))
                                Text("$lives / 5", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ─── 3. ROW 1: ENERGY REFILL & STAR EXCHANGE ────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left Card: +1 Energy (10 coins)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFFE0F7FA), RoundedCornerShape(18.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⚡", fontSize = 22.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFE0F7FA))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(LanguageManager.get("shop.refill", "Пополнение"), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00838F))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LanguageManager.get("shop.energy_item", "+1 Энергия (+1 ⚡)"), fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
                            Text(LanguageManager.get("shop.energy_desc", "Пополняет 1 очко энергии за 10 монеток для игры на Match-3 уровнях."), fontSize = 9.sp, color = Color(0xFF795548))
                            Spacer(modifier = Modifier.height(10.dp))

                            val canAffordEnergy = coins >= 10 && lives < 5
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (canAffordEnergy) Color(0xFF00B0FF) else Color.LightGray)
                                    .clickable(enabled = canAffordEnergy) {
                                        LivesManager.addSingleLife(10)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (lives >= 5) LanguageManager.get("shop.energy_full", "Полный запас ⚡") else LanguageManager.get("shop.buy_energy", "🪙 Купить +1 ⚡ за 10 🪙"),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Right Card: Star to Coins (+50 coins for 1 star)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFFFFF8E1), RoundedCornerShape(18.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🪙", fontSize = 22.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFFFF8E1))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(LanguageManager.get("shop.resources", "Ресурсы"), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF57F17))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LanguageManager.get("shop.coin_pack", "Пакет Монеток (+50 🪙)"), fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
                            Text(LanguageManager.get("shop.coin_pack_desc", "Обменяйте 1 Мета-Звезду с пройденных уровней на 50 золотых монеток для мебели."), fontSize = 9.sp, color = Color(0xFF795548))
                            Spacer(modifier = Modifier.height(10.dp))

                            val canExchangeStar = stars >= 1
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (canExchangeStar) Color(0xFFFF9800) else Color.LightGray)
                                    .clickable(enabled = canExchangeStar) {
                                        ShelterRepository.exchangeStarForCoins(1, 50)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = LanguageManager.get("shop.trade_star", "⭐ Обменять за 1 ⭐"),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ─── 4. SECTION TITLE: TOYS AND TREATS FOR CATS ─────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📦 ", fontSize = 14.sp)
                    Text(
                        text = LanguageManager.get("shop.cat_goods", "Товары для котиков (Игрушки и Лакомства)"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF3E2723)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ─── 5. 4 CAT TOYS GRID ──────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Toy 1: Fresh Fish 🐟
                    ToyShopCard(
                        modifier = Modifier.weight(1f),
                        icon = "🐟",
                        name = LanguageManager.get("shop.fish", "Свежая Рыбка"),
                        desc = LanguageManager.get("shop.fish_desc", "Вкуснейшее лакомство! Поднимает настроение до HAPPY."),
                        priceCoins = 15,
                        ownedCount = fishCount,
                        userCoins = coins,
                        onBuy = {
                            if (coins >= 15) {
                                ShelterRepository.addCoins(-15)
                                UserPreferences.addToyCount("fresh_fish", 1)
                            }
                        }
                    )

                    // Toy 2: Yarn Ball 🧶
                    ToyShopCard(
                        modifier = Modifier.weight(1f),
                        icon = "🧶",
                        name = LanguageManager.get("shop.yarn", "Клубок ниток"),
                        desc = LanguageManager.get("shop.yarn_desc", "Мягкий яркий клубок для весёлых игр в комнате."),
                        priceCoins = 25,
                        ownedCount = yarnCount,
                        userCoins = coins,
                        onBuy = {
                            if (coins >= 25) {
                                ShelterRepository.addCoins(-25)
                                UserPreferences.addToyCount("yarn_ball", 1)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Toy 3: Laser Pointer 🔦
                    ToyShopCard(
                        modifier = Modifier.weight(1f),
                        icon = "🔦",
                        name = LanguageManager.get("shop.laser", "Лазерная указка"),
                        desc = LanguageManager.get("shop.laser_desc", "Красный луччик! Заставляет котиков сбегаться и играть!"),
                        priceCoins = 40,
                        ownedCount = laserCount,
                        userCoins = coins,
                        onBuy = {
                            if (coins >= 40) {
                                ShelterRepository.addCoins(-40)
                                UserPreferences.addToyCount("laser_pointer", 1)
                            }
                        }
                    )

                    // Toy 4: Milk Bowl 🥛
                    ToyShopCard(
                        modifier = Modifier.weight(1f),
                        icon = "🥛",
                        name = LanguageManager.get("shop.milk", "Миска молока"),
                        desc = LanguageManager.get("shop.milk_desc", "Парное кошачье молоко для полного счастья."),
                        priceCoins = 20,
                        ownedCount = milkCount,
                        userCoins = coins,
                        onBuy = {
                            if (coins >= 20) {
                                ShelterRepository.addCoins(-20)
                                UserPreferences.addToyCount("milk_bowl", 1)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun ToyShopCard(
    modifier: Modifier = Modifier,
    icon: String,
    name: String,
    desc: String,
    priceCoins: Int,
    ownedCount: Int,
    userCoins: Int,
    onBuy: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFF5EBE0), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF3E0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(icon, fontSize = 20.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFCE4EC))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(LanguageManager.get("shop.owned", "У вас:") + " $ownedCount", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2185B))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(name, fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
            Text(desc, fontSize = 8.5.sp, color = Color(0xFF8D6E63), minLines = 2, maxLines = 2)

            Spacer(modifier = Modifier.height(8.dp))

            val canAfford = userCoins >= priceCoins
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (canAfford) Color(0xFFFF9800) else Color.LightGray)
                    .clickable(enabled = canAfford, onClick = onBuy),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🪙 $priceCoins " + LanguageManager.get("shop.per_unit", "/ 1 шт."),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}
