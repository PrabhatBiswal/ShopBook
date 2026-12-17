package com.prabhat.shopbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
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
                LifecycleEventEffect(Lifecycle.Event.ON_START) { model.reconcile() }
                LaunchedEffect(model) {
                    for (notice in model.messages) {
                        val result = host.showSnackbar(
                            notice.text,
                            actionLabel = if (notice.canRetry) "Retry" else null,
                            duration = if (notice.canRetry) SnackbarDuration.Long else SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) model.retry()
                    }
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
