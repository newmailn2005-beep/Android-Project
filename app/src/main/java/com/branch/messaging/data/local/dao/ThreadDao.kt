package com.branch.messaging.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.branch.messaging.data.local.entity.ThreadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ThreadDao {
    
    @Query("SELECT * FROM threads ORDER BY lastTimestamp DESC")
    fun getAllThreads(): Flow<List<ThreadEntity>>
    
    @Query("SELECT * FROM threads WHERE threadId = :threadId")
    suspend fun getThreadById(threadId: Int): ThreadEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThread(thread: ThreadEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThreads(threads: List<ThreadEntity>)
    
    @Delete
    suspend fun deleteThread(thread: ThreadEntity)
    
    @Query("DELETE FROM threads")
    suspend fun deleteAllThreads()
    
    @Query("UPDATE threads SET isRead = :isRead WHERE threadId = :threadId")
    suspend fun updateThreadReadStatus(threadId: Int, isRead: Boolean)
}
