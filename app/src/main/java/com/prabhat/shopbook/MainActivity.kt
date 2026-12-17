package com.prabhat.shopbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prabhat.shopbook.ui.*
import com.prabhat.shopbook.ui.theme.ShopBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopBookTheme {
                val model = viewModel { VisitsViewModel(application as ShopBookApplication) }
                val host = remember { SnackbarHostState() }
                LaunchedEffect(model) {
                    for (message in model.messages) host.showSnackbar(message)
                }
                Scaffold(snackbarHost = { SnackbarHost(host) }) { inset ->
                    Box(Modifier.fillMaxSize().padding(inset).consumeWindowInsets(inset).imePadding()) {
                        if (model.editing) {
                            BackHandler { if (!model.saving) model.editing = false }
                            LogVisitScreen(model)
                        } else {
                            val day by model.today.collectAsStateWithLifecycle(null)
                            TodayVisitsScreen(day, model)
                        }
                    }
                }
            }
        }
    }
}
