package com.prabhat.shopbook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun ShopBookTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalStatusColors provides if (darkTheme) darkStatuses else lightStatuses) {
        MaterialTheme(
            colorScheme = if (darkTheme) Dark else Light,
            typography = Typography,
            content = content
        )
    }
}
