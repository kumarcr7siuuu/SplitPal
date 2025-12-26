package com.example.version1sp.data

import com.google.gson.annotations.SerializedName

// User Models
data class User(
    val id: String? = null,
    val userName: String,
    val email: String,
    @SerializedName("secureToken")
    val token: String? = null,
    val refreshToken: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    val groups: List<Group> = emptyList()
)

data class Group(
    val id: String? = null,
    val name: String,
    val description: String? = null,
    @SerializedName("Admin")
    val adminId: String? = null,
    @SerializedName("member")
    val members: List<String> = emptyList(),
    @SerializedName("created_at")
    val createdAt: String? = null
)

// Request Models
data class CreateGroupRequest(
    val group: GroupDataInput,
    val members: List<String>
)

data class GroupDataInput(
    val name: String,
    val description: String? = null
)

data class Transaction(
    val id: String? = null,
    @SerializedName("group_id")
    val groupId: String? = null,
    @SerializedName("userID")
    val userId: String,
    val userName: String? = null,
    val amount: Int,
    val description: String? = null,
    @SerializedName("created_at")
    val timestamp: String? = null,
    val groupActivityId: String? = null
)

// Split / Activity Models
data class UpdateSplitRequest(
    val involvedUserIds: List<String>
)

data class GroupActivityWhilePaymentRequest(
    @SerializedName("initiator_id")
    val initiatorId: String,
    @SerializedName("group_id")
    val groupId: String,
    @SerializedName("activity_Type")
    val activityType: String,
    @SerializedName("ActivityType_id")
    val activityTypeId: String,
    val amount: Int,
    val description: String? = null,
    val involvedUserIds: List<String>? = null
)

// Auth Models
data class LoginRequest(
    val userName: String,
    val email: String,
    val password: String
)

data class LoginResponse(
    val userName: String,
    val email: String,
    val secureToken: String?,
    val refreshToken: String?,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class SignupRequest(
    val userName: String,
    val email: String,
    val password: String
)

data class FlatCard(
    val id: String,
    val groupName: String,
    val paid_by: String,
    val owed_amount: Int
)

// OTP Models
data class OtpRequest(
    val email: String
)

data class OtpVerification(
    val email: String,
    val otp: String
)
