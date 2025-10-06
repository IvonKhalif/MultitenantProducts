package com.multitenantproducts.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.multitenantproducts.domain.model.*
import com.multitenantproducts.ui.component.ConnectionStatusBar
import com.multitenantproducts.ui.component.ProductListItem
import com.multitenantproducts.ui.component.viewmodel.ProductViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    viewModel: ProductViewModel = koinViewModel(),
    onAddProduct: () -> Unit,
    onEditProduct: (Product) -> Unit
) {
    val products by viewModel.products.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val totalPages by viewModel.totalPages.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val queueCount by viewModel.queueCount.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val operationState by viewModel.operationState.collectAsState()
    
    var showDeleteDialog by remember { mutableStateOf<Product?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(operationState) {
        when (operationState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar(
                    message = "Operation completed successfully",
                    duration = SnackbarDuration.Short
                )
                viewModel.clearOperationState()
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar((operationState as UiState.Error).message)
                viewModel.clearOperationState()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Products") },
                actions = {
                    val isSyncing = syncStatus is SyncStatus.Syncing || operationState is UiState.Loading
                    
                    IconButton(
                        onClick = { viewModel.syncProducts() },
                        enabled = !isSyncing
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("🔄", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProduct) {
                Text("➕", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ConnectionStatusBar(
                connectionStatus = connectionStatus,
                syncStatus = syncStatus,
                queueCount = queueCount
            )
            
            SearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.onSearchQueryChanged(it) },
                onClear = { viewModel.clearSearch() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
            
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            if (products.isEmpty() && !isLoading) {
                EmptyState(searchQuery = searchQuery)
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = products,
                        key = { product -> 
                            "${product.id}_${product.localId}_${product.title}_${product.createdAt}".hashCode()
                        }
                    ) { product ->
                        ProductListItem(
                            product = product,
                            onEdit = { onEditProduct(product) },
                            onDelete = { showDeleteDialog = product }
                        )
                    }
                }
                
                if (totalPages > 1) {
                    PaginationControls(
                        currentPage = currentPage,
                        totalPages = totalPages,
                        onPreviousClick = { viewModel.goToPreviousPage() },
                        onNextClick = { viewModel.goToNextPage() },
                        onPageSizeChange = { viewModel.changePageSize(it) }
                    )
                }
            }
        }
    }
    
    showDeleteDialog?.let { product ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Product") },
            text = { Text("Are you sure you want to delete \"${product.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    product.id?.let { viewModel.deleteProduct(it) }
                    showDeleteDialog = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ========================================
// SEARCH BAR COMPONENT
// ========================================

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Search products...") },
        leadingIcon = {
            Text("🔍", style = MaterialTheme.typography.titleMedium)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Text("✖️", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp)
    )
}

// ========================================
// PAGINATION CONTROLS COMPONENT
// ========================================

@Composable
fun PaginationControls(
    currentPage: Int,
    totalPages: Int,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onPageSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPreviousClick,
                    enabled = currentPage > 1,
                    modifier = Modifier.width(100.dp)
                ) {
                    Text("⬅ Prev")
                }
                
                Text(
                    text = "Page $currentPage of $totalPages",
                    style = MaterialTheme.typography.titleMedium
                )
                
                Button(
                    onClick = onNextClick,
                    enabled = currentPage < totalPages,
                    modifier = Modifier.width(100.dp)
                ) {
                    Text("Next ➡")
                }
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Items per page:",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(end = 8.dp)
                )
                listOf(10, 25, 50).forEach { size ->
                    FilterChip(
                        selected = false,
                        onClick = { onPageSizeChange(size) },
                        label = { Text("$size") },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

// ========================================
// EMPTY STATE COMPONENT
// ========================================

@Composable
fun EmptyState(searchQuery: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            if (searchQuery.isEmpty()) {
                Text(
                    text = "📦",
                    style = MaterialTheme.typography.displayLarge
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "No products yet",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Click + to add your first product",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "🔍",
                    style = MaterialTheme.typography.displayLarge
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "No results found",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Try a different search term",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
