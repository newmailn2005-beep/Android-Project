package com.branch.messaging.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.branch.messaging.data.local.dao.MessageDao
import com.branch.messaging.data.local.dao.ThreadDao
import com.branch.messaging.data.local.entity.MessageEntity
import com.branch.messaging.data.local.entity.ThreadEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var database: BranchMessagingDatabase
    private lateinit var threadDao: ThreadDao
    private lateinit var messageDao: MessageDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BranchMessagingDatabase::class.java
        ).allowMainThreadQueries().build()
        
        threadDao = database.threadDao()
        messageDao = database.messageDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertAndRetrieveThread() = runTest {
        val thread = ThreadEntity(
            threadId = 1,
            userId = "user123",
            lastMessage = "Hello World",
            lastSenderType = "CUSTOMER",
            lastTimestamp = System.currentTimeMillis(),
            isRead = false
        )

        threadDao.insertThread(thread)
        val threads = threadDao.getAllThreads().first()

        assertEquals(1, threads.size)
        assertEquals(thread.threadId, threads[0].threadId)
        assertEquals(thread.userId, threads[0].userId)
        assertEquals(thread.lastMessage, threads[0].lastMessage)
    }

    @Test
    fun insertAndRetrieveMessages() = runTest {
        // First insert a thread
        val thread = ThreadEntity(
            threadId = 1,
            userId = "user123",
            lastMessage = "Hello",
            lastSenderType = "CUSTOMER",
            lastTimestamp = System.currentTimeMillis()
        )
        threadDao.insertThread(thread)

        // Then insert messages
        val messages = listOf(
            MessageEntity(1, 1, "user123", null, "Hello", System.currentTimeMillis()),
            MessageEntity(2, 1, "user456", "agent1", "Hi there", System.currentTimeMillis() + 1000)
        )

        messageDao.insertMessages(messages)
        val retrievedMessages = messageDao.getMessagesForThread(1).first()

        assertEquals(2, retrievedMessages.size)
        assertEquals("Hello", retrievedMessages[0].body)
        assertEquals("Hi there", retrievedMessages[1].body)
    }

    @Test
    fun deleteThread_cascadesMessages() = runTest {
        // Insert thread and messages
        val thread = ThreadEntity(1, "user123", "Hello", "CUSTOMER", System.currentTimeMillis())
        threadDao.insertThread(thread)

        val message = MessageEntity(1, 1, "user123", null, "Hello", System.currentTimeMillis())
        messageDao.insertMessage(message)

        // Verify they exist
        assertEquals(1, threadDao.getAllThreads().first().size)
        assertEquals(1, messageDao.getMessagesForThread(1).first().size)

        // Delete thread
        threadDao.deleteThread(thread)

        // Verify cascade delete worked
        assertEquals(0, threadDao.getAllThreads().first().size)
        assertEquals(0, messageDao.getMessagesForThread(1).first().size)
    }
}