package com.example.version1sp.data

import com.example.version1sp.data.local.AppDatabase
import com.example.version1sp.data.local.TimelineEntity

/**
 * Repository that coordinates between network (ApiService) and local cache (Room).
 * Follows offline-first approach: fetch from network, cache locally.
 */
class TimelineRepository(
    private val api: ApiService,
    private val database: AppDatabase
) {
    private val dao = database.timelineDao()
    
    /**
     * Fetch group timeline from network and cache locally.
     * Returns fresh data from network, falling back to cache on error.
     */
    suspend fun getGroupTimeline(groupId: String, page: Int, size: Int = 20): Result<PaginatedTimelineResponse> {
        return try {
            // Fetch from network
            val response = api.getGroupTimeline(groupId, page, size)

            // Sanitize the response content (IDs) to ensure they are Strings, not Maps
            val sanitizedContent = response.content.map { chat ->
                // Try to get ID from _id field first, then fallback to id field
                val validId = parseObjectId(chat.underscoreId) ?: parseObjectId(chat.id)
                
                chat.copy(
                    id = validId,
                    groupId = parseObjectId(chat.groupId),
                    payedBy = parseObjectId(chat.payedBy)
                )
            }
            
            // Cache the results using the sanitized content
            val entities = sanitizedContent.mapNotNull { chat ->
                val idStr = chat.id as? String
                if (idStr != null) {
                    TimelineEntity(
                        id = idStr,
                        groupId = groupId,
                        totalAmount = chat.total_amount,
                        status = chat.status,
                        groupName = chat.groupName,
                        payedBy = chat.payedBy?.toString() ?: "", // It's already sanitized to String or null
                        payerPhoneNumber = chat.payerPhoneNumber
                    )
                } else null
            }
            dao.insertAll(entities)
            
            // Return the SANITIZED response so the UI gets Strings, not Maps
            Result.success(response.copy(content = sanitizedContent))
        } catch (e: Exception) {
            // On network error, try to return cached data
            val cached = dao.getByGroupId(groupId)
            if (cached.isNotEmpty()) {
                val cachedResponse = PaginatedTimelineResponse(
                    content = cached.map { entity ->
                        TimelineChat(
                            id = entity.id,
                            total_amount = entity.totalAmount,
                            status = entity.status,
                            groupName = entity.groupName,
                            groupId = entity.groupId,
                            payedBy = entity.payedBy,
                            payerPhoneNumber = entity.payerPhoneNumber
                        )
                    },
                    currentPage = 0,
                    totalPages = 1,
                    totalItems = cached.size.toLong(),
                    hasMore = false
                )
                Result.success(cachedResponse)
            } else {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Helper to extract hex string from ObjectId (which might be potentially deserialized as a Map).
     */
    private fun parseObjectId(idObj: Any?): String? {
        if (idObj == null) return null
        
        if (idObj is String) {
            // If it's already a valid 24-char hex string, use it
            // If it's pure standard string, good. 
            // If it's "ObjectId('...')" format (rare in JSON but possible), clean it?
            // Assuming standard JSON string or raw string
            return idObj
        }
        
        // If it's a Map (Gson LinkedTreeMap), try to find common fields
        if (idObj is Map<*, *>) {
            // Check for standard MongoDB extended JSON "$oid"
            val oid = idObj["\$oid"]?.toString()
            if (oid != null) return oid
            
            // Check for other common fields if custom serialization
            val timestamp = idObj["timestamp"]
            val date = idObj["date"]
            
            // If we can't find a clear string ID, we might have a problem.
            // But usually, if it's an object, it's NOT what we rely on for ID unless it has a payload.
            // Let's print it to debug if we hit this case
            println("DEBUG: Unknown ObjectId format: $idObj")
        }
        
        // Last resort: toString(), but checking if it looks like a Map string
        val str = idObj.toString() 
        if (str.startsWith("{") && str.endsWith("}")) {
            // It's a map string representation, definitely NOT a hex string
            // Try to extract if it looks like {timestamp=...} 
            // But we can't recover the hex from just timestamp usually.
            // We need the raw hex.
            println("DEBUG: Parsing failed for Map string: $str")
            return null
        }
        return str
    }
    
    /**
     * Get cached timeline data for a group (for immediate display).
     */
    suspend fun getCachedTimeline(groupId: String): List<TimelineChat> {
        return dao.getByGroupId(groupId).map { entity ->
            TimelineChat(
                id = entity.id,
                total_amount = entity.totalAmount,
                status = entity.status,
                groupName = entity.groupName,
                groupId = entity.groupId,
                payedBy = entity.payedBy,
                payerPhoneNumber = entity.payerPhoneNumber
            )
        }
    }
    
    /**
     * Clear cached data for a specific group (called when user exits group).
     */
    suspend fun clearGroupData(groupId: String) {
        dao.deleteByGroupId(groupId)
    }
    
    /**
     * Clear all cached timeline data (called on logout).
     */
    suspend fun clearAllData() {
        dao.clearAll()
    }
}

