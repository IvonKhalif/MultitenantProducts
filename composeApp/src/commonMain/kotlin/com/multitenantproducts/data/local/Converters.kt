package com.multitenantproducts.data.local

import androidx.room.TypeConverter
import com.multitenantproducts.domain.model.OperationType
import com.multitenantproducts.domain.model.QueueStatus

/**
 * Type converters for Room Database
 * Converts enums to/from database storage format
 */
class Converters {
    
    @TypeConverter
    fun fromOperationType(value: OperationType): String {
        return value.name
    }
    
    @TypeConverter
    fun toOperationType(value: String): OperationType {
        return OperationType.valueOf(value)
    }
    
    @TypeConverter
    fun fromQueueStatus(value: QueueStatus): String {
        return value.name
    }
    
    @TypeConverter
    fun toQueueStatus(value: String): QueueStatus {
        return QueueStatus.valueOf(value)
    }
}
