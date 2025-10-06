package com.multitenantproducts.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.multitenantproducts.data.local.dao.ProductDao
import com.multitenantproducts.data.local.dao.QueueDao
import com.multitenantproducts.data.local.entity.ProductEntity
import com.multitenantproducts.data.local.entity.QueuedOperationEntity

/**
 * Room Database for the application
 */
@Database(
    entities = [
        ProductEntity::class,
        QueuedOperationEntity::class
    ],
    version = 2,  // Incremented for queue schema changes
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun queueDao(): QueueDao
}
