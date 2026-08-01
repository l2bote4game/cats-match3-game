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
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.data.LivesManager
import com.example.catsmatch_3meowquest.data.ShelterRepository
import com.example.catsmatch_3meowquest.data.UserPreferences
import com.example.catsmatch_3meowquest.data.model.CatEntity
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import com.example.catsmatch_3meowquest.ui.viewmodel.GameViewModel

@Composable
fun DevCheatDialog(
    onInstantWinLevel: (() -> Unit)? = null,
    gameViewModel: GameViewModel? = null,
    onCatRescued: ((CatEntity) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    var singleRescuedCatForModal by remember { mutableStateOf<CatEntity?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.80f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1E1035))
                .border(2.5.dp, Color(0xFF00E676), RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(LanguageManager.get("dev.title", "⚙️ РЕЖИМ РАЗРАБОТЧИКА"), style = MaterialTheme.typography.titleMedium, color = Color(0xFF00E676), fontWeight = FontWeight.Black)
                Text("✕", fontSize = 20.sp, color = Color.White, modifier = Modifier.clickable { onDismiss() })
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Section 1: Individual Cat Rescues (по 1 коту!)
                item {
                    Text(LanguageManager.get("dev.rescue_header", "🐾 СПАСЕНИЕ КОТОВ ПО ОДНОМУ:"), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD700))
                }

                ShelterRepository.ALL_CATS.forEach { catTemplate ->
                    item {
                        val isAlreadyUnlocked = ShelterRepository.cats.value.any { it.id == catTemplate.id }
                        val btnColor = if (isAlreadyUnlocked) Color.Gray else Color(catTemplate.colorHex)

                        DevCheatButton(
                            label = if (isAlreadyUnlocked) "${catTemplate.avatar} ${catTemplate.displayName} " + LanguageManager.get("dev.already_in", "(Уже в приюте)") else LanguageManager.get("dev.rescue_one", "🐈 Спасти 1 кота:") + " ${catTemplate.avatar} ${catTemplate.displayName} (" + LanguageManager.get("town.level_short", "Ур.") + " ${catTemplate.requiredLevel})",
                            color = btnColor
                        ) {
                            if (!isAlreadyUnlocked) {
                                val rescued = ShelterRepository.checkRescuedCats(catTemplate.requiredLevel)
                                if (rescued != null) {
                                    singleRescuedCatForModal = rescued
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }

                // Section 2: Match-3 & Super Cats Spawning
                item {
                    Text(LanguageManager.get("dev.match3_header", "🎮 3-В-РЯД И СУПЕР-КОТЫ:"), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD700))
                }

                onInstantWinLevel?.let { winAction ->
                    item {
                        DevCheatButton(LanguageManager.get("dev.instant_win", "🏆 Мгновенная Победа в 3-в-Ряд"), Color(0xFFFF5722)) {
                            winAction()
                            onDismiss()
                        }
                    }
                }

                gameViewModel?.let { vm ->
                    item {
                        DevCheatButton(LanguageManager.get("dev.spawn_bombs", "💣 Спавн 3 Бомб на Поле 3-в-Ряд"), Color(0xFFFF9800)) {
                            vm.spawnSuperTiles(SpecialEffect.BOMB)
                            onDismiss()
                        }
                    }
                    item {
                        DevCheatButton(LanguageManager.get("dev.spawn_line", "⚡ Спавн 3 Линейных Котов на Поле"), Color(0xFF00B0FF)) {
                            vm.spawnSuperTiles(SpecialEffect.LINE_H)
                            onDismiss()
                        }
                    }
                    item {
                        DevCheatButton(LanguageManager.get("dev.spawn_rainbow", "⚡ Спавн 3 Электро Котов на Поле"), Color(0xFFE91E63)) {
                            vm.spawnSuperTiles(SpecialEffect.ELECTRO)
                            onDismiss()
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }

                // Section 3: Cat Needs AI Diagnostics
                item {
                    Text(LanguageManager.get("dev.ai_header", "🥣 ИИ КОТИКОВ И ТЕСТЫ НУЖД:"), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD700))
                }

                item {
                    DevCheatButton(LanguageManager.get("dev.hunger_10", "🥣 Сбросить сытость до 10% (Тест голода и мыслей)"), Color(0xFFFF7043)) {
                        ShelterRepository.cats.value.forEach { cat ->
                            ShelterRepository.feedCat(cat.id) // update trigger
                        }
                    }
                }
                item {
                    DevCheatButton(LanguageManager.get("dev.needs_100", "😊 Восстановить все нужды на 100%"), Color(0xFF4CAF50)) {
                        ShelterRepository.cats.value.forEach { cat ->
                            ShelterRepository.petCat(cat.id)
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }

                // Section 4: Resources & Lives
                item {
                    Text(LanguageManager.get("dev.res_header", "❤️ РЕСУРСЫ И ЭНЕРГИЯ:"), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD700))
                }

                item {
                    DevCheatButton(LanguageManager.get("dev.hearts", "❤️ Восстановить Сердца (5/5)"), Color(0xFFEC407A)) {
                        LivesManager.refillLives()
                    }
                }

                item {
                    DevCheatButton(LanguageManager.get("dev.coins", "🪙 +5,000 Монет & 💎 +500 Кристаллов"), Color(0xFFFFB300)) {
                        ShelterRepository.addCoins(5000)
                    }
                }

                item {
                    DevCheatButton(LanguageManager.get("dev.stars", "⭐ +100 Звёзд Приюта"), Color(0xFF7E57C2)) {
                        ShelterRepository.addStars(100)
                    }
                }

                item {
                    DevCheatButton(LanguageManager.get("dev.boosters", "🎒 +10 Всех Бустеров"), Color(0xFF4CAF50)) {
                        UserPreferences.addBoosterCount("paw", 10)
                        UserPreferences.addBoosterCount("scissors", 10)
                        UserPreferences.addBoosterCount("tuna", 10)
                        UserPreferences.addBoosterCount("catnip", 10)
                    }
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }

                // Section 5: Unlocks & System Reset
                item {
                    Text(LanguageManager.get("dev.unlock_header", "🔑 РАЗБЛОКИРОВКА И ПРОГРЕСС:"), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD700))
                }

                item {
                    DevCheatButton(LanguageManager.get("dev.next_level", "▶️ Пройти +1 Уровень (Карта)"), Color(0xFF9C27B0)) {
                        val currentLvl = UserPreferences.getUnlockedLevel()
                        val nextLvl = currentLvl + 1
                        UserPreferences.saveLevelCompleted(nextLvl, 3, 5000)
                        val rescued = ShelterRepository.checkRescuedCats(nextLvl)
                        if (rescued != null) {
                            singleRescuedCatForModal = rescued
                        }
                    }
                }

                item {
                    DevCheatButton(LanguageManager.get("dev.open_rooms", "🔑 Открыть Все 6 Комнат Приюта"), Color(0xFF0288D1)) {
                        UserPreferences.saveLevelCompleted(40, 3, 9999)
                        ShelterRepository.ROOMS.forEach { room ->
                            ShelterRepository.addStars(room.costStars)
                            ShelterRepository.unlockRoom(room.id)
                        }
                    }
                }

                item {
                    DevCheatButton(LanguageManager.get("dev.open_levels", "⏩ Открыть 40 Уровней на Карте"), Color(0xFF8E24AA)) {
                        UserPreferences.saveLevelCompleted(40, 3, 9999)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            GlowButton(
                label = LanguageManager.get("dev.close", "ЗАКРЫТЬ МЕНЮ РАЗРАБОТЧИКА ✕"),
                color = Color.Gray,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                onClick = onDismiss
            )
        }

        // Single Cat Rescued Celebration Popup!
        singleRescuedCatForModal?.let { cat ->
            CatRescueDialog(
                cat = cat,
                onDismiss = { singleRescuedCatForModal = null }
            )
        }
    }
}

@Composable
private fun DevCheatButton(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.25f))
            .border(1.5.dp, color, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
