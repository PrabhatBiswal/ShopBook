package com.prabhat.shopbook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prabhat.shopbook.R
import com.prabhat.shopbook.data.SyncStatus
import com.prabhat.shopbook.ui.theme.LocalStatusColors

@Composable
internal fun ShopIllustration(modifier: Modifier) {
    Icon(painterResource(R.drawable.shopfronts), contentDescription = null,
        modifier = modifier, tint = MaterialTheme.colorScheme.primary.copy(alpha = .8f))
}

@Composable
internal fun SyncLabel(status: SyncStatus, count: Int? = null) {
    val (icon, label) = when (status) {
        SyncStatus.SYNCED -> R.drawable.ic_check to "Synced"
        SyncStatus.PENDING -> R.drawable.ic_clock to "Pending"
        SyncStatus.FAILED -> R.drawable.ic_alert to "Failed"
    }
    val tint = LocalStatusColors.current.getValue(status).text
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (count == null) {
            Icon(painterResource(icon), null, Modifier.size(18.dp), tint = tint)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        } else {
            Box(Modifier.size(10.dp).background(tint, RoundedCornerShape(50)))
            Text("$count $label", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun PrimaryAction(label: String, enabled: Boolean = true, icon: Int? = null, click: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Button(click, Modifier.fillMaxWidth().padding(vertical = 12.dp).heightIn(min = 56.dp),
        enabled = enabled, shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(disabledContainerColor = colors.primaryContainer,
            disabledContentColor = colors.onPrimaryContainer)) {
        if (icon != null) {
            Icon(painterResource(icon), null, Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
internal fun OutcomeTile(label: String, selected: Boolean, enabled: Boolean, modifier: Modifier, click: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(selected = selected, onClick = click, enabled = enabled,
        modifier = modifier.heightIn(min = 60.dp), shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.primaryContainer else colors.surface,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = if (selected) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, colors.outline)) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center) {
            if (selected) {
                Icon(painterResource(R.drawable.ic_tick), null, Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(label, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
    }
}
