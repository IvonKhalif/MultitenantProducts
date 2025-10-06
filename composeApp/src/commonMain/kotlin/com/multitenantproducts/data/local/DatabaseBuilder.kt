package com.multitenantproducts.data.local

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import java.io.File

/**
 * Database Builder for Desktop/JVM
 * Creates Room database instance with proper configuration
 */
object DatabaseBuilder {
    
    fun build(): AppDatabase {
        val dbFile = getDatabaseFile()
        
        return Room.databaseBuilder<AppDatabase>(
            name = dbFile.absolutePath
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(true)
            .build()
    }
    
    private fun getDatabaseFile(): File {
        val userHome = System.getProperty("user.home")
        val appDir = File(userHome, ".multitenantproducts/database")
        
        if (!appDir.exists()) {
            appDir.mkdirs()
        }
        
        return File(appDir, "products.db")
    }
}
