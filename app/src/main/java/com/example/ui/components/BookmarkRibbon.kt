package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.UiSansFamily

/**
 * Translucent monochrome smoked-glass bookmark tab docked at the top-right corner of each unit card.
 */
@Composable
fun BookmarkRibbon(
    topText: String,
    bottomText: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    width: Dp = 54.dp,
    height: Dp = 96.dp
) {
    val shape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 28.dp,
        bottomEnd = 0.dp,
        bottomStart = 20.dp
    )
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.88f),
                        accentColor.copy(alpha = 0.68f)
                    )
                )
            )
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((-4).dp)
        ) {
            Text(
                text = topText.uppercase(),
                fontFamily = UiSansFamily,
                fontWeight = FontWeight.Light,
                fontSize = 24.sp,
                lineHeight = 26.sp,
                letterSpacing = 1.sp,
                color = Color.White.copy(alpha = 0.82f),
                textAlign = TextAlign.Center
            )
            Text(
                text = bottomText,
                fontFamily = UiSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
                lineHeight = 28.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
