package com.branch.messaging.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.branch.messaging.data.local.dao.MessageDao
import com.branch.messaging.data.local.dao.ThreadDao
import com.branch.messaging.data.local.entity.MessageEntity
import com.branch.messaging.data.local.entity.ThreadEntity

@Database(
    entities = [ThreadEntity::class, MessageEntity::class],
    version = 2,
    exportSchema = false
)
abstract class BranchMessagingDatabase : RoomDatabase() {
    
    abstract fun threadDao(): ThreadDao
    abstract fun messageDao(): MessageDao
    
    companion object {
        @Volatile
        private var INSTANCE: BranchMessagingDatabase? = null
        
        fun getDatabase(context: Context): BranchMessagingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BranchMessagingDatabase::class.java,
                    "branch_messaging_database"
                )
                .fallbackToDestructiveMigration() // This will recreate the DB if schema changes
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}