package com.prabhat.shopbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 4.dp, end = 4.dp, top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(visit.shopName, style = type.titleMedium)
                Text(visit.outcome, style = type.bodyLarge)
                if (visit.note.isNotEmpty()) {
                    Text(visit.note, color = colors.onSurfaceVariant, style = type.bodyMedium)
                }
            }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(visit.timestamp)), style = type.bodyMedium)
                SyncLabel(visit.syncStatus)
            }
        }
        if (visit.syncStatus == SyncStatus.FAILED) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(retry, Modifier.heightIn(min = 48.dp)) { Text("Retry") }
            }
        } else {
            Spacer(Modifier.height(16.dp))
        }
        HorizontalDivider()
    }
}
