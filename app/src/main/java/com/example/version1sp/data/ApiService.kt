package com.example.version1sp.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    // User / Auth
    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): User

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): LoginResponse

    @GET("auth/validate")
    suspend fun validateToken(): LoginResponse

    @GET("users/allGroups")
    suspend fun getUserGroups(): List<Group>

    @GET("users/contacts")
    suspend fun getContacts(): List<UserContact>

    @GET("groups/allgroup")
    suspend fun getAllGroupByUserId(): List<UserGroupInfo>

    // Groups
    @POST("groups/newgroup")
    suspend fun createGroup(@Body request: CreateGroupRequest): Group

    @GET("groups/{groupId}/members")
    suspend fun getGroupMembers(
        @Path("groupId") groupId: String
    ): List<GroupMemberInfo>

    /** Admin-only: remove a member from a group by phone number. */
    @DELETE("groups/{groupId}/members/{phoneNumber}")
    suspend fun kickMember(
        @Path("groupId") groupId: String,
        @Path("phoneNumber", encoded = true) phoneNumber: String
    )

    // Transactions (Per Manual: /transaction/...)
    @GET("transaction/{transactionId}")
    suspend fun getTransactionDetails(@Path("transactionId") transactionId: String): TransactionDetailResponse

    @POST("transaction/create")
    suspend fun createTransaction(@Body request: CreateTransactionRequest): TransactionModel

    @retrofit2.http.PATCH("transaction/edit")
    suspend fun editTransaction(@Body request: EditTransactionRequest): TransactionModel

    @retrofit2.http.PATCH("transaction/split")
    suspend fun editSplit(@Body request: EditSplitRequest): TransactionModel

    // Timeline (Paginated chat/transaction history)
    @GET("timeline/{targetUserId}")
    suspend fun getTimeline(
        @Path("targetUserId") targetUserId: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PaginatedTimelineResponse

    // Group Timeline (Chat history for a group)
    @GET("timeline/group/{groupId}")
    suspend fun getGroupTimeline(
        @Path("groupId") groupId: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PaginatedTimelineResponse

    // GraphQL (Dashboard)
    @POST("graphql")
    suspend fun graphql(@Body request: GraphQLRequest): GraphQLResponse<DashboardData>

    // GraphQL (Chat Timeline)
    @POST("graphql")
    suspend fun graphqlChat(@Body request: GraphQLRequest): GraphQLResponse<ChatTimeline>

    /** Returns all unpaid splits for the authenticated user in the given group. */
    @GET("transaction/group/{groupId}/dues")
    suspend fun getGroupDues(
        @Path("groupId") groupId: String
    ): List<GroupDueItem>
}
