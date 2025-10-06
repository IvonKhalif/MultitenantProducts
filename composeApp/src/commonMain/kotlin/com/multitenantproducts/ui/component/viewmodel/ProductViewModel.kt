package com.multitenantproducts.ui.component.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.multitenantproducts.domain.model.*
import com.multitenantproducts.domain.repository.ProductRepository
import com.multitenantproducts.domain.usecase.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProductViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val createProductUseCase: CreateProductUseCase,
    private val updateProductUseCase: UpdateProductUseCase,
    private val deleteProductUseCase: DeleteProductUseCase,
    private val syncProductsUseCase: SyncProductsUseCase,
    private val processQueueUseCase: ProcessQueueUseCase,
    private val getQueueCountUseCase: GetQueueCountUseCase,
    private val getConnectionStatusUseCase: GetConnectionStatusUseCase,
    private val getSyncStatusUseCase: GetSyncStatusUseCase,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _currentPage = MutableStateFlow(1)
    val currentPage = _currentPage.asStateFlow()
    
    private val _totalPages = MutableStateFlow(1)
    val totalPages = _totalPages.asStateFlow()
    
    private val _pageSize = MutableStateFlow(25)
    val pageSize = _pageSize.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products = _products.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()
    
    val queueCount: StateFlow<Int> = getQueueCountUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    
    val connectionStatus: StateFlow<ConnectionStatus> = getConnectionStatusUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ConnectionStatus.Checking
        )
    
    val syncStatus: StateFlow<SyncStatus> = getSyncStatusUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SyncStatus.Idle
        )
    
    private val _operationState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val operationState: StateFlow<UiState<Unit>> = _operationState.asStateFlow()

    init {
        loadProducts()
        startAutoSync()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _isLoading.value = true
            
            val query = _searchQuery.value
            val page = _currentPage.value
            val size = _pageSize.value
            
            val result = if (query.isBlank()) {
                productRepository.getProductsPaged(page, size)
            } else {
                productRepository.searchProducts(query, page, size)
            }
            
            result.onSuccess { productList ->
                _products.value = productList
                updateTotalPages()
            }
            
            _isLoading.value = false
        }
    }
    
    private suspend fun updateTotalPages() {
        val query = _searchQuery.value
        val size = _pageSize.value
        val total = if (query.isBlank()) {
            productRepository.getTotalPages(size)
        } else {
            productRepository.getSearchTotalPages(query, size)
        }
        _totalPages.value = total
    }

    fun goToNextPage() {
        if (_currentPage.value < _totalPages.value) {
            _currentPage.value++
            loadProducts()
        }
    }
    
    fun goToPreviousPage() {
        if (_currentPage.value > 1) {
            _currentPage.value--
            loadProducts()
        }
    }
    
    fun goToPage(page: Int) {
        if (page in 1.._totalPages.value) {
            _currentPage.value = page
            loadProducts()
        }
    }
    
    fun changePageSize(newSize: Int) {
        _pageSize.value = newSize
        _currentPage.value = 1
        loadProducts()
    }
    
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        _currentPage.value = 1
        viewModelScope.launch {
            delay(300)
            if (_searchQuery.value == query) {
                loadProducts()
            }
        }
    }
    
    fun clearSearch() {
        _searchQuery.value = ""
        _currentPage.value = 1
        loadProducts()
    }
    
    fun createProduct(title: String, description: String?) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            val result = createProductUseCase(title, description)
            _operationState.value = if (result.isSuccess) {
                loadProducts()
                UiState.Success(Unit)
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Failed to create product")
            }
        }
    }
    
    fun updateProduct(id: Int, title: String, description: String?) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            val result = updateProductUseCase(id, title, description)
            _operationState.value = if (result.isSuccess) {
                loadProducts()
                UiState.Success(Unit)
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Failed to update product")
            }
        }
    }
    
    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            val result = deleteProductUseCase(id)
            _operationState.value = if (result.isSuccess) {
                loadProducts()
                UiState.Success(Unit)
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Failed to delete product")
            }
        }
    }
    
    fun syncProducts() {
        println("🔄 ViewModel: syncProducts() called")
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            println("🔄 ViewModel: Calling syncProductsUseCase...")
            
            val result = syncProductsUseCase()
            
            if (result.isSuccess) {
                println("✅ ViewModel: Sync successful")
                _operationState.value = UiState.Success(Unit)
                loadProducts()
            } else {
                println("❌ ViewModel: Sync failed - ${result.exceptionOrNull()?.message}")
                _operationState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Sync failed"
                )
            }
        }
    }

    private fun startAutoSync() {
        viewModelScope.launch {
            connectionStatus.collect { status ->
                if (status is ConnectionStatus.Online) {
                    processQueue()
                }
            }
        }
        
        viewModelScope.launch {
            while (true) {
                delay(30_000)
                if (connectionStatus.value == ConnectionStatus.Online) {
                    processQueue()
                }
            }
        }
    }
    
    private fun processQueue() {
        viewModelScope.launch {
            processQueueUseCase()
            loadProducts()
        }
    }
    
    fun clearOperationState() {
        _operationState.value = UiState.Idle
    }
}
