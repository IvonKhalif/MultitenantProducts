package com.multitenantproducts.data.network

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.net.InetAddress
import java.net.URL
import java.net.HttpURLConnection

/**
 * Interface for monitoring network connectivity
 */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
    suspend fun checkConnectivity(): Boolean
}

/**
 * Implementation of NetworkMonitor for Desktop/JVM
 * Checks connectivity by attempting HTTP HEAD request
 */
class NetworkMonitorImpl : NetworkMonitor {
    
    override val isOnline: Flow<Boolean> = flow {
        while (true) {
            emit(checkConnectivity())
            delay(5000) // Check every 5 seconds
        }
    }
    
    override suspend fun checkConnectivity(): Boolean {
        return try {
            // Try HTTP HEAD request (more reliable than ICMP ping)
            val url = URL("https://www.google.com")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "HEAD"
            connection.connectTimeout = 3000
            connection.readTimeout = 3000
            connection.connect()
            val responseCode = connection.responseCode
            connection.disconnect()
            
            println("🌐 Network check: HTTP $responseCode")
            responseCode in 200..399
        } catch (e: Exception) {
            println("❌ Network check failed: ${e.message}")
            
            // Fallback: Try DNS resolve only (more permissive)
            try {
                val address = InetAddress.getByName("google.com")
                println("🌐 Network check: DNS resolved to ${address.hostAddress}")
                true // If DNS works, assume online
            } catch (dnsException: Exception) {
                println("❌ DNS check also failed: ${dnsException.message}")
                false
            }
        }
    }
}
