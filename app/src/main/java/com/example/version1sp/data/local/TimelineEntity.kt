package com.example.version1sp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a cached timeline chat item.
 * Each item belongs to a group and is cached locally for offline access.
 */
@Entity(tableName = "timeline_items")
data class TimelineEntity(
    @PrimaryKey
    val id: String,
    val groupId: String,
    val totalAmount: Int,
    val status: Boolean,
    val groupName: String?,
    val payedBy: String,
    val payerPhoneNumber: String?,  // Phone number for frontend differentiation
    val cachedAt: Long = System.currentTimeMillis()
)
