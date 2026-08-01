package com.example.catsmatch_3meowquest.ui.screens

import com.example.catsmatch_3meowquest.ui.safeAreaPadding

import com.example.catsmatch_3meowquest.data.LanguageManager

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.engine.model.TileType
import com.example.catsmatch_3meowquest.theme.BackgroundDeep
import com.example.catsmatch_3meowquest.theme.BackgroundSurface
import com.example.catsmatch_3meowquest.theme.GlassTint
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonPurple
import com.example.catsmatch_3meowquest.theme.TextPrimary

private data class CatCard(
    val emoji: String,
    val name: String,
    val description: String,
    val funFact: String,
    val type: TileType,
    val unlocked: Boolean = true,
)

private val allCats = listOf(
    CatCard("🐱", LanguageManager.get("gal.ginger", "Рыжий"),     LanguageManager.get("gal.ginger_trait", "Позитивный и энергичный!"), LanguageManager.get("gal.ginger_fact", "Рыжие коты приносят радость и богатство."), TileType.GINGER),
    CatCard("🤍", LanguageManager.get("gal.white", "Белый"),     LanguageManager.get("gal.white_trait", "Игривый и хитрый!"),       LanguageManager.get("gal.white_fact", "Белые коты обожают подмигивать."), TileType.WHITE),
    CatCard("🖤", LanguageManager.get("gal.black", "Чёрный"),    LanguageManager.get("gal.black_trait", "Хитрый и загадочный!"),     LanguageManager.get("gal.black_fact", "Чёрные коты — символ удачи!"), TileType.BLACK),
    CatCard("🩶", LanguageManager.get("gal.grey", "Серый"),     LanguageManager.get("gal.grey_trait", "Любопытный и удивлённый!"),LanguageManager.get("gal.grey_fact", "Любит исследовать коробки."), TileType.GRAY),
    CatCard("🐯", LanguageManager.get("gal.tabby", "Полосатый"), LanguageManager.get("gal.tabby_trait", "Весёлый и озорной!"),      LanguageManager.get("gal.tabby_fact", "Маленький домашний тигрёнок."), TileType.TABBY),
)

@Composable
fun GalleryScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
            .safeAreaPadding()
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("⬅", style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary, modifier = Modifier.clickable(onClick = onBack))
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "🐱 Cat Gallery",
                style = MaterialTheme.typography.headlineLarge.copy(
                    brush = Brush.linearGradient(listOf(NeonPurple, NeonGold))
                ),
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(allCats) { cat ->
                CatCardView(cat)
            }
        }
    }
}

@Composable
private fun CatCardView(cat: CatCard) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(BackgroundSurface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = catDrawableRes(cat.type)),
            contentDescription = cat.name,
            modifier = Modifier.size(64.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(cat.name, style = MaterialTheme.typography.titleLarge, color = NeonGold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(cat.description, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(GlassTint)
                .padding(8.dp),
        ) {
            Text(
                "💡 ${cat.funFact}",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
            )
        }
    }
}

private fun catDrawableRes(type: TileType): Int = when (type) {
    TileType.GINGER -> com.example.catsmatch_3meowquest.R.drawable.cat_ginger
    TileType.WHITE  -> com.example.catsmatch_3meowquest.R.drawable.cat_white
    TileType.BLACK  -> com.example.catsmatch_3meowquest.R.drawable.cat_black
    TileType.GRAY   -> com.example.catsmatch_3meowquest.R.drawable.cat_gray
    TileType.TABBY  -> com.example.catsmatch_3meowquest.R.drawable.cat_tabby
}
