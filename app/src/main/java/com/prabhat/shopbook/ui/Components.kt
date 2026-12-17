package com.prabhat.shopbook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.prabhat.shopbook.R
import com.prabhat.shopbook.data.SyncStatus
import com.prabhat.shopbook.ui.theme.LocalStatusColors

@Composable
internal fun StatusBadge(status: SyncStatus, modifier: Modifier = Modifier, count: Int? = null) {
    val colors = LocalStatusColors.current.getValue(status)
    val (icon, label) = when (status) {
        SyncStatus.SYNCED -> R.drawable.ic_check to "Synced"
        SyncStatus.PENDING -> R.drawable.ic_clock to "Pending"
        SyncStatus.FAILED -> R.drawable.ic_alert to "Failed"
    }
    Surface(modifier, shape = RoundedCornerShape(if (count == null) 24.dp else 14.dp),
        color = colors.tint, contentColor = colors.text) {
        if (count == null) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(painterResource(icon), null, Modifier.size(16.dp))
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        } else {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(painterResource(icon), null, Modifier.size(19.dp))
                    Text(count.toString(), style = MaterialTheme.typography.titleLarge)
                }
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
internal fun PrimaryAction(label: String, enabled: Boolean = true, icon: Int? = null, click: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Button(click, Modifier.fillMaxWidth().padding(vertical = 12.dp).heightIn(min = 56.dp),
        enabled = enabled, shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(disabledContainerColor = colors.primaryContainer,
            disabledContentColor = colors.onPrimaryContainer)) {
        if (icon != null) {
            Icon(painterResource(icon), null, Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(label)
    }
}

@Composable
internal fun OutcomeTile(label: String, selected: Boolean, enabled: Boolean, modifier: Modifier, click: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(selected = selected, onClick = click, enabled = enabled,
        modifier = modifier.heightIn(min = 72.dp), shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primaryContainer else colors.surface,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = if (selected) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, colors.outline)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                Icon(painterResource(R.drawable.ic_check), null, Modifier.size(20.dp))
            } else {
                RadioButton(false, onClick = null)
            }
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
