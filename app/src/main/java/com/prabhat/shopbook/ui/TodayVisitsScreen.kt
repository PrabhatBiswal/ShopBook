package com.prabhat.shopbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.*
import com.prabhat.shopbook.data.*
import java.text.*
import java.util.*

private val labels = mapOf(
    SyncStatus.PENDING to "◷  Pending",
    SyncStatus.SYNCED to "✓  Synced",
    SyncStatus.FAILED to "⚠  Failed"
)

@Composable
fun TodayVisitsScreen(day: VisitsViewModel.Day?, model: VisitsViewModel) {
    val visits = day?.visits.orEmpty()
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 18.dp)) {
            item {
                Text("ShopBook", color = MaterialTheme.colorScheme.primary, fontWeight = Bold, fontSize = 22.sp)
                Spacer(Modifier.height(20.dp))
                Surface(shape = RoundedCornerShape(22.dp), color = Color(0xFF103F38), contentColor = Color.White) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text(SimpleDateFormat("EEEE, d MMMM", androidx.compose.ui.platform.LocalConfiguration.current.locales[0]).format(Date(day?.start ?: System.currentTimeMillis())),
                            color = Color(0xFFC7E5DA))
                        Text("Today’s visits", fontSize = 26.sp, fontWeight = Bold)
                        Text(day?.let { visits.size.toString() } ?: "…", fontSize = 44.sp, lineHeight = 56.sp, fontWeight = Bold)
                        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = .22f))
                        Row {
                            labels.forEach { (status, label) ->
                                Column(Modifier.weight(1f)) {
                                    Text(visits.count { it.syncStatus == status }.toString(), fontWeight = Bold, fontSize = 20.sp)
                                    Text(label, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Simulate upload failures", fontWeight = Bold)
                        Text("Demo only · Visits still save locally", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(model.failures, model::simulate)
                }
            }
            if (day != null && visits.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No visits yet today", fontWeight = Bold, fontSize = 20.sp)
                    Text("Log your first visit, even offline.")
                }
            }
            items(visits, key = { it.id }) { VisitCard(it, model::retry) }
        }
        Button({ model.error = null; model.editing = true },
            Modifier.fillMaxWidth().padding(vertical = 12.dp).heightIn(min = 54.dp)) {
            Text("＋  Log visit", fontSize = 17.sp, fontWeight = Bold)
        }
    }
}

@Composable
private fun VisitCard(visit: Visit, retry: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row {
                Text(visit.shopName, Modifier.weight(1f), fontWeight = Bold, fontSize = 19.sp)
                Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(visit.timestamp)), fontSize = 13.sp)
            }
            Text(visit.outcome)
            if (visit.note.isNotEmpty()) Text(visit.note, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val tint = when (visit.syncStatus) {
                SyncStatus.PENDING -> Color(0xFF875100)
                SyncStatus.SYNCED -> Color(0xFF006453)
                SyncStatus.FAILED -> Color(0xFFAE2820)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = tint.copy(alpha = .09f), shape = RoundedCornerShape(20.dp)) {
                    Text(labels.getValue(visit.syncStatus), Modifier.padding(10.dp, 5.dp), tint, fontWeight = Bold, fontSize = 13.sp)
                }
                if (visit.syncStatus == SyncStatus.FAILED) {
                    Spacer(Modifier.weight(1f))
                    TextButton(retry) { Text("Retry") }
                }
            }
        }
    }
}
