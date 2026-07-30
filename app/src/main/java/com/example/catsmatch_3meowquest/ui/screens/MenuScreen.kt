package com.example.catsmatch_3meowquest.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldDark
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldLight
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldMain
import com.example.catsmatch_3meowquest.theme.NeonBlue
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonPink
import com.example.catsmatch_3meowquest.theme.NeonPurple
import com.example.catsmatch_3meowquest.ui.components.GlowButton

@Composable
fun MenuScreen(
    onPlayClick: () -> Unit,
    onShelterClick: () -> Unit = {},
    onGalleryClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val currentLang by com.example.catsmatch_3meowquest.data.LanguageManager.currentLanguage.collectAsState()

    var showRulesDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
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
                            Color(0x880F0C1B),
                            Color(0xBB1B0D36),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xEE1E1B3A))
                    .border(
                        width = 3.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                BoardFrameGoldLight,
                                BoardFrameGoldMain,
                                BoardFrameGoldDark,
                            )
                        ),
                        shape = RoundedCornerShape(28.dp),
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "Game Logo",
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(2.dp, NeonGold, RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "🐾 CAT CRUSH",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                            brush = Brush.linearGradient(listOf(NeonGold, NeonPink)),
                        ),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = com.example.catsmatch_3meowquest.data.LanguageManager.get("subtitle"),
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonGold,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            GlowButton(
                label = com.example.catsmatch_3meowquest.data.LanguageManager.get("play"),
                color = NeonGold,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                onClick = onPlayClick,
            )

            Spacer(modifier = Modifier.height(12.dp))

            GlowButton(
                label = "🏡 Кошачий Приют",
                color = Color(0xFF4CAF50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                onClick = onShelterClick,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                GlowButton(
                    label = com.example.catsmatch_3meowquest.data.LanguageManager.get("rules_btn"),
                    color = NeonPink,
                    modifier = Modifier.weight(1f).height(50.dp),
                    onClick = { showRulesDialog = true },
                )
                GlowButton(
                    label = com.example.catsmatch_3meowquest.data.LanguageManager.get("settings_btn"),
                    color = NeonPurple,
                    modifier = Modifier.weight(1f).height(50.dp),
                    onClick = onSettingsClick,
                )
            }
        }

        if (showRulesDialog) {
            RulesDialog(onDismiss = { showRulesDialog = false })
        }
    }
}
