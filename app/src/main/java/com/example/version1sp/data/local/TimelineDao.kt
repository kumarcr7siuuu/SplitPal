package com.example.version1sp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Data Access Object for timeline items.
 * Provides methods to insert, query, and delete cached timeline data.
 */
@Dao
interface TimelineDao {
    
    /**
     * Insert or replace timeline items for caching.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TimelineEntity>)
    
    /**
     * Get all cached items for a specific group, ordered by cache time.
     */
    @Query("SELECT * FROM timeline_items WHERE groupId = :groupId ORDER BY cachedAt DESC")
    suspend fun getByGroupId(groupId: String): List<TimelineEntity>
    
    /**
     * Delete all cached items for a specific group (called on group exit).
     */
    @Query("DELETE FROM timeline_items WHERE groupId = :groupId")
    suspend fun deleteByGroupId(groupId: String)
    
    /**
     * Clear all cached timeline data (called on logout).
     */
    @Query("DELETE FROM timeline_items")
    suspend fun clearAll()
}
