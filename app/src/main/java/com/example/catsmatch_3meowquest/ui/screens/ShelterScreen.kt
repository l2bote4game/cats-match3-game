package com.example.catsmatch_3meowquest.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.audio.SoundManager
import com.example.catsmatch_3meowquest.data.ShelterRepository
import com.example.catsmatch_3meowquest.data.model.AnchorSlotType
import com.example.catsmatch_3meowquest.data.model.CatEntity
import com.example.catsmatch_3meowquest.data.model.CatMood
import com.example.catsmatch_3meowquest.data.model.FurnitureItem
import com.example.catsmatch_3meowquest.data.model.RoomBlueprint
import com.example.catsmatch_3meowquest.data.model.ShelterQuest
import com.example.catsmatch_3meowquest.ui.components.GlowButton

@Composable
fun ShelterScreen(
    onGame: () -> Unit,
    onMap: () -> Unit,
) {
    val stars by ShelterRepository.stars.collectAsState()
    val coins by ShelterRepository.coins.collectAsState()
    val gems by ShelterRepository.gems.collectAsState()
    val unlockedRoomIds by ShelterRepository.unlockedRoomIds.collectAsState()
    val installedFurniture by ShelterRepository.installedFurniture.collectAsState()
    val cats by ShelterRepository.cats.collectAsState()
    val quests by ShelterRepository.quests.collectAsState()

    var selectedRoomId by remember { mutableStateOf("room_living") }
    var selectedCatForDetail by remember { mutableStateOf<CatEntity?>(null) }
    var selectedSlotForFurniture by remember { mutableStateOf<AnchorSlotType?>(null) }
    var showQuestsModal by remember { mutableStateOf(false) }

    val currentRoom = ShelterRepository.ROOMS.find { it.id == selectedRoomId } ?: ShelterRepository.ROOMS[0]
    val roomCats = cats.filter { it.currentRoomId == selectedRoomId }

    Box(modifier = Modifier.fillMaxSize()) {
        // Room Backdrop Gradient & Cozy Texture
        Image(
            painter = painterResource(id = R.drawable.bg_home),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(currentRoom.themeGradient[0]).copy(alpha = 0.85f),
                            Color(currentRoom.themeGradient[1]).copy(alpha = 0.90f),
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // ─── TOP RESOURCE & ROOM BAR ───────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Resources Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xEE1E1B3A))
                        .border(2.dp, Color(0xFFFFD700), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🏡 КОТО-ПРИЮТ", style = MaterialTheme.typography.titleSmall, color = Color(0xFFFFD700), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("⭐ $stars", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFD700), fontWeight = FontWeight.Bold)
                        Text("🪙 $coins", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFCC80))
                        Text("💎 $gems", style = MaterialTheme.typography.labelLarge, color = Color(0xFF80DEEA))
                    }
                }

                // Room Selector Tabs (Floor 1 & Floor 2 Rooms)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(ShelterRepository.ROOMS.size) { idx ->
                        val room = ShelterRepository.ROOMS[idx]
                        val isUnlocked = unlockedRoomIds.contains(room.id)
                        val isSelected = selectedRoomId == room.id

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        isSelected -> Color(0xFFFFD700)
                                        isUnlocked -> Color(0xFF381F59)
                                        else       -> Color(0xAA424242)
                                    }
                                )
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) Color(0xFFFF9800) else Color(0x66FFFFFF),
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .clickable {
                                    if (isUnlocked) {
                                        selectedRoomId = room.id
                                    } else {
                                        if (ShelterRepository.unlockRoom(room.id)) {
                                            selectedRoomId = room.id
                                        }
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = if (isUnlocked) "Этаж ${room.floor}: ${room.name}" else "🔒 Этаж ${room.floor}: ${room.name} (${room.costStars}⭐)",
                                fontSize = 11.sp,
                                color = if (isSelected) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ─── INTERACTIVE ROOM CANVAS (FURNITURE & ROAMING CATS) ────────────
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x99FFFFFF))
                    .border(3.dp, Color(0xFFFFD54F), RoundedCornerShape(24.dp))
                    .padding(12.dp),
            ) {
                // Room Title
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(currentRoom.name, style = MaterialTheme.typography.titleMedium, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
                        Text("Котиков: ${roomCats.size}", fontSize = 10.sp, color = Color(0xFF6D4C41), fontWeight = FontWeight.Bold)
                    }
                    Text(currentRoom.description, fontSize = 9.sp, color = Color(0xFF8D6E63))

                    Spacer(modifier = Modifier.height(10.dp))

                    // Furniture Grid (Slot Items)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(currentRoom.slotTypes) { slotType ->
                            val installedKey = "${currentRoom.id}_${slotType.name}"
                            val installedId = installedFurniture[installedKey]
                            val furnitureItem = ShelterRepository.FURNITURE_CATALOG.find { it.id == installedId }

                            FurnitureSlotCard(
                                slotType = slotType,
                                installedItem = furnitureItem,
                                onClick = { selectedSlotForFurniture = slotType },
                            )
                        }
                    }
                }

                // Roaming Cats Overlays
                roomCats.forEach { cat ->
                    RoamingCatItem(
                        cat = cat,
                        onClick = {
                            SoundManager.play("click")
                            selectedCatForDetail = cat
                        },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(
                                x = (cat.posX * 260).dp,
                                y = (-(cat.posY * 140)).dp,
                            ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ─── BOTTOM ACTION BUTTONS ─────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlowButton("📋 Задания", Color(0xFF00ACC1), Modifier.weight(1f).height(44.dp)) { showQuestsModal = true }
                GlowButton("🎮 3-в-Ряд (⭐)", Color(0xFFFF9800), Modifier.weight(1f).height(44.dp)) { onGame() }
                GlowButton("🗺️ Карта", Color(0xFF8E24AA), Modifier.weight(1f).height(44.dp)) { onMap() }
            }
        }

        // ─── MODAL DIALOGS ──────────────────────────────────────────────────

        // 1. Cat Detail Dialog Modal
        selectedCatForDetail?.let { cat ->
            CatDetailDialog(
                cat = cat,
                onPet = { ShelterRepository.petCat(cat.id) },
                onFeed = { ShelterRepository.feedCat(cat.id) },
                onPlay = { ShelterRepository.playWithCat(cat.id) },
                onClose = { selectedCatForDetail = null },
            )
        }

        // 2. Furniture Picker Modal (Choice of 3 Decor Styles)
        selectedSlotForFurniture?.let { slot ->
            FurniturePickerDialog(
                slotType = slot,
                roomId = selectedRoomId,
                stars = stars,
                onInstall = { item ->
                    ShelterRepository.restoreFurniture(selectedRoomId, slot, item)
                    selectedSlotForFurniture = null
                },
                onClose = { selectedSlotForFurniture = null },
            )
        }

        // 3. Quests Modal
        if (showQuestsModal) {
            ShelterQuestsDialog(
                quests = quests,
                onClaim = { ShelterRepository.claimQuest(it) },
                onClose = { showQuestsModal = false },
            )
        }
    }
}

@Composable
private fun FurnitureSlotCard(
    slotType: AnchorSlotType,
    installedItem: FurnitureItem?,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (installedItem != null) Brush.verticalGradient(listOf(Color(0xFFFFF8F0), Color(0xFFFFF0DB)))
                else Brush.verticalGradient(listOf(Color(0xFFEDE7F6), Color(0xFFD1C4E9)))
            )
            .border(
                width = if (installedItem != null) 2.dp else 1.5.dp,
                color = if (installedItem != null) Color(0xFFFFB300) else Color(0xFF9FA8DA),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(installedItem?.icon ?: slotType.icon, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = installedItem?.name ?: "Восстановить: ${slotType.displayName}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2723),
            )
            Text(
                text = installedItem?.let { "${it.style.badge} ${it.buffDesc}" } ?: "Выберите стиль декора ✨",
                fontSize = 9.sp,
                color = Color(0xFFE65100),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun RoamingCatItem(
    cat: CatEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(onClick = onClick),
    ) {
        // Speech Bubble
        cat.speechBubble?.let { msg ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFFFB300), RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(msg, fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Cat Avatar & Mood Badge
        Box {
            Text(cat.avatar, fontSize = 38.sp)
            Text(
                text = cat.mood.emoji,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-4).dp),
            )
        }

        // Cat Name Badge
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(cat.colorHex))
                .padding(horizontal = 6.dp, vertical = 1.dp),
        ) {
            Text(cat.name, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CatDetailDialog(
    cat: CatEntity,
    onPet: () -> Unit,
    onFeed: () -> Unit,
    onPlay: () -> Unit,
    onClose: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable { onClose() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFFFF8F0))
                .border(3.dp, Color(0xFFFFD54F), RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${cat.avatar} ${cat.name}", style = MaterialTheme.typography.titleMedium, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
                Text("✕", fontSize = 20.sp, color = Color(0xFF3E2723), modifier = Modifier.clickable { onClose() })
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("Порода: ${cat.breed}  •  Уровень ${cat.level}", fontSize = 11.sp, color = Color(0xFF8D6E63))
            Text("Настроение: ${cat.mood.displayName} ${cat.mood.emoji}", fontSize = 12.sp, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))

            // Stats Bars
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatRow("Сытость 🥣", cat.hunger, Color(0xFFFF7043))
                StatRow("Счастье ❤️", cat.happiness, Color(0xFFEC407A))
                StatRow("Энергия ⚡", cat.energy, Color(0xFFFFCA28))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interaction Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlowButton("🐾 Погладить", Color(0xFFEC407A), Modifier.weight(1f).height(40.dp)) { onPet() }
                GlowButton("🥣 Покормить", Color(0xFFFF7043), Modifier.weight(1f).height(40.dp)) { onFeed() }
            }
            Spacer(modifier = Modifier.height(6.dp))
            GlowButton("🎾 Поиграть", Color(0xFFAB47BC), Modifier.fillMaxWidth().height(40.dp)) { onPlay() }
        }
    }
}

@Composable
private fun StatRow(label: String, valPercent: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 11.sp, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE0E0E0)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(valPercent / 100f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(color),
                )
            }
            Text("$valPercent%", fontSize = 10.sp, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FurniturePickerDialog(
    slotType: AnchorSlotType,
    roomId: String,
    stars: Int,
    onInstall: (FurnitureItem) -> Unit,
    onClose: () -> Unit,
) {
    val itemsForSlot = ShelterRepository.FURNITURE_CATALOG.filter { it.slotType == slotType }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable { onClose() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFFFF8F0))
                .border(3.dp, Color(0xFFFFD54F), RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🛠️ Декор: ${slotType.displayName}", style = MaterialTheme.typography.titleMedium, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
                Text("✕", fontSize = 20.sp, color = Color(0xFF3E2723), modifier = Modifier.clickable { onClose() })
            }

            Text("Выберите 1 из 3 стилистических вариантов за Звёзды ⭐", fontSize = 10.sp, color = Color(0xFF8D6E63))

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsForSlot.forEach { item ->
                    val canAfford = stars >= item.costStars

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(item.icon, fontSize = 28.sp)
                            Column {
                                Text("${item.style.badge} ${item.name}", style = MaterialTheme.typography.labelMedium, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
                                Text(item.description, fontSize = 9.sp, color = Color(0xFF8D6E63))
                                Text(item.buffDesc, fontSize = 9.sp, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (canAfford) Color(0xFFFF9800) else Color.Gray)
                                .clickable(enabled = canAfford) { onInstall(item) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text("${item.costStars} ⭐", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShelterQuestsDialog(
    quests: List<ShelterQuest>,
    onClaim: (String) -> Unit,
    onClose: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable { onClose() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFFFF8F0))
                .border(3.dp, Color(0xFFFFD54F), RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("📋 ЗАДАНИЯ КОТО-ПРИЮТА", style = MaterialTheme.typography.titleMedium, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
                Text("✕", fontSize = 20.sp, color = Color(0xFF3E2723), modifier = Modifier.clickable { onClose() })
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quests.forEach { quest ->
                    val isReady = quest.currentProgress >= quest.target && !quest.isCompleted

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (quest.isCompleted) Color(0xFFE0E0E0) else Color.White)
                            .border(1.5.dp, if (isReady) Color(0xFFFF9800) else Color(0xFFFFD54F), RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(quest.icon, fontSize = 26.sp)
                            Column {
                                Text(quest.title, style = MaterialTheme.typography.labelMedium, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
                                Text(quest.description, fontSize = 9.sp, color = Color(0xFF8D6E63))
                                Text("Прогресс: ${quest.currentProgress}/${quest.target}", fontSize = 9.sp, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            }
                        }

                        if (quest.isCompleted) {
                            Text("✅ Выполнено", fontSize = 10.sp, color = Color(0xFF388E3C), fontWeight = FontWeight.Bold)
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isReady) Color(0xFFFF9800) else Color.Gray)
                                    .clickable(enabled = isReady) { onClaim(quest.id) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = if (isReady) "Забрать (${quest.rewardStars}⭐ ${quest.rewardCoins}🪙)" else "${quest.rewardCoins}🪙",
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
