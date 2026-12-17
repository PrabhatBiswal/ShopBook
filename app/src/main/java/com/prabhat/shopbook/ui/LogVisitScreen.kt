package com.prabhat.shopbook.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prabhat.shopbook.R
import com.prabhat.shopbook.ui.theme.ShopBookTheme

private val outcomes = listOf("Order placed", "No order", "Shop closed", "Follow-up required")

@Composable
fun LogVisitScreen(model: VisitsViewModel) {
    LogForm(model.saving, model.error, { model.editing = false }, model::save)
}

@Composable
private fun LogForm(
    saving: Boolean, error: String?, back: () -> Unit, save: (String, String, String) -> Unit,
    initialName: String = "", initialOutcome: String = ""
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var outcome by rememberSaveable { mutableStateOf(initialOutcome) }
    var note by rememberSaveable { mutableStateOf("") }
    val enabled = !saving
    val colors = MaterialTheme.colorScheme
    val fields = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = colors.surface, focusedContainerColor = colors.surface,
        unfocusedBorderColor = colors.onSurfaceVariant, disabledTextColor = colors.onSurface,
        disabledLabelColor = colors.onSurfaceVariant
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(back, Modifier.size(48.dp), enabled = enabled) {
                Icon(painterResource(R.drawable.ic_back), "Today’s visits")
            }
            Text("Log visit", style = MaterialTheme.typography.headlineLarge)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), enabled = enabled,
                label = { Text("Shop name *") }, singleLine = true,
                shape = RoundedCornerShape(12.dp), colors = fields)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Outcome *", style = MaterialTheme.typography.labelLarge)
                outcomes.chunked(2).forEach { pair ->
                    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { option ->
                            OutcomeTile(option, outcome == option, enabled, Modifier.weight(1f).fillMaxHeight()) {
                                outcome = option
                            }
                        }
                    }
                }
            }
            OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), enabled = enabled,
                label = { Text("Note (optional)") }, minLines = 3,
                shape = RoundedCornerShape(12.dp), colors = fields)
            Surface(shape = RoundedCornerShape(12.dp), color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(R.drawable.ic_phone), null, Modifier.size(20.dp))
                    Text("Visits save on this device, even when you’re offline. They sync when you’re online.",
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        error?.let { Text(it, color = colors.error, style = MaterialTheme.typography.bodyMedium) }
        PrimaryAction(if (enabled) "Save visit" else "Saving…", enabled) { save(name, outcome, note) }
    }
}

@Preview(name = "Blank light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Blank dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BlankFormPreview() = PreviewForm("", "")

@Preview(name = "Selected light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Selected dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SelectedFormPreview() = PreviewForm("Sharma Store", outcomes.first())

@Composable
private fun PreviewForm(name: String, outcome: String) {
    ShopBookTheme {
        Surface(modifier = Modifier.safeDrawingPadding(), color = MaterialTheme.colorScheme.background) {
            LogForm(false, null, {}, { _, _, _ -> }, name, outcome)
        }
    }
}
