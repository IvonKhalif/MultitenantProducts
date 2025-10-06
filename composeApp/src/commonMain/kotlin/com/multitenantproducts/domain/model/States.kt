package com.multitenantproducts.domain.model

/**
 * Sync status for the application
 */
sealed class SyncStatus {
    object Idle : SyncStatus()
    object Syncing : SyncStatus()
    data class Success(val timestamp: Long) : SyncStatus()
    data class Error(val message: String) : SyncStatus()
}

/**
 * Connection status
 */
sealed class ConnectionStatus {
    object Online : ConnectionStatus()
    object Offline : ConnectionStatus()
    object Checking : ConnectionStatus()
}

/**
 * UI State for screens
 */
sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
