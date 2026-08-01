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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.catsmatch_3meowquest.audio.VibrationManager
import com.example.catsmatch_3meowquest.data.AppLanguage
import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.theme.BackgroundSurface
import com.example.catsmatch_3meowquest.theme.GlassTint
import com.example.catsmatch_3meowquest.theme.NeonBlue
import com.example.catsmatch_3meowquest.theme.NeonPurple
import com.example.catsmatch_3meowquest.theme.TextPrimary

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val sfxEnabled by SoundManager.sfxEnabled.collectAsState()
    val vibrationEnabled by VibrationManager.vibrationEnabled.collectAsState()
    val musicEnabled by com.example.catsmatch_3meowquest.audio.MusicManager.musicEnabled.collectAsState()
    val currentLang by LanguageManager.currentLanguage.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        SceneBackground(Location.AURORA_PEAKS, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeAreaPadding()
                .padding(start = 16.dp, end = 16.dp, top = 36.dp, bottom = 16.dp),
        ) {
            // Prominent 🏠 МЕНЮ Button Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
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
                            text = LanguageManager.get("main_menu").replace("🏠 ", ""),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White,
                        )
                    }
                }

                Text(
                    text = LanguageManager.get("settings"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        brush = Brush.linearGradient(listOf(NeonBlue, NeonPurple)),
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Settings Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BackgroundSurface.copy(alpha = 0.9f))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Background Music Toggle
                SettingsToggle(LanguageManager.get("music_setting"), musicEnabled) {
                    com.example.catsmatch_3meowquest.audio.MusicManager.setEnabled(it)
                }

                // Sound Effects Toggle
                SettingsToggle(LanguageManager.get("sound_effects"), sfxEnabled) {
                    SoundManager.setEnabled(it)
                    if (it) SoundManager.play("click")
                }

                // Vibration Toggle
                SettingsToggle(LanguageManager.get("vibration"), vibrationEnabled) {
                    VibrationManager.setEnabled(it)
                    if (it) VibrationManager.vibrateClick()
                }

                // Language Selector
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = LanguageManager.get("language"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppLanguage.values().forEach { lang ->
                            val isSelected = currentLang == lang
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected)
                                            Brush.horizontalGradient(listOf(Color(0xFF9C27B0), Color(0xFFE91E63)))
                                        else
                                            Brush.horizontalGradient(listOf(Color(0x33FFFFFF), Color(0x22FFFFFF)))
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Color(0xFFFFD700) else Color(0x33FFFFFF),
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable {
                                        LanguageManager.setLanguage(lang)
                                        SoundManager.play("click")
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${lang.flag} ${lang.displayName}",
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // DEVELOPER MODE BUTTON IN SETTINGS
            var showDevCheatModal by remember { androidx.compose.runtime.mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF00E676))
                    .border(2.dp, Color.White, RoundedCornerShape(18.dp))
                    .clickable { showDevCheatModal = true }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("⚙️", fontSize = 18.sp)
                    Text(LanguageManager.get("settings.dev_mode", "РЕЖИМ РАЗРАБОТЧИКА (ЧИТЫ И ТЕСТЫ)"), fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.Black)
                }
            }

            if (showDevCheatModal) {
                com.example.catsmatch_3meowquest.ui.components.DevCheatDialog(
                    onDismiss = { showDevCheatModal = false }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BackgroundSurface.copy(alpha = 0.85f))
                    .padding(18.dp),
            ) {
                Text("App Version: 1.0 (Dev Mode Enabled)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Made with 🐾 love for testing", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
        }
    }
}

@Composable
private fun SettingsToggle(label: String, enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor       = NeonPurple,
                checkedTrackColor       = NeonPurple.copy(alpha = 0.4f),
                uncheckedThumbColor     = TextPrimary.copy(alpha = 0.5f),
                uncheckedTrackColor     = GlassTint,
            ),
        )
    }
}
