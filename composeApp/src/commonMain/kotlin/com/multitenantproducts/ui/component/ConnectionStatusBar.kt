package com.multitenantproducts.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.multitenantproducts.domain.model.ConnectionStatus
import com.multitenantproducts.domain.model.SyncStatus

@Composable
fun ConnectionStatusBar(
    connectionStatus: ConnectionStatus,
    syncStatus: SyncStatus,
    queueCount: Int,
    modifier: Modifier = Modifier
) {
    val (statusColor, statusIcon, statusText) = when {
        syncStatus is SyncStatus.Syncing -> Triple(
            Color(0xFF2196F3),
            "🔄",
            "Synchronizing..."
        )
        connectionStatus == ConnectionStatus.Offline -> Triple(
            Color(0xFFF44336),
            "⚠️",
            "Offline - changes will sync later"
        )
        queueCount > 0 -> Triple(
            Color(0xFFFF9800),
            "⏳",
            "Online - $queueCount pending"
        )
        syncStatus is SyncStatus.Error -> Triple(
            Color(0xFFFF5722),
            "❌",
            "Sync error"
        )
        else -> Triple(
            Color(0xFF4CAF50),
            "✅",
            "All synced"
        )
    }
    
    val lastSyncText = when (syncStatus) {
        is SyncStatus.Success -> {
            val timestamp = syncStatus.timestamp
            val now = System.currentTimeMillis()
            val diff = now - timestamp
            val minutes = (diff / 60000).toInt()
            when {
                minutes < 1 -> "just now"
                minutes < 60 -> "$minutes min ago"
                else -> "${minutes / 60}h ago"
            }
        }
        else -> null
    }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = statusColor,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = statusIcon,
                    style = MaterialTheme.typography.titleMedium
                )
                Column {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    lastSyncText?.let {
                        Text(
                            text = "Last sync: $it",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
            
            if (syncStatus is SyncStatus.Syncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}
