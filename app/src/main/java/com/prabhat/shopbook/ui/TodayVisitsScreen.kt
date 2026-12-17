package com.prabhat.shopbook.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prabhat.shopbook.R
import com.prabhat.shopbook.data.SyncStatus
import com.prabhat.shopbook.data.Visit
import com.prabhat.shopbook.ui.theme.ShopBookTheme
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun TodayVisitsScreen(day: VisitsViewModel.Day?, model: VisitsViewModel) {
    TodayContent(day, model.failures, model::simulate, model::retry) {
        model.error = null
        model.editing = true
    }
}

@Composable
private fun TodayContent(
    day: VisitsViewModel.Day?, failures: Boolean,
    simulate: (Boolean) -> Unit, retry: () -> Unit, log: () -> Unit
) {
    val visits = day?.visits.orEmpty()
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 18.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(painterResource(R.drawable.ic_shop), null, Modifier.size(18.dp), tint = colors.primary)
                    Text("ShopBook", color = colors.primary, style = type.labelLarge)
                }
                Spacer(Modifier.height(10.dp))
                Text("Today’s visits", style = type.headlineLarge)
                val date = SimpleDateFormat("EEEE, d MMMM", LocalConfiguration.current.locales[0])
                    .format(Date(day?.start ?: System.currentTimeMillis()))
                Text(date, style = type.bodyMedium, color = colors.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                val count = when {
                    day == null -> "…"
                    visits.size == 1 -> "1 visit logged today"
                    else -> "${visits.size} visits logged today"
                }
                Text(count, style = type.labelLarge)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    for (status in listOf(SyncStatus.SYNCED, SyncStatus.PENDING, SyncStatus.FAILED)) {
                        StatusBadge(status, Modifier.weight(1f).fillMaxHeight(), visits.count { it.syncStatus == status })
                    }
                }
            }
            item { DemoControl(failures, simulate) }
            if (day != null && visits.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(painterResource(R.drawable.ic_shop), null, Modifier.size(36.dp), tint = colors.primary)
                    Spacer(Modifier.height(12.dp))
                    Text("No visits yet today", style = type.titleMedium)
                    Text("Log your first visit, even offline.", color = colors.onSurfaceVariant, style = type.bodyMedium)
                }
            }
            items(visits, key = { it.id }) { VisitCard(it, retry) }
        }
        PrimaryAction("Log visit", icon = R.drawable.ic_plus, click = log)
    }
}

@Composable
private fun DemoControl(enabled: Boolean, simulate: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(1.dp).drawBehind {
        val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
        drawRoundRect(colors.onSurfaceVariant.copy(alpha = .5f), cornerRadius = CornerRadius(14.dp.toPx()),
            style = Stroke(width = 1.dp.toPx(), pathEffect = dash))
    }.toggleable(enabled, role = Role.Switch, onValueChange = simulate).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f)) {
            Text("Demo control", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Text("Simulate upload failures", style = MaterialTheme.typography.labelLarge)
            Text("Demo only · Visits still save locally", style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant)
        }
        Switch(enabled, null, colors = SwitchDefaults.colors(
            uncheckedBorderColor = colors.onSurfaceVariant,
            uncheckedThumbColor = colors.onSurfaceVariant,
            uncheckedTrackColor = colors.surface,
            checkedThumbColor = colors.onPrimary,
            checkedTrackColor = colors.primary
        ))
    }
}

@Preview(name = "Visits light", heightDp = 1100, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Visits dark", heightDp = 1100, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VisitsPreview() {
    PreviewDay(listOf(
        Visit("Gupta Traders", "Follow-up required", syncStatus = SyncStatus.FAILED),
        Visit("Sharma Store", "Order placed", "Twelve additional units.", syncStatus = SyncStatus.SYNCED),
        Visit("City Market", "No order")
    ))
}

@Preview(name = "Empty light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Empty dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EmptyPreview() = PreviewDay(emptyList())

@Composable
private fun PreviewDay(visits: List<Visit>) {
    ShopBookTheme {
        Surface(modifier = Modifier.safeDrawingPadding(), color = MaterialTheme.colorScheme.background) {
            TodayContent(VisitsViewModel.Day(System.currentTimeMillis(), visits), false, {}, {}, {})
        }
    }
}
