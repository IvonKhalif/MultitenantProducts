package com.multitenantproducts.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.multitenantproducts.domain.model.Product
import kotlinx.datetime.*
import kotlin.time.ExperimentalTime

@Composable
fun ProductListItem(
    product: Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    if (!product.isSynced) {
                        SyncStatusBadge(status = "PENDING")
                    }
                }
                
                product.description?.let { desc ->
                    if (desc.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    product.createdAt?.let {
                        TimestampChip(label = "Created", timestamp = it)
                    }
                    product.updatedAt?.let {
                        if (it != product.createdAt) {
                            TimestampChip(label = "Updated", timestamp = it)
                        }
                    }
                }
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onEdit) {
                    Text("✏️", style = MaterialTheme.typography.titleMedium)
                }
                IconButton(onClick = onDelete) {
                    Text("🗑️", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun SyncStatusBadge(status: String) {
    val (color, icon) = when (status) {
        "PENDING" -> Color(0xFFFFA726) to "⏳"
        "ERROR" -> Color(0xFFEF5350) to "⚠️"
        else -> Color(0xFF66BB6A) to "✅"
    }
    
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, color)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, style = MaterialTheme.typography.labelSmall)
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TimestampChip(label: String, timestamp: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = formatTimestamp(timestamp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalTime::class)
private fun formatTimestamp(timestamp: String): String {
    return try {
        val instant = Instant.parse(timestamp)
        val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
        val timestampMs = instant.toEpochMilliseconds()
        val diffMs = nowMs - timestampMs
        
        val minutes = (diffMs / 60000).toInt()
        val hours = (diffMs / 3600000).toInt()
        val days = (diffMs / 86400000).toInt()
        
        when {
            minutes < 1 -> "just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 30 -> "${days}d ago"
            else -> {
                val date = instant.toLocalDateTime(TimeZone.currentSystemDefault())
                "${date.month.number}/${date.day}/${date.year}"
            }
        }
    } catch (e: Exception) {
        timestamp.take(10)
    }
}
