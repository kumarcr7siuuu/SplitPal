package com.example.version1sp.data

import retrofit2.http.Body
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

    @GET("users/allGroups")
    suspend fun getUserGroups(): List<Group>

    // Groups
    @POST("groups/{adminId}/newgroup")
    suspend fun createGroup(
        @Path("adminId") adminId: String,
        @Body request: CreateGroupRequest
    ): Group

    // Transactions
    @GET("alltransac")
    suspend fun getAllTransactions(): List<Transaction>

//    flatcardApi
    @GET("users/involSplit")
    suspend fun getDebts(@Query("id") userId: String): List<FlatCard>

    @POST("groupsActivity/transWhilePay")
    suspend fun addTransactionWhilePaying(@Body request: GroupActivityWhilePaymentRequest): Transaction

    @retrofit2.http.PUT("groupsActivity/{transactionId}/updateSplit")
    suspend fun updateSplit(
        @Path("transactionId") transactionId: String,
        @Body request: UpdateSplitRequest
    ): retrofit2.Response<Unit>
}
