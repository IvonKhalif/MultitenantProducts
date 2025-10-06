package com.multitenantproducts.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.multitenantproducts.domain.model.Product
import com.multitenantproducts.ui.component.viewmodel.ProductViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    product: Product? = null,
    onBack: () -> Unit,
    viewModel: ProductViewModel = koinViewModel()
) {
    var title by remember { mutableStateOf(product?.title ?: "") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var titleError by remember { mutableStateOf<String?>(null) }
    
    val operationState by viewModel.operationState.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.clearOperationState()
    }
    
    LaunchedEffect(operationState) {
        if (operationState is com.multitenantproducts.domain.model.UiState.Success) {
            onBack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (product == null) "Add Product" else "Edit Product") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    if (it.length <= 255) {
                        title = it
                        titleError = when {
                            it.isBlank() -> "Title cannot be empty"
                            else -> null
                        }
                    }
                },
                label = { Text("Title *") },
                modifier = Modifier.fillMaxWidth(),
                isError = titleError != null,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = titleError ?: " ",
                            color = if (titleError != null) 
                                MaterialTheme.colorScheme.error 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${title.length}/255",
                            color = if (title.length > 240) 
                                MaterialTheme.colorScheme.error 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
            
            OutlinedTextField(
                value = description,
                onValueChange = { 
                    if (it.length <= 1000) {
                        description = it
                    }
                },
                label = { Text("Description (optional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 5,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "${description.length}/1000",
                            color = if (description.length > 950) 
                                MaterialTheme.colorScheme.error 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
            
            Spacer(Modifier.weight(1f))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                
                Button(
                    onClick = {
                        if (title.isNotBlank() && titleError == null) {
                            if (product == null) {
                                viewModel.createProduct(title, description.ifBlank { null })
                            } else {
                                product.id?.let {
                                    viewModel.updateProduct(it, title, description.ifBlank { null })
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = title.isNotBlank() && titleError == null
                ) {
                    Text(if (product == null) "Create" else "Update")
                }
            }
            
            if (operationState is com.multitenantproducts.domain.model.UiState.Loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
