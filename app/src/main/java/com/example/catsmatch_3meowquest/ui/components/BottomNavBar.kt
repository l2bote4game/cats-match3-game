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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.Screen
import com.example.catsmatch_3meowquest.ui.safeBottomPadding

data class NavItem(
    val title: String,
    val icon: String,
    val color: Color,
    val screen: Screen,
)

@Composable
fun BottomNavBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    onOpenShop: (() -> Unit)? = null,
) {
    // The map is the thing players open constantly, so it takes the centre seat.
    // The shelter is still being built, so it moves aside and says so.
    val items = listOf(
        NavItem(LanguageManager.get("nav.shop", "Магазин"), "🛍️", Color(0xFF009688), Screen.Town),
        NavItem(LanguageManager.get("nav.cats", "Котики"), "🐾", Color(0xFFE91E63), Screen.Gallery),
        NavItem(LanguageManager.get("nav.map", "Карта"), "🗺️", Color(0xFF1976D2), Screen.Map),
        NavItem(LanguageManager.get("nav.shelter_soon", "Приют (скоро)"), "🏠", Color(0xFF9E9E9E), Screen.Shelter),
        NavItem(LanguageManager.get("nav.settings", "Настройки"), "⚙️", Color(0xFF8E24AA), Screen.Settings),
    )

    // Outer translucent cream bar container.
    // The safe-area padding lives here rather than on each screen, so the bar clears
    // the system navigation (gesture pill or three buttons) everywhere it is used.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .safeBottomPadding()
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .height(68.dp)
            .shadow(6.dp, RoundedCornerShape(34.dp))
            .clip(RoundedCornerShape(34.dp))
            .background(Color(0xFFFAF6F0).copy(alpha = 0.96f))
            .border(1.5.dp, Color(0xFFEEE4D8), RoundedCornerShape(34.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = when (item.screen) {
                    is Screen.Shelter -> currentScreen is Screen.Shelter
                    is Screen.Town -> currentScreen is Screen.Town
                    is Screen.Gallery -> currentScreen is Screen.Gallery
                    is Screen.Map -> currentScreen is Screen.Map
                    is Screen.Settings -> currentScreen is Screen.Settings
                    else -> currentScreen::class == item.screen::class
                }

                if (isSelected) {
                    // 🌟 SELECTED ACTIVE TAB: Prominent Golden-Orange Pill with Black Outline (Matching image exactly!)
                    Box(
                        modifier = Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFB300), Color(0xFFFF8F00))
                                )
                            )
                            .border(2.5.dp, Color(0xFF000000), RoundedCornerShape(20.dp))
                            .clickable {
                                if (item.title == LanguageManager.get("nav.shop", "Магазин") && onOpenShop != null) {
                                    onOpenShop()
                                } else {
                                    onNavigate(item.screen)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = item.icon,
                                fontSize = 17.sp
                            )
                            Text(
                                text = item.title,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    // ⚪ INACTIVE TAB: Soft rounded white pill with specific icon/label color
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFFFF3E0), RoundedCornerShape(18.dp))
                            .clickable {
                                if (item.title == LanguageManager.get("nav.shop", "Магазин") && onOpenShop != null) {
                                    onOpenShop()
                                } else {
                                    onNavigate(item.screen)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = item.icon,
                                fontSize = 15.sp
                            )
                            Text(
                                text = item.title,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = item.color
                            )
                        }
                    }
                }
            }
        }
    }
}
