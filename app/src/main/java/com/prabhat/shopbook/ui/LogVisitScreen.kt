package com.prabhat.shopbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable
fun LogVisitScreen(model: VisitsViewModel) {
    var name by rememberSaveable { mutableStateOf("") }
    var outcome by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    val enabled = !model.saving
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton({ model.editing = false }, enabled = enabled) { Text("←  Today’s visits") }
        Text("Log visit", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Visits save on this device, even when you’re offline.")
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), enabled = enabled,
            label = { Text("Shop name *") }, singleLine = true)
        Text("Outcome *", fontWeight = FontWeight.Bold)
        Surface(shape = MaterialTheme.shapes.large) {
            Column(Modifier.selectableGroup()) {
                for (option in listOf("Order placed", "No order", "Shop closed", "Follow-up required")) {
                    Row(Modifier.fillMaxWidth().selectable(outcome == option, enabled, Role.RadioButton) {
                        outcome = option
                    }.padding(horizontal = 16.dp).heightIn(min = 50.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(outcome == option, null)
                        Spacer(Modifier.width(12.dp))
                        Text(option)
                    }
                }
            }
        }
        OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), enabled = enabled,
            label = { Text("Note (optional)") }, minLines = 3)
        model.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button({ model.save(name, outcome, note) }, Modifier.fillMaxWidth().heightIn(min = 54.dp), enabled) {
            Text(if (enabled) "Save visit" else "Saving…", fontSize = 17.sp)
        }
    }
}
