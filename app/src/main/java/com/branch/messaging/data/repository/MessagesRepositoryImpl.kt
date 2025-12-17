package com.branch.messaging.data.repository

import com.branch.messaging.data.local.dao.MessageDao
import com.branch.messaging.data.local.dao.ThreadDao
import com.branch.messaging.data.local.entity.ThreadEntity
import com.branch.messaging.data.mapper.MessageMapper
import com.branch.messaging.data.mapper.toDomain
import com.branch.messaging.data.mapper.toEntity
import com.branch.messaging.data.network.MessagingApi
import com.branch.messaging.data.network.dto.CreateMessageRequest
import com.branch.messaging.domain.model.AppError
import com.branch.messaging.domain.model.Message
import com.branch.messaging.domain.repository.MessagesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class MessagesRepositoryImpl @Inject constructor(
    private val api: MessagingApi,
    private val messageDao: MessageDao,
    private val threadDao: ThreadDao
) : MessagesRepository {
    
    override suspend fun getAllMessages(forceRefresh: Boolean): Result<List<Message>> {
        return try {
            if (forceRefresh) {
                println("[FETCH] Fetching all messages from server...")
                
                // Get cached messages first to preserve agent messages
                val cachedMessages = try {
                    messageDao.getAllCachedMessages().map { it.toDomain() }
                } catch (e: Exception) {
                    println("[FETCH]   WARNING: Could not load cache for merging: ${e.message}")
                    emptyList()
                }
                println("[FETCH]   Have ${cachedMessages.size} messages in cache")
                
                // Fetch from server
                val messagesDto = api.getMessages()
                val serverMessages = MessageMapper.toDomainList(messagesDto).map { 
                    it.copy(source = com.branch.messaging.domain.model.MessageSource.SERVER)
                }
                
                println("[FETCH] Received ${serverMessages.size} messages from server")
                
                // Merge: Keep cache-only messages (not found on server)
                val serverMessageIds = serverMessages.map { it.id }.toSet()
                val cacheOnlyMessages = cachedMessages
                    .filter { it.id !in serverMessageIds }
                    .map { it.copy(source = com.branch.messaging.domain.model.MessageSource.CACHE_ONLY) }
                
                println("[FETCH]   Merging: ${serverMessages.size} server + ${cacheOnlyMessages.size} cache-only")
                
                val mergedMessages = serverMessages + cacheOnlyMessages
                
                mergedMessages.groupBy { it.threadId }.forEach { (threadId, threadMessages) ->
                    val serverCount = threadMessages.count { it.source == com.branch.messaging.domain.model.MessageSource.SERVER }
                    val cacheCount = threadMessages.count { it.source == com.branch.messaging.domain.model.MessageSource.CACHE_ONLY }
                    println("[FETCH]   Thread $threadId: $serverCount server + $cacheCount cache-only = ${threadMessages.size} total")
                }
                
                // Update cache with merged messages
                try {
                    // Extract and cache thread summaries
                    val threadSummaries = mergedMessages.groupBy { it.threadId }
                        .map { (threadId, threadMessages) ->
                            val lastMessage = threadMessages.maxByOrNull { it.timestamp }
                            lastMessage?.let { msg ->
                                com.branch.messaging.domain.model.ThreadSummary(
                                    threadId = threadId,
                                    userId = msg.userId,
                                    lastMessage = msg.body,
                                    lastSenderType = if (msg.isFromAgent) com.branch.messaging.domain.model.SenderType.AGENT else com.branch.messaging.domain.model.SenderType.CUSTOMER,
                                    lastTimestamp = msg.timestamp
                                )
                            }
                        }.filterNotNull()
                    
                    val threadEntities = threadSummaries.map { it.toEntity() }
                    threadDao.insertThreads(threadEntities)
                    
                    // Cache all merged messages
                    val messageEntities = mergedMessages.map { it.toEntity() }
                    messageDao.insertMessages(messageEntities)
                    
                    println("[FETCH]   Updated cache with ${mergedMessages.size} messages")
                } catch (e: Exception) {
                    println("[FETCH]   WARNING: Cache update failed: ${e.message}")
                    e.printStackTrace()
                }
                
                Result.success(mergedMessages)
            } else {
                println("[FETCH] Loading from cache first...")
                // Try to get from cache first
                try {
                    val cachedMessages = messageDao.getAllCachedMessages()
                    println("[FETCH]   Found ${cachedMessages.size} messages in cache")
                    
                    if (cachedMessages.isNotEmpty()) {
                        val messages = cachedMessages.map { it.toDomain() }
                        println("[FETCH]   Returning cached messages")
                        Result.success(messages)
                    } else {
                        println("[FETCH]   WARNING: Cache empty, falling back to network")
                        // Fallback to network
                        getAllMessages(forceRefresh = true)
                    }
                } catch (e: Exception) {
                    println("[FETCH]   ERROR: Cache read failed: ${e.message}, falling back to network")
                    e.printStackTrace()
                    // If cache fails, fallback to network
                    getAllMessages(forceRefresh = true)
                }
            }
        } catch (e: HttpException) {
            when (e.code()) {
                401, 403 -> Result.failure(AppError.AuthError)
                else -> Result.failure(AppError.ServerError)
            }
        } catch (e: IOException) {
            Result.failure(AppError.NetworkError)
        } catch (e: Exception) {
            Result.failure(AppError.UnknownError(e))
        }
    }
    
    fun getMessagesForThread(threadId: Int): Flow<List<Message>> {
        return messageDao.getMessagesForThread(threadId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun sendMessage(threadId: Int, body: String): Result<Message> {
        return try {
            println("[SEND] Sending message to thread $threadId: '$body'")
            val request = CreateMessageRequest(threadId, body)
            
            println("[SEND]   Calling API...")
            val messageDto = try {
                api.createMessage(request)
            } catch (e: Exception) {
                println("[SEND]   ERROR: API call exception: ${e.javaClass.simpleName}: ${e.message}")
                e.printStackTrace()
                throw e
            }
            
            println("[SEND]   API call succeeded, got DTO")
            println("[SEND]   DTO received: $messageDto")
            
            val message = MessageMapper.toDomain(messageDto)
            
            println("[SEND] Message created on server - ID: ${message.id}, Thread: ${message.threadId}, Body: '${message.body}'")
            println("[SEND]   Agent ID: ${message.agentId}, User ID: ${message.userId}")
            
            // Cache the new message
            try {
                // First ensure the thread exists
                val existingThread = threadDao.getThreadById(message.threadId)
                if (existingThread == null) {
                    println("[SEND]   Creating new thread entry for thread ${message.threadId}")
                    val newThread = ThreadEntity(
                        threadId = message.threadId,
                        userId = message.userId,
                        lastMessage = message.body,
                        lastSenderType = if (message.isFromAgent) "AGENT" else "CUSTOMER",
                        lastTimestamp = message.timestamp.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(),
                        isRead = false
                    )
                    threadDao.insertThread(newThread)
                }
                
                messageDao.insertMessage(message.toEntity())
                println("[SEND]   Cached message locally")
            } catch (e: Exception) {
                println("[SEND]   WARNING: Failed to cache message: ${e.message}")
                e.printStackTrace()
            }
            
            Result.success(message)
        } catch (e: HttpException) {
            println("[SEND] ERROR: HTTP ${e.code()}: ${e.message()}")
            when (e.code()) {
                401, 403 -> Result.failure(AppError.AuthError)
                else -> Result.failure(AppError.ServerError)
            }
        } catch (e: IOException) {
            println("[SEND] ERROR: Network Error: ${e.message}")
            Result.failure(AppError.NetworkError)
        } catch (e: Exception) {
            println("[SEND] ERROR: Unknown Error: ${e.message}")
            e.printStackTrace()
            Result.failure(AppError.UnknownError(e))
        }
    }
}
