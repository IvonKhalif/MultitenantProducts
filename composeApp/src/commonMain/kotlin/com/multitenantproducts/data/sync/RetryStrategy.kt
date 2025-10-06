package com.multitenantproducts.data.sync

import kotlin.math.pow

/**
 * Configuration for retry strategy
 */
data class RetryConfig(
    val maxRetries: Int = 5,
    val initialDelayMs: Long = 1000,
    val maxDelayMs: Long = 60000,
    val backoffMultiplier: Double = 2.0
) {
    companion object {
        val DEFAULT = RetryConfig()
    }
}

/**
 * Retry strategy with exponential backoff
 */
class RetryStrategy(
    private val config: RetryConfig = RetryConfig.DEFAULT
) {
    
    /**
     * Calculate next retry delay using exponential backoff
     */
    fun calculateBackoffDelay(retryCount: Int): Long {
        if (retryCount < 0) return 0
        
        val delay = config.initialDelayMs * 
                    config.backoffMultiplier.pow(retryCount.toDouble()).toLong()
        
        return delay.coerceAtMost(config.maxDelayMs)
    }
    
    /**
     * Calculate next retry timestamp
     */
    fun calculateNextRetryTime(retryCount: Int, currentTimeMs: Long = System.currentTimeMillis()): Long {
        val delay = calculateBackoffDelay(retryCount)
        return currentTimeMs + delay
    }
    
    /**
     * Check if operation should be retried
     */
    fun shouldRetry(retryCount: Int): Boolean {
        return retryCount < config.maxRetries
    }
    
    /**
     * Check if it's time to retry
     */
    fun isTimeToRetry(nextRetryAt: Long?, currentTimeMs: Long = System.currentTimeMillis()): Boolean {
        return nextRetryAt == null || currentTimeMs >= nextRetryAt
    }

    fun formatDelay(delayMs: Long): String {
        val seconds = (delayMs / 1000).toInt()
        return when {
            seconds < 60 -> "${seconds}s"
            else -> {
                val mins = seconds / 60
                val secs = seconds % 60
                if (secs == 0) "${mins}m" else "${mins}m ${secs}s"
            }
        }
    }
    
    /**
     * Format retry count for display
     */
    fun formatRetryCount(retryCount: Int): String {
        return "$retryCount/${config.maxRetries}"
    }
}
