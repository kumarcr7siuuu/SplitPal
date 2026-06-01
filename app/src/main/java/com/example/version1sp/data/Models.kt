package com.example.version1sp.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

// User Models
data class User(
    // val id: String? = null, // Backend returns Object instead of String
    val userName: String,
    val phoneNumber: String,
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

data class GroupMemberInfo(
    val id: String? = null,            // backend does not return id — nullable
    @SerializedName("name")            // backend sends "name", not "userName"
    val userName: String? = null,
    @SerializedName("phoneNumber")
    val phoneNumber: String? = null,
    @SerializedName("isAdmin")
    val isAdmin: Boolean = false       // true if this member is the group admin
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

// === TRANSACTION MODELS ===

data class PayedTo(
    val name: String,
    val phoneNumber: String, // Added required field
    val id: Any? = null,     // Changed to Any? to handle ObjectId object
    @SerializedName("upi_Id")
    val upiId: String? = null
)

data class SplitModel(
    val id: String? = null,
    @SerializedName("SplitAmout")
    val splitAmount: Int,
    @SerializedName("payed_by")
    val payedBy: String,
    val owedBy: String,
    val status: Boolean = false,
    @SerializedName("settled_date")
    val settledDate: String? = null
)

data class TransactionModel(
    val id: Any? = null,        // Changed to Any?
    @SerializedName("group_id")
    val groupId: Any? = null,   // Changed to Any?
    val userID: Any,            // Changed to Any
    val amount: Int,
    @SerializedName("transaction_created_at")
    val transactionCreatedAt: String? = null,
    val description: String? = null,
    val to: PayedTo? = null,
    val involvedUser: List<SplitModel>? = null
)

data class CreateTransactionRequest(
    val amount: Int,
    val description: String? = null,
    val to: PayedTo? = null,
    @SerializedName("group_id")
    val groupId: String? = null,
    val involvedUser: List<SplitModel>? = null
)

data class EditTransactionRequest(
    @SerializedName("transaction_id")
    val transaction_id: String,
    val amount: Int? = null,
    val description: String? = null,
    val to: PayedTo? = null,
    @SerializedName("group_id")
    val group_id: String? = null,
    val involvedUser: List<SplitModel>? = null
)

data class EditSplitRequest(
    @SerializedName("transaction_id")
    val transactionId: String,
    @SerializedName("split_id")
    val splitId: String,
    val amount: Int? = null,
    val status: Boolean? = null
)

// === TRANSACTION DTOs (Responses) ===

data class TransactionListItem(
    val id: String,
    val amount: Int,
    val description: String?,
    @SerializedName("payed_by")
    val payedBy: String,
    val date: String?,
    val splitCount: Int,
    @SerializedName("group_name")
    val groupName: String?
)

data class PayerInfo(
    val id: String,
    val name: String,
    @SerializedName("upi_id")
    val upiId: String?
)

data class SplitDetail(
    @SerializedName("split_id")
    val splitId: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("user_name")
    val userName: String,
    val phoneNumber: String?,
    val amount: Int,
    val status: Boolean,
    @SerializedName("settled_date")
    val settledDate: String?
)

data class TransactionDetailResponse(
    val id: String,
    val amount: Int,
    val description: String?,
    @SerializedName("payed_by")
    val payedBy: PayerInfo,
    val date: String?,
    @SerializedName("group_name")
    val groupName: String?,
    val splits: List<SplitDetail>
)

// Auth Models
data class LoginRequest(
    val phoneNumber: String,
    val password: String
)

data class LoginResponse(
    val userName: String,
    val phoneNumber: String,
    val secureToken: String?,
    val refreshToken: String?,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class SignupRequest(
    val userName: String,
    val phoneNumber: String,
    val password: String
)

data class FlatCard(
    val id: String,
    val groupName: String,
    val paid_by: String,
    val owed_amount: Int
)

/** One unpaid split the current user owes inside a group — used by Pay Dues screen. */
data class GroupDueItem(
    val transactionId: String,
    val splitId: String,
    val amount: Int,
    val payerName: String,
    val description: String?,
    val date: String?
)

// OTP Models
data class OtpRequest(
    val phoneNumber: String
)

data class OtpVerification(
    val phoneNumber: String,
    val otp: String
)

//NEW GROUP MEMBER FETCH

@Serializable
data class UserContact(
    val id: String,
    val name: String
)

// ========== TIMELINE MODELS ==========

data class PaginatedTimelineResponse(
    val content: List<TimelineChat>,
    val currentPage: Int,
    val totalPages: Int,
    val totalItems: Long,
    val hasMore: Boolean
)

data class TimelineChat(
    val id: Any? = null,  // Backend returns ObjectId object, not String
    @SerializedName("_id")
    val underscoreId: Any? = null, // Try to capture _id if sent
    val total_amount: Int,
    val owend_amount: Int = 0,  // Each user's share = total_amount / involved users count
    val status: Boolean,
    @SerializedName("group_name")
    val groupName: String? = null,
    @SerializedName("group_id")
    val groupId: Any? = null,  // Backend returns ObjectId object, not String
    @SerializedName("payed_by")
    val payedBy: Any? = null,  // Backend returns ObjectId object, not String
    @SerializedName("payer_phoneNumber")
    val payerPhoneNumber: String? = null  // Phone number of payer for frontend differentiation
)

// ========== GRAPHQL / DASHBOARD MODELS ==========

data class ChatTimeline(
    val id: String,
    val total_amount: Int,
    val owend_amount: Int = 0,
    val status: Boolean,
    val group_name: String? = null,
    val group_id: String? = null,
    val payed_by: String,
    val payer_phoneNumber: String? = null
)

data class DashboardScreen(
    @SerializedName("FlatcardList")
    val flatcardList: List<DashboardFlatCard>,
    val groupList: List<GroupInfo>,
    val individuals: List<IndividualTransactionPeople>,
    @SerializedName("recent_transaction")
    val recentTransaction: List<RecentTransaction>
)

data class DashboardFlatCard(
    @SerializedName("transaction_id")
    val transactionId: String,
    @SerializedName("group_name")
    val groupName: String?,
    @SerializedName("Initiator_name")
    val initiatorName: String,
    @SerializedName("Amount")
    val amount: Int
)

data class GroupInfo(
    val id: String?,
    val name: String?
)

data class UserGroupInfo(
    val group_id: String,
    val group_name: String
)

data class IndividualTransactionPeople(
    @SerializedName("target_user")
    val targetUser: String?,
    @SerializedName("target_user_name")
    val targetUserName: String?
)

data class RecentTransaction(
    val id: String,
    @SerializedName("payed_to_name")
    val payedToName: String?,
    @SerializedName("group_name")
    val groupName: String?,
    val amount: Int,
    val time: String,
    val status: TransactionStatus
)

enum class TransactionStatus {
    DEBITED,
    CREDITED
}

// GraphQL Helpers
data class GraphQLRequest(
    val query: String,
    val variables: Map<String, String>? = null
)

data class GraphQLResponse<T>(
    val data: T?,
    val errors: List<GraphQLError>? = null
)

data class GraphQLError(
    val message: String
)

//data class ChatTimelineData(
//    val
//)

data class DashboardData(
    val dashboard: DashboardScreen
)

