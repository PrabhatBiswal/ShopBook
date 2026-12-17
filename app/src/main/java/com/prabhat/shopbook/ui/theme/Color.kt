package com.prabhat.shopbook.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.prabhat.shopbook.data.SyncStatus

internal val Light = lightColorScheme(
    background = Color(0xFFF3F5F8), surface = Color.White,
    outline = Color(0xFFDDE2EA), outlineVariant = Color(0xFFDDE2EA),
    onSurface = Color(0xFF0F1720), onBackground = Color(0xFF0F1720),
    onSurfaceVariant = Color(0xFF56606E), surfaceContainerHighest = Color(0xFFDDE2EA),
    primary = Color(0xFF1D4ED8), onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EEFF), onPrimaryContainer = Color(0xFF1A44C2),
    inverseSurface = Color(0xFF161B23), inverseOnSurface = Color(0xFFEEF2F7)
)

internal val Dark = darkColorScheme(
    background = Color(0xFF0D1117), surface = Color(0xFF161B23),
    outline = Color(0xFF2A313C), outlineVariant = Color(0xFF2A313C),
    onSurface = Color(0xFFEEF2F7), onBackground = Color(0xFFEEF2F7),
    onSurfaceVariant = Color(0xFFA4AFBD), surfaceContainerHighest = Color(0xFF2A313C),
    primary = Color(0xFFA9BEFF), onPrimary = Color(0xFF0B1533),
    primaryContainer = Color(0xFF1B2647), onPrimaryContainer = Color(0xFFB7C8FF),
    inverseSurface = Color(0xFFEEF2F7), inverseOnSurface = Color(0xFF161B23)
)

internal data class StatusColors(val text: Color, val tint: Color)

internal val lightStatuses = mapOf(
    SyncStatus.SYNCED to StatusColors(Color(0xFF0A6B3B), Color(0xFFDFF5E8)),
    SyncStatus.PENDING to StatusColors(Color(0xFF7F4C00), Color(0xFFFFF0D2)),
    SyncStatus.FAILED to StatusColors(Color(0xFFA8231C), Color(0xFFFDE8E6))
)
internal val darkStatuses = mapOf(
    SyncStatus.SYNCED to StatusColors(Color(0xFF7BE0A6), Color(0xFF10301F)),
    SyncStatus.PENDING to StatusColors(Color(0xFFFFCB70), Color(0xFF3A2A0A)),
    SyncStatus.FAILED to StatusColors(Color(0xFFFFA199), Color(0xFF3C1613))
)
internal val LocalStatusColors = staticCompositionLocalOf { lightStatuses }
