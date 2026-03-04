package com.example.comunidadfrontmobile.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.comunidadfrontmobile.data.local.dao.PendingEvidenceDao
import com.example.comunidadfrontmobile.data.local.dao.TaskCacheDao
import com.example.comunidadfrontmobile.data.local.entity.PendingEvidenceEntity
import com.example.comunidadfrontmobile.data.local.entity.TaskCacheEntity

@Database(
    entities = [
        PendingEvidenceEntity::class,
        TaskCacheEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun pendingEvidenceDao(): PendingEvidenceDao
    abstract fun taskCacheDao(): TaskCacheDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "comunidad_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
