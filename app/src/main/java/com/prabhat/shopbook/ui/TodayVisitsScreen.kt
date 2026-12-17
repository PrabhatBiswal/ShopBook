package com.prabhat.shopbook.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyColumn(Modifier.weight(1f).padding(horizontal = 6.dp)) {
            item { TodayHeader(day) }
            if (day != null && visits.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No visits yet today", style = type.titleMedium)
                    Text("Log your first visit, even offline.", color = colors.onSurfaceVariant, style = type.bodyMedium)
                }
            }
            items(visits, key = { it.id }) { VisitCard(it, retry) }
        }
        DemoControl(failures, simulate)
        PrimaryAction("Log visit", icon = R.drawable.ic_plus, click = log)
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun TodayHeader(day: VisitsViewModel.Day?) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val date = SimpleDateFormat("EEE, d MMM", LocalConfiguration.current.locales[0])
        .format(Date(day?.start ?: System.currentTimeMillis()))
    val count = when (val size = day?.visits?.size) {
        null -> "…"
        1 -> "1 visit"
        else -> "$size visits"
    }
    Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.padding(bottom = 16.dp).widthIn(max = 230.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.size(30.dp).background(colorResource(R.color.launcher_blue), RoundedCornerShape(8.dp))) {
                    Icon(
                        painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().scale(1.55f),
                        tint = Color.White
                    )
                }
                Text("ShopBook", color = colors.primary, style = type.titleMedium)
            }
            Spacer(Modifier.height(18.dp))
            Text("Today’s visits", style = type.headlineLarge)
            Spacer(Modifier.height(6.dp))
            Text("$date  ·  $count", style = type.bodyMedium)
        }
        ShopIllustration(Modifier.weight(1f).heightIn(max = 124.dp).aspectRatio(1.59f))
    }
    FlowRow(Modifier.fillMaxWidth().padding(vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (status in listOf(SyncStatus.SYNCED, SyncStatus.PENDING, SyncStatus.FAILED)) {
            SyncLabel(status, day?.visits.orEmpty().count { it.syncStatus == status })
        }
    }
    HorizontalDivider()
}

@Composable
private fun DemoControl(enabled: Boolean, simulate: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().toggleable(enabled, role = Role.Switch, onValueChange = simulate)
        .padding(horizontal = 10.dp).heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Simulate upload failures", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(enabled, null, colors = SwitchDefaults.colors(
            uncheckedThumbColor = colors.surface,
            uncheckedTrackColor = colors.onSurfaceVariant,
            uncheckedBorderColor = colors.onSurfaceVariant,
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
