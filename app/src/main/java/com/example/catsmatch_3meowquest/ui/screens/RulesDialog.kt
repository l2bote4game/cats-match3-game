package com.example.catsmatch_3meowquest.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.theme.BackgroundSurface
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonPink
import com.example.catsmatch_3meowquest.theme.TextPrimary
import com.example.catsmatch_3meowquest.ui.components.GlowButton

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .background(BackgroundSurface)
                .border(2.5.dp, Brush.verticalGradient(listOf(NeonGold, NeonPink)), RoundedCornerShape(24.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = LanguageManager.get("rules_title"),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Black),
                color = NeonGold,
            )

            // Rule 1: How to play
            RuleSectionTitle(LanguageManager.get("rules_how_to_play_title"))
            Text(
                text = LanguageManager.get("rules_how_to_play_body"),
                color = TextPrimary,
                fontSize = 13.sp,
            )

            // Rule 2: 5 Cats
            RuleSectionTitle(LanguageManager.get("rules_cats_title"))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                CatRuleItem(R.drawable.cat_ginger, LanguageManager.get("cat_ginger_name"))
                CatRuleItem(R.drawable.cat_white,  LanguageManager.get("cat_white_name"))
                CatRuleItem(R.drawable.cat_black,  LanguageManager.get("cat_black_name"))
                CatRuleItem(R.drawable.cat_gray,   LanguageManager.get("cat_gray_name"))
                CatRuleItem(R.drawable.cat_tabby,  LanguageManager.get("cat_tabby_name"))
            }

            // Rule 3: Boosters
            RuleSectionTitle(LanguageManager.get("rules_boosters_title"))
            Text(
                text = LanguageManager.get("rules_boosters_body"),
                color = TextPrimary,
                fontSize = 13.sp,
            )

            // Rule 4: Obstacles
            RuleSectionTitle(LanguageManager.get("rules_obstacles_title"))
            Text(
                text = LanguageManager.get("rules_obstacles_body"),
                color = TextPrimary,
                fontSize = 13.sp,
            )

            Spacer(modifier = Modifier.height(6.dp))

            GlowButton(
                label = "ОК",
                color = NeonGold,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                onClick = onDismiss,
            )
        }
    }
}

@Composable
private fun RuleSectionTitle(title: String) {
    Text(
        text = title,
        color = NeonPink,
        fontSize = 14.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CatRuleItem(iconRes: Int, name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = name,
            modifier = Modifier.size(36.dp),
        )
        Text(text = name, fontSize = 10.sp, color = TextPrimary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    }
}
