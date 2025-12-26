package model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class UserId(
    @SerialName("\$oid")
    val oid: String
)

@Serializable
data class FirstTimeUserLoginRequest(
    var userName: String,
    var email: String,
    var password: String
)

@Serializable
data class FirstTimeUserLoginResponse(
    val userName: String,
    var email: String,
    var created_at: String,
    var secureToken: String? = null,
    var refreshToken: String? = null
)

@Serializable
data class loginUserRequest(
    var userName: String,
    var email: String,
    var password: String
)

@Serializable
data class loginUserResponse(
    val userName: String,
    var email: String,
    var created_at: String,
    var secureToken: String? = null,
    var refreshToken: String? = null
)

@Serializable
data class userModel(
    val id: UserId? = null,
    var userName: String,
    var password: String,
    var email: String,
    var secureToken: String? = null,
    var refreshToken: String? = null,
    var updated_at: String,
    var created_at: String,
)


//group model

data class Group(val name: String, val discription: String? = null)
data class groupModel(
    val id: String? = null,
    var name: String,
    var discription: String? = null,
    var Admin: String? = null,
    var created_at: LocalDateTime,
    var memeber: MutableList<String>,
)

//groupActivity Model

@Serializable
enum class ActivityType {
    TRANSACTION_CREATED, ADD_USER, GROUP_RENAMED, USER_LEFT
}


@Serializable
data class GroupActivityRequest(
    val group_id: String,
    val activity_Type: ActivityType,
    val discription: String? = null
)

@Serializable
data class GroupActivityThroughGroupRequest(
    val initiator_id: String,
    val activity_Type: ActivityType,
    val ActivityType_id: String,
    val discription: String? = null,
    val amount: Int
)

@Serializable
data class GroupActivityWhilePaymentRequest(
    val initiator_id: String,
    val group_id: String,
    val activity_Type: ActivityType,
    val ActivityType_id: String,
    val amount: Int,
    val discription: String? = null
)


@Serializable
data class GroupActivityModel(
    val id: String,
    val initiator_id: String,
    val groupId: String?,
    val avtivity_type: ActivityType,
    val ActivityType_id: String?,
    val message: String?,
    val created_at: String
)

@Serializable
data class TransactionModel(
    val id: String,
    val amount: Int,
    val description: String
)

//splitModel
@Serializable
data class FlatCardModel(val id: String,val groupName: String, val paid_by: String, val owed_amount: String)