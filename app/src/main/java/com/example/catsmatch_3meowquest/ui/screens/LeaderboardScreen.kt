package com.example.catsmatch_3meowquest.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.theme.BackgroundSurface
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonPink
import com.example.catsmatch_3meowquest.theme.TextPrimary

private val mockScores = listOf(
    "Рыжик" to 12500,
    "Черныш" to 9400,
    "Белый"  to 8200,
    "Пушок"  to 7100,
    "Серый"  to 5800,
    "Аноним" to 4300,
    "Кот"    to 3200,
    "Лапка"  to 2100,
    "Мурка"  to 1600,
    "Барсик" to 1200,
)

@Composable
fun LeaderboardScreen(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_cozy),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⬅", style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary, modifier = Modifier.clickable(onClick = onBack))
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    "🏆 Leaderboard",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        brush = Brush.linearGradient(listOf(NeonGold, NeonPink))
                    ),
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(mockScores) { index, (name, score) ->
                    LeaderboardRow(rank = index + 1, name = name, score = score)
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(rank: Int, name: String, score: Int) {
    val medalEmoji = when (rank) {
        1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> "  $rank."
    }
    val rowColor = when (rank) {
        1 -> NeonGold.copy(alpha = 0.25f)
        2 -> TextPrimary.copy(alpha = 0.15f)
        3 -> NeonPink.copy(alpha = 0.20f)
        else -> BackgroundSurface.copy(alpha = 0.85f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(rowColor)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = medalEmoji, fontSize = 22.sp)
        Text(
            text  = name,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        )
        Text(
            text  = score.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = NeonGold,
        )
    }
}
