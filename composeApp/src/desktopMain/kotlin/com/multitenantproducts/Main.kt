package com.multitenantproducts

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.multitenantproducts.di.appModules
import org.koin.core.context.startKoin

/**
 * Main entry point for the application
 */
fun main() = application {
    // Initialize Koin
    startKoin {
        modules(appModules)
    }
    
    Window(
        onCloseRequest = ::exitApplication,
        title = "Multitenant Products",
        state = rememberWindowState(width = 900.dp, height = 700.dp)
    ) {
        App()
    }
}