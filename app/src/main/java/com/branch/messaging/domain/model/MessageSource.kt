package com.branch.messaging.domain.model

/**
 * Indicates where a message originated from
 */
enum class MessageSource {
    /**
     * Message confirmed to exist on server
     */
    SERVER,
    
    /**
     * Message only exists in local cache (not found on server)
     * This can happen when agent ID changes between sessions
     */
    CACHE_ONLY
}
