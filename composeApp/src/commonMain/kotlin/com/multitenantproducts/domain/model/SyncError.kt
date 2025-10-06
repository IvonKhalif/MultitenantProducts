package com.multitenantproducts.domain.model

sealed class SyncError {
    abstract val message: String
    
    /**
     * Network connectivity issues (no internet, timeout)
     */
    data class NetworkError(
        override val message: String = "Network connection failed"
    ) : SyncError()
    
    /**
     * Request timeout
     */
    data class TimeoutError(
        override val message: String = "Request timed out"
    ) : SyncError()
    
    /**
     * Server errors (5xx status codes)
     */
    data class ServerError(
        val statusCode: Int,
        override val message: String = "Server error ($statusCode)"
    ) : SyncError()
    
    /**
     * Rate limit exceeded (429)
     */
    data class RateLimitError(
        val retryAfterSeconds: Int,
        override val message: String = "Rate limit exceeded, retry after ${retryAfterSeconds}s"
    ) : SyncError()
    
    /**
     * Validation errors (400 Bad Request)
     */
    data class ValidationError(
        override val message: String = "Validation failed"
    ) : SyncError()
    
    /**
     * Resource not found (404)
     */
    data class NotFoundError(
        override val message: String = "Resource not found on server"
    ) : SyncError()
    
    /**
     * Conflict error (409)
     */
    data class ConflictError(
        override val message: String = "Data conflict detected"
    ) : SyncError()
    
    /**
     * Authentication/Authorization errors (401, 403)
     */
    data class AuthError(
        val statusCode: Int,
        override val message: String = "Authentication failed ($statusCode)"
    ) : SyncError()
    
    /**
     * Unknown error
     */
    data class UnknownError(
        override val message: String = "Unknown error occurred"
    ) : SyncError()
}

/**
 * Extension to determine if error is temporary (should auto-retry)
 */
fun SyncError.isTemporary(): Boolean {
    return when (this) {
        is SyncError.NetworkError,
        is SyncError.TimeoutError,
        is SyncError.ServerError,
        is SyncError.UnknownError -> true
        
        is SyncError.RateLimitError,
        is SyncError.ValidationError,
        is SyncError.NotFoundError,
        is SyncError.ConflictError,
        is SyncError.AuthError -> false
    }
}

/**
 * Extension to determine if error is rate limit
 */
fun SyncError.isRateLimit(): Boolean {
    return this is SyncError.RateLimitError
}

/**
 * Extension to determine if error is permanent
 */
fun SyncError.isPermanent(): Boolean {
    return when (this) {
        is SyncError.ValidationError,
        is SyncError.NotFoundError,
        is SyncError.ConflictError,
        is SyncError.AuthError -> true
        else -> false
    }
}

/**
 * Map HTTP status code to SyncError
 */
fun mapHttpError(statusCode: Int, responseBody: String = ""): SyncError {
    return when (statusCode) {
        in 500..599 -> SyncError.ServerError(statusCode, "Server error: $responseBody")
        429 -> {
            // Try to extract retry-after header value
            // For now, default to 60 seconds
            SyncError.RateLimitError(60, "Rate limit exceeded")
        }
        400 -> SyncError.ValidationError("Validation failed: $responseBody")
        404 -> SyncError.NotFoundError("Resource not found")
        409 -> SyncError.ConflictError("Data conflict: $responseBody")
        401, 403 -> SyncError.AuthError(statusCode, "Authentication failed")
        else -> SyncError.UnknownError("HTTP $statusCode: $responseBody")
    }
}

/**
 * Map general exceptions to SyncError
 */
fun mapExceptionToSyncError(exception: Exception): SyncError {
    return when {
        exception.message?.contains("timeout", ignoreCase = true) == true -> 
            SyncError.TimeoutError(exception.message ?: "Request timed out")
        
        exception.message?.contains("network", ignoreCase = true) == true ||
        exception.message?.contains("connect", ignoreCase = true) == true -> 
            SyncError.NetworkError(exception.message ?: "Network connection failed")
        
        else -> SyncError.UnknownError(exception.message ?: "Unknown error")
    }
}
