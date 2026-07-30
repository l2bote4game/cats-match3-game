package com.example.catsmatch_3meowquest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared solid, non-transparent 3D styled button used across screens.
 * High visibility, crisp text on 100% opaque vibrant background.
 */
@Composable
fun GlowButton(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        color,
                        color.copy(red = color.red * 0.75f, green = color.green * 0.75f, blue = color.blue * 0.75f)
                    )
                )
            )
            .border(
                width = 2.5.dp,
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.8f), color.copy(alpha = 0.5f))),
                shape = RoundedCornerShape(20.dp),
            ),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor   = Color.White,
        ),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Text(
            text       = label,
            style      = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                fontSize   = 15.sp,
            ),
            maxLines   = 1,
            softWrap   = false,
            overflow   = TextOverflow.Ellipsis,
            color      = Color.White,
        )
    }
}
