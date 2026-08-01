package com.example.catsmatch_3meowquest.ui.screens

import com.example.catsmatch_3meowquest.ui.safeTopPadding

import com.example.catsmatch_3meowquest.data.LanguageManager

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
import com.example.catsmatch_3meowquest.data.LivesManager
import com.example.catsmatch_3meowquest.data.ShelterRepository
import com.example.catsmatch_3meowquest.data.model.CatEntity
import com.example.catsmatch_3meowquest.data.model.ShelterQuest
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldDark
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldLight
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldMain
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonGreen
import com.example.catsmatch_3meowquest.theme.NeonPink
import com.example.catsmatch_3meowquest.theme.TextPrimary
import com.example.catsmatch_3meowquest.ui.components.BottomNavBar
import com.example.catsmatch_3meowquest.ui.components.GlowButton
import com.example.catsmatch_3meowquest.ui.components.ShopModal

@Composable
fun MenuScreen(
    onPlayClick: () -> Unit,
    onShelterClick: () -> Unit = {},
    onGalleryClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTownClick: () -> Unit = {},
    onMiniGamesClick: () -> Unit = {},
) {
    val stars by ShelterRepository.stars.collectAsState()
    val coins by ShelterRepository.coins.collectAsState()
    val cats by ShelterRepository.cats.collectAsState()
    val quests by ShelterRepository.quests.collectAsState()
    val lives by LivesManager.lives.collectAsState()
    val installedFurniture by ShelterRepository.installedFurniture.collectAsState()

    var showRulesDialog by remember { mutableStateOf(false) }
    var showShopModal by remember { mutableStateOf(false) }
    var showQuestsModal by remember { mutableStateOf(false) }
    var showDevCheatModal by remember { mutableStateOf(false) }
    var selectedCatForDetail by remember { mutableStateOf<CatEntity?>(null) }

    val currentRoom = ShelterRepository.ROOMS[0]
    val roomCats = cats.filter { it.currentRoomId == currentRoom.id }

    Box(modifier = Modifier.fillMaxSize()) {
        // ─── 1. SCENE ────────────────────────────────────────────────────────
        // The menu used to have a cat wandering loose over the whole screen with a
        // speech bubble, which collided with every button it walked past. The scene
        // is now just the scene: calm, readable, and the same painted village the
        // first levels are played in.
        SceneBackground(Location.COSY_HOME, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x1A0B1030), Color(0x4D0B1030), Color(0x730B1030))
                    )
                )
        )

        // ─── 2. TOP BAR ──────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .safeTopPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ResourcePill("❤️", "$lives/5", Color(0xFFFF6E8A)) { showShopModal = true }
            ResourcePill("🪙", "$coins", Color(0xFFFFC24D)) { showShopModal = true }
            ResourcePill("⭐", "$stars", Color(0xFF7FC8F5)) { showShopModal = true }
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF00D26A))
                    .clickable { showDevCheatModal = true }
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = LanguageManager.get("menu.cheats", "🛠️ ЧИТЫ"),
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = Color(0xFF06331B),
                )
            }
        }

        // ─── 3. TITLE & MENU ─────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TitleCard()

            Spacer(modifier = Modifier.height(26.dp))

            // Two tidy rows of three, instead of buttons pinned to both screen edges
            // where they fought with the cat that used to wander across the menu.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                MenuTile("📋", LanguageManager.get("menu.quests", "Квесты"), Color(0xFF3ECFE8), Color(0xFF0E86A8), Modifier.weight(1f)) { showQuestsModal = true }
                MenuTile("🏙️", LanguageManager.get("menu.town", "Город"), Color(0xFF74D97A), Color(0xFF2E8B3E), Modifier.weight(1f), onClick = onTownClick)
                MenuTile("🏆", LanguageManager.get("menu.top", "Топ"), Color(0xFFFFCE55), Color(0xFFE08A00), Modifier.weight(1f), onClick = onLeaderboardClick)
            }
            Spacer(modifier = Modifier.height(11.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                MenuTile("🖼️", LanguageManager.get("menu.gallery", "Галерея"), Color(0xFFC98BE8), Color(0xFF8036B0), Modifier.weight(1f), onClick = onGalleryClick)
                MenuTile("📜", LanguageManager.get("menu.rules", "Правила"), Color(0xFFFF8FB6), Color(0xFFC2185B), Modifier.weight(1f)) { showRulesDialog = true }
                MenuTile("⚙️", LanguageManager.get("menu.options", "Опции"), Color(0xFF8C9BEA), Color(0xFF3949AB), Modifier.weight(1f), onClick = onSettingsClick)
            }
        }

        // ─── 5. BOTTOM EDGE HUD (PROMINENT PLAY BUTTON & NAV BAR) ──────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlowButton(
                label = LanguageManager.get("menu.play_map", "🎮 ИГРАТЬ НА КАРТЕ 🗺️"),
                color = Color(0xFFFF5722),
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(56.dp),
                onClick = onPlayClick
            )

            Spacer(modifier = Modifier.height(6.dp))

            BottomNavBar(
                currentScreen = com.example.catsmatch_3meowquest.Screen.Menu,
                onNavigate = { screen ->
                    when (screen) {
                        is com.example.catsmatch_3meowquest.Screen.Map -> onPlayClick()
                        is com.example.catsmatch_3meowquest.Screen.Shelter -> onShelterClick()
                        is com.example.catsmatch_3meowquest.Screen.Town -> onTownClick()
                        is com.example.catsmatch_3meowquest.Screen.Gallery -> onGalleryClick()
                        is com.example.catsmatch_3meowquest.Screen.Leaderboard -> onLeaderboardClick()
                        is com.example.catsmatch_3meowquest.Screen.Settings -> onSettingsClick()
                        else -> {}
                    }
                },
                onOpenShop = { showShopModal = true }
            )
        }

        // ─── MODALS ────────────────────────────────────────────────────────────
        if (showRulesDialog) {
            RulesDialog(onDismiss = { showRulesDialog = false })
        }

        if (showShopModal) {
            ShopModal(onDismiss = { showShopModal = false })
        }

        if (showDevCheatModal) {
            com.example.catsmatch_3meowquest.ui.components.DevCheatDialog(
                onDismiss = { showDevCheatModal = false }
            )
        }

        selectedCatForDetail?.let { selected ->
            val currentCat = cats.find { it.id == selected.id } ?: selected
            MenuCatDetailDialog(
                cat = currentCat,
                onPet = {
                    SoundManager.play("match")
                    ShelterRepository.petCat(currentCat.id)
                },
                onFeed = {
                    SoundManager.play("match")
                    ShelterRepository.feedCat(currentCat.id)
                },
                onPlay = {
                    SoundManager.play("match")
                    ShelterRepository.playWithCat(currentCat.id)
                },
                onClose = { selectedCatForDetail = null }
            )
        }
    }
}

@Composable
private fun SideEdgeIconButton(
    icon: String,
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xDD1E1133))
            .border(1.5.dp, color, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(icon, fontSize = 20.sp)
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun MenuCatDetailDialog(
    cat: CatEntity,
    onPet: () -> Unit,
    onFeed: () -> Unit,
    onPlay: () -> Unit,
    onClose: () -> Unit,
) {
    val friends = cat.friendsList.mapNotNull { friendId -> ShelterRepository.ALL_CATS.find { it.id == friendId } }
    val enemies = cat.enemiesList.mapNotNull { enemyId -> ShelterRepository.ALL_CATS.find { it.id == enemyId } }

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

            Text(LanguageManager.get("menu.breed", "Порода:") + " ${cat.displayBreed}  •  " + LanguageManager.get("menu.fav_spot", "Любимое место:") + " ${cat.favoriteFurniture.icon} ${cat.favoriteFurniture.displayName}", fontSize = 10.sp, color = Color(0xFF8D6E63))
            Text(LanguageManager.get("menu.mood", "Настроение:") + " ${cat.mood.displayName} ${cat.mood.emoji}", fontSize = 11.sp, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(10.dp))

            // Sims Thought Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEDE7F6))
                    .border(1.5.dp, Color(0xFF9FA8DA), RoundedCornerShape(14.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cat.currentThought ?: LanguageManager.get("menu.thought_walk", "💭 Обожаю гулять по приюту! ✨"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF311B92)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Need Stats Bars
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MenuStatRow(LanguageManager.get("menu.stat_hunger", "Сытость 🥣"), cat.hunger, Color(0xFFFF7043))
                MenuStatRow(LanguageManager.get("menu.stat_attention", "Внимание 🐾"), cat.attention, Color(0xFFAB47BC))
                MenuStatRow(LanguageManager.get("menu.stat_energy", "Энергия ⚡"), cat.energy, Color(0xFFFFCA28))
                MenuStatRow(LanguageManager.get("menu.stat_happiness", "Настроение 😊"), cat.happiness, Color(0xFFEC407A))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Relationships
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(LanguageManager.get("menu.friends", "Друзья ❤️:"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    Text(
                        text = if (friends.isNotEmpty()) friends.joinToString { "${it.avatar} ${it.name}" } else LanguageManager.get("menu.none_yet", "Пока нет"),
                        fontSize = 10.sp,
                        color = Color(0xFF388E3C)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(LanguageManager.get("menu.enemies", "Враги 😾:"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    Text(
                        text = if (enemies.isNotEmpty()) enemies.joinToString { "${it.avatar} ${it.name}" } else LanguageManager.get("menu.none_yet", "Пока нет"),
                        fontSize = 10.sp,
                        color = Color(0xFFD32F2F)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlowButton(LanguageManager.get("menu.pet", "🐾 Погладить"), Color(0xFFEC407A), Modifier.weight(1f).height(42.dp)) { onPet() }
                GlowButton(LanguageManager.get("menu.feed", "🥣 Покормить (30 🪙)"), Color(0xFFFF7043), Modifier.weight(1f).height(42.dp)) { onFeed() }
            }
        }
    }
}

@Composable
private fun MenuStatRow(label: String, valPercent: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 10.sp, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(10.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0E0E0))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(valPercent / 100f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

/**
 * The game title on a cream plaque with a golden rim and a soft halo, so it reads as
 * a sign hanging in the village rather than plain text dropped on the sky.
 */
@Composable
private fun TitleCard() {
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFE9A8), Color(0xFFFFB347), Color(0xFFFF8A3D))
                    )
                )
                .padding(4.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFFFFDF4), Color(0xFFFFF1D6)))
                )
                .padding(horizontal = 30.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("🐾", fontSize = 20.sp)
                    Text("🐱", fontSize = 34.sp)
                    Text("🐾", fontSize = 20.sp)
                }
                Text(
                    text = "CAT CRUSH",
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    color = Color(0xFFE8630A),
                    letterSpacing = 2.sp,
                )
                Text(
                    text = LanguageManager.get("subtitle"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = Color(0xFF8D5A2B),
                    letterSpacing = 0.9.sp,
                )
            }
        }
    }
}

/** A small cream capsule holding one resource; tapping any of them opens the shop. */
@Composable
private fun ResourcePill(icon: String, value: String, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.92f))
            .padding(2.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.75f))))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(icon, fontSize = 13.sp)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
        )
    }
}

/**
 * One menu tile: a rounded card with a big glyph over a coloured plate, a light rim
 * and a top highlight so it looks pressable. Three fit a phone width without cramping.
 */
@Composable
private fun MenuTile(
    icon: String,
    label: String,
    top: Color,
    bottom: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.95f))
            .padding(3.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .clickable {
                SoundManager.play("click")
                onClick()
            },
    ) {
        // glossy highlight across the upper half
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.30f), Color.Transparent)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(icon, fontSize = 27.sp)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
            )
        }
    }
}
