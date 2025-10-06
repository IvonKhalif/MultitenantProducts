package com.multitenantproducts

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.multitenantproducts.domain.model.Product
import com.multitenantproducts.ui.screen.ProductFormScreen
import com.multitenantproducts.ui.screen.ProductListScreen

/**
 * Main application composable with navigation
 */
@Composable
fun App() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.ProductList) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                Screen.ProductList -> {
                    ProductListScreen(
                        onAddProduct = {
                            selectedProduct = null
                            currentScreen = Screen.ProductForm
                        },
                        onEditProduct = { product ->
                            selectedProduct = product
                            currentScreen = Screen.ProductForm
                        }
                    )
                }
                
                Screen.ProductForm -> {
                    ProductFormScreen(
                        product = selectedProduct,
                        onBack = {
                            selectedProduct = null
                            currentScreen = Screen.ProductList
                        }
                    )
                }
            }
        }
    }
}

/**
 * Navigation screens
 */
sealed class Screen {
    object ProductList : Screen()
    object ProductForm : Screen()
}
