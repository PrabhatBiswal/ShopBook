package com.prabhat.shopbook.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun ShopBookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF006453),
            background = Color(0xFFF5F6F1),
            surface = Color.White,
            onBackground = Color(0xFF142D28),
            onSurface = Color(0xFF142D28),
            onSurfaceVariant = Color(0xFF50635C),
            outline = Color(0xFF748780)
        ),
        content = content
    )
}
