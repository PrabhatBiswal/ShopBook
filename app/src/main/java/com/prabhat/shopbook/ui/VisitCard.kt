package com.prabhat.shopbook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prabhat.shopbook.data.SyncStatus
import com.prabhat.shopbook.data.Visit
import java.text.DateFormat
import java.util.Date

@Composable
internal fun VisitCard(visit: Visit, retry: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, colors.outline)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(visit.shopName, Modifier.weight(1f), style = type.titleMedium)
                Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(visit.timestamp)),
                    color = colors.onSurfaceVariant, style = type.bodyMedium)
            }
            Spacer(Modifier.height(4.dp))
            Text(visit.outcome, style = type.bodyMedium)
            if (visit.note.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(visit.note, style = type.bodyMedium, color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            StatusBadge(visit.syncStatus)
            if (visit.syncStatus == SyncStatus.FAILED) {
                HorizontalDivider(Modifier.padding(top = 14.dp, bottom = 10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Upload failed. Saved locally.", Modifier.weight(1f),
                        color = colors.onSurfaceVariant, style = type.bodyMedium)
                    OutlinedButton(retry, Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.primary)) { Text("Retry", color = colors.primary) }
                }
            }
        }
    }
}
