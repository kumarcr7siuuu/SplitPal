package com.example.version1sp

//import org.bson.types.ObjectId
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.version1sp.data.AuthState
import com.example.version1sp.data.ChatTimeline
import com.example.version1sp.data.CreateGroupRequest
import com.example.version1sp.data.GroupDataInput
import com.example.version1sp.data.GroupMemberInfo
import com.example.version1sp.data.LoginRequest
import com.example.version1sp.data.LoginResponse
import com.example.version1sp.data.NetworkModule
import com.example.version1sp.data.SignupRequest
import com.example.version1sp.data.TokenManager
import com.example.version1sp.data.DashboardScreen
import com.example.version1sp.data.GraphQLRequest
import com.example.version1sp.data.TimelineChat
import com.example.version1sp.data.TimelineRepository
import com.example.version1sp.data.local.AppDatabase
import com.example.version1sp.data.EditSplitRequest
import com.example.version1sp.data.EditTransactionRequest
import com.example.version1sp.data.GroupDueItem
import com.example.version1sp.ui.theme.NewGroup.member
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class MainViewModel : ViewModel() {
    var isLoading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var currentUser by mutableStateOf<LoginResponse?>(null)
    var dashboardData by mutableStateOf<DashboardScreen?>(null)
//    var ChatTimelineData by mutableStateOf<ChatTimeline>(null)
    var contacts by mutableStateOf<List<com.example.version1sp.data.UserContact>>(emptyList())
    var groupname by mutableStateOf<String?>(null)

    // State for "See All" screens
    var userGroups by mutableStateOf<List<com.example.version1sp.data.Group>>(emptyList())
    var allUserGroups by mutableStateOf<List<com.example.version1sp.data.UserGroupInfo>>(emptyList())
    var transactionContacts by mutableStateOf<List<com.example.version1sp.data.UserContact>>(emptyList())
    
    // Group members fetched via dedicated endpoint
    var groupMembers by mutableStateOf<List<GroupMemberInfo>>(emptyList())

    // Pay Dues state
    var groupDues by mutableStateOf<List<GroupDueItem>>(emptyList())
    var isDuesLoading by mutableStateOf(false)
    
    // Timeline state for group chat
    var groupTimeline by mutableStateOf<List<TimelineChat>>(emptyList())
    // Timeline state for P2P chat
    var p2pTimeline by mutableStateOf<List<TimelineChat>>(emptyList())
    
    var timelineHasMore by mutableStateOf(false)
    var currentTimelinePage by mutableStateOf(0)
    var selectedGroupId by mutableStateOf<String?>(null)
    
    // Authentication state for app startup
    var authState by mutableStateOf(AuthState.LOADING)
        private set

    private val api = NetworkModule.api
    private var timelineRepository: TimelineRepository? = null
    
    /**
     * Initialize the database and repository. Must be called from Activity/Application context.
     */
    fun initDatabase(context: Context) {
        if (timelineRepository == null) {
            val database = AppDatabase.getInstance(context)
            timelineRepository = TimelineRepository(api, database)
        }
    }

    // ... (Login/Signup/CreateGroup methods unchanged) ...
    
    fun fetchUserGroups() {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                userGroups = api.getUserGroups()
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to fetch groups: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun fetchAllUserGroups() {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                allUserGroups = api.getAllGroupByUserId()
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to fetch groups: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun fetchTransactionContacts() {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                transactionContacts = api.getContacts()
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to fetch contacts: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun fetchGroupMembers(groupId: String) {
        viewModelScope.launch {
            try {
                groupMembers = api.getGroupMembers(groupId)
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to fetch group members: ${e.message}"
            }
        }
    }

    /**
     * Admin-only: kick a member from the group by their phone number.
     * Optimistically updates the member list immediately, then verifies with API.
     */
    fun kickMember(groupId: String, phoneNumber: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            // Find the member to remove for optimistic update
            val memberToRemoveIndex = groupMembers.indexOfFirst { it.phoneNumber == phoneNumber }
            
            // Optimistically remove the member from the list
            val originalMembers = groupMembers.toList() // Keep a copy for potential rollback
            if (memberToRemoveIndex != -1) {
                val updatedGroupMemberList = groupMembers.toMutableList()
                    updatedGroupMemberList.removeAt(memberToRemoveIndex)
                groupMembers=updatedGroupMemberList
            }
            
            try {
                // URL-encode '+' in phone numbers to avoid path ambiguity
//                val encodedPhone = phoneNumber.replace("+", "%2B")
                api.kickMember(groupId, phoneNumber)
                // Verify the update by fetching fresh data (optional, but ensures consistency)
                groupMembers = api.getGroupMembers(groupId)
                onSuccess()
            } catch (e: Exception) {
                // Rollback optimistic update on failure
//                groupMembers
                groupMembers = originalMembers
                e.printStackTrace()
                error = "Failed to kick member: ${e.message}"
            }
        }
    }

    /** Fetch all unpaid dues for the current user in the given group. */
    fun fetchGroupDues(groupId: String) {
        viewModelScope.launch {
            isDuesLoading = true
            try {
                groupDues = api.getGroupDues(groupId)
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to fetch dues: ${e.message}"
            } finally {
                isDuesLoading = false
            }
        }
    }
    
    fun fetchGroupTimeline(groupId: String, forceRefresh: Boolean = false) {
        selectedGroupId = groupId
        if (forceRefresh) {
            currentTimelinePage = 0
            // DO NOT clear groupTimeline immediately — let the cache display first!
        }
        
        viewModelScope.launch {
            try {
                val page = if (forceRefresh) 0 else currentTimelinePage
                
                // 1. INSTANT CACHE LOAD: Show offline data immediately if we are on the first page
                if (page == 0) {
                    timelineRepository?.getCachedTimeline(groupId)?.let { cachedItems ->
                        if (cachedItems.isNotEmpty()) {
                            groupTimeline = cachedItems
                        }
                    }
                }
                
                // 2. NETWORK FETCH: Fetch fresh data and cache it locally
                val result = timelineRepository?.getGroupTimeline(groupId, page, 20)
                
                if (result != null && result.isSuccess) {
                    val response = result.getOrNull()!!
                    
                    if (forceRefresh || page == 0) {
                       groupTimeline = response.content
                    } else {
                       groupTimeline = groupTimeline + response.content
                    }
                    
                    timelineHasMore = response.hasMore
                    if (response.hasMore) {
                        currentTimelinePage++
                    }
                } else if (result?.isFailure == true) {
                    // Only throw error if we completely failed AND had no cache
                    if (groupTimeline.isEmpty()) {
                        error = "Failed to fetch group timeline: ${result.exceptionOrNull()?.message}"
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (groupTimeline.isEmpty()) {
                    error = "Failed to fetch group timeline: ${e.message}"
                }
            }
        }
    }
    
    fun fetchP2PTimeline(targetUserId: String, forceRefresh: Boolean = false) {
        if (forceRefresh) {
            currentTimelinePage = 0
            p2pTimeline = emptyList()
        }
        
        viewModelScope.launch {
            try {
                val page = if (forceRefresh) 0 else currentTimelinePage
                val response = api.getTimeline(targetUserId, page, 20)
                
                if (forceRefresh || page == 0) {
                   p2pTimeline = response.content
                } else {
                   p2pTimeline = p2pTimeline + response.content
                }
                 timelineHasMore = response.hasMore
                if (response.hasMore) {
                    currentTimelinePage++
                }
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to fetch P2P timeline: ${e.message}"
            }
        }
    }
    
    // ... rest of class ...


    fun login(phoneNumber: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                // Login with phone number and password only
                val response = api.login(LoginRequest(phoneNumber = phoneNumber, password = pass))
                currentUser = response
                // Store both access and refresh tokens
                TokenManager.setTokens(response.secureToken, response.refreshToken)
                TokenManager.setPhoneNumber(phoneNumber)
                // Update auth state to authenticated
                authState = AuthState.AUTHENTICATED
                // Fetch dashboard data after login - FORCE REFRESH to ensure we get new data
                fetchDashboard(forceRefresh = true)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Login failed: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun signup(userName: String, phoneNumber: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                // Using phone number instead of email738062
                val response = api.signup(SignupRequest(userName = userName, phoneNumber = phoneNumber, password = pass))
                
                // Store tokens from response
                TokenManager.setTokens(response.token, response.refreshToken)
                TokenManager.setPhoneNumber(phoneNumber)
                // Update auth state
                authState = AuthState.AUTHENTICATED
                
                // Fetch dashboard data
                fetchDashboard(forceRefresh = true)

                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Signup failed: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Creates a new group with the given name and description.
     * The current user is automatically added as a member (admin).
     * @param memberIds - IDs of selected members (excluding current user, who is added automatically)
     */
    fun createGroup(name: String, desc: String, memberIds: List<String> = emptyList()) {
        viewModelScope.launch {
            try {
                // Current user is automatically included by the backend as admin
                // We only need to pass the additional members
                api.createGroup(CreateGroupRequest(GroupDataInput(name, desc), memberIds))
                // Refresh dashboard data to show the new group
                fetchDashboard(forceRefresh = true)
            } catch (e: Exception) {
                error = "Create Group failed: ${e.message}"
            }
        }
    }

    fun createTransaction(
        amount: Int, 
        payedToName: String, 
        payedToPhoneNumber: String, 
        groupId: String?, 
        involvedUser: List<com.example.version1sp.data.SplitModel>? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                val request = com.example.version1sp.data.CreateTransactionRequest(
                    amount = amount,
                    to = com.example.version1sp.data.PayedTo(
                        name = payedToName,
                        phoneNumber = payedToPhoneNumber, // Pass the phone number
                        id = null // Phone number is NOT a valid ObjectId, so we send null. 
                        // Backend likely expects null for external contacts or uses name.
                    ),
                    groupId = groupId,
                    involvedUser = involvedUser
                )
                val response = api.createTransaction(request)
                // Store the new transaction's ID so SplitConfigScreen can assign a group to it
                selectedTransactionId = response.id?.toString()
                onSuccess()
                // Refresh dashboard to show new transaction
                fetchDashboard(forceRefresh = true)
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Transaction failed: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    


    /**
     * Fetches dashboard data via GraphQL query.
     * This is the ONLY source of dashboard data - no REST fallbacks.
     */
    /**
     * Fetches dashboard data via GraphQL query.
     * This is the ONLY source of dashboard data - no REST fallbacks.
     * @param forceRefresh If true, forces a network call even if data exists.
     */
    fun fetchDashboard(forceRefresh: Boolean = false) {
        if (!forceRefresh && dashboardData != null) {
            return
        }

        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                val query = """
                    query {
                        dashboard(userNumber:"${TokenManager.getPhoneNumber()}") {
                            FlatcardList {
                                transaction_id
                                group_name
                                Initiator_name
                                Amount
                            }
                            groupList {
                                id
                                name
                            }
                            individuals {
                                target_user
                                target_user_name
                            }
                            recent_transaction {
                                id
                                payed_to_name
                                group_name
                                amount
                                time
                                status
                            }
                        }
                    }
                """.trimIndent()
                
                val response = api.graphql(GraphQLRequest(query = query))
                
                if (response.errors != null && response.errors.isNotEmpty()) {
                    error = "Dashboard error: ${response.errors.first().message}"
                } else {
                    dashboardData = response.data?.dashboard
                }
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to fetch dashboard: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }


    


    /**
     * Fetches the list of contacts from the device's local contact list.
     * Requires READ_CONTACTS permission to be granted.
     * @param context Application context needed for ContentResolver access.
     */
    fun fetchContacts(context: Context) {
        viewModelScope.launch {
            try {
                val deviceContacts = withContext(Dispatchers.IO) {
                    com.example.version1sp.ui.theme.NewGroup.ContactHelper.getContacts(context)
                }
                // Map to UserContact format for compatibility
                contacts = deviceContacts.map { member ->
                    com.example.version1sp.data.UserContact(
                        id = member.id,
                        name = member.name
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Check authentication status on app startup.
     * Validates stored token with the backend.
     */
    fun checkAuthOnStartup() {
        // Prevent re-running if we already have a definitive state
        if (authState == AuthState.AUTHENTICATED || authState == AuthState.UNAUTHENTICATED) {
            return
        }

        viewModelScope.launch {
            // Trust the local token for an instant app launch.
            // If the token is actually expired or invalid, the backend will return 401
            // upon the first real request (like fetchDashboard), 
            // and the app's Authenticator will handle logging out.
            if (TokenManager.hasValidToken()) {
                authState = AuthState.AUTHENTICATED
                fetchDashboard(forceRefresh = true)
            } else {
                authState = AuthState.UNAUTHENTICATED
            }
        }
    }

    /**
     * Logout the user - clears tokens and resets state.
     */
    fun logout() {
        viewModelScope.launch {
            timelineRepository?.clearAllData()
        }
        TokenManager.clearTokens()
        currentUser = null
        dashboardData = null
        groupTimeline = emptyList()
        selectedGroupId = null
        authState = AuthState.UNAUTHENTICATED
    }
    
    // ==================== TIMELINE FUNCTIONS ====================
    
    /**
     * Load next page of timeline (for infinite scroll).
     */
    fun loadMoreTimeline() {
        val groupId = selectedGroupId ?: return
        if (!timelineHasMore || isLoading) return
        fetchGroupTimeline(groupId)
    }
    
    /**
     * Exit group - clears local cached data for this group.
     */
    fun exitGroup(groupId: String) {
        viewModelScope.launch {
            timelineRepository?.clearGroupData(groupId)
            if (selectedGroupId == groupId) {
                groupTimeline = emptyList()
                selectedGroupId = null
            }
            // Optionally call API to leave group here
        }
    }
    
    /**
     * Clear timeline state when navigating away from group chat.
     */
    /**
     * Clear timeline state when navigating away from group chat.
     */
    fun clearTimelineState() {
        groupTimeline = emptyList()
        selectedGroupId = null
        currentTimelinePage = 0
        timelineHasMore = false
    }

    // ==================== TRANSACTION DETAILS ====================

    var transactionDetails by mutableStateOf<com.example.version1sp.data.TransactionDetailResponse?>(null)

    fun fetchTransactionDetails(transactionId: String) {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                transactionDetails = api.getTransactionDetails(transactionId)
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to load details: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // State for Payment Flow
    var selectedTransactionId by mutableStateOf<String?>(null)
    var selectedSplitId by mutableStateOf<String?>(null)

    fun markSplitAsPaid(transactionId: String, splitId: String) {
        viewModelScope.launch {
            try {
                // Status true means Paid
                val request = EditSplitRequest(transactionId, splitId, amount = null, status = true)
                api.editSplit(request)
                // Refresh details if open
                if (transactionDetails?.id == transactionId) {
                    fetchTransactionDetails(transactionId)
                }
                
                // Refresh group timeline if we are in a group to update the list item status
                if (selectedGroupId != null) {
                    fetchGroupTimeline(selectedGroupId!!, forceRefresh = true)
                }
            } catch (e: Exception) {
                error = "Failed to update split status: ${e.message}"
            }
        }
    }

    /**
     * Assigns an orphaned transaction to a group and splits the amount among members.
     * If customSplits is provided (from user-edited SplitConfigScreen), those are sent directly.
     * Otherwise, falls back to equal splitting among all group members.
     */
    fun onAssignTransactionToGroup(
        transactionId: String,
        groupId: String,
        amount: Int,
        customSplits: List<com.example.version1sp.data.SplitModel>? = null
    ) {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                selectedTransactionId = transactionId

                val splits = if (customSplits != null && customSplits.isNotEmpty()) {
                    // Use the user-edited splits directly
                    customSplits
                } else {
                    // Fallback: calculate equal splits from group members
                    val members = api.getGroupMembers(groupId)
                    if (members.isEmpty()) {
                        error = "Group has no members to split with"
                        return@launch
                    }
                    val splitAmount = amount / members.size
                    val remainder = amount % members.size

                    members.mapIndexed { index, member ->
                        com.example.version1sp.data.SplitModel(
                            id = null,
                            splitAmount = if (index == 0) splitAmount + remainder else splitAmount,
                            payedBy = member.phoneNumber.toString(),
                            owedBy = member.id ?: member.phoneNumber!!,
                            status = (member.phoneNumber == TokenManager.getPhoneNumber())
                        )
                    }
                }

                // Send update request with groupId and the split list
                val request = EditTransactionRequest(
                    transaction_id = transactionId,
                    group_id = groupId,
                    involvedUser = splits
                )
                api.editTransaction(request)
                
                // Refresh UI
                fetchDashboard(forceRefresh = true)
                fetchTransactionDetails(transactionId)
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to assign group id to the transaction : ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }


    /**
     * Removes group association from a transaction when all members are deselected.
     * Sets group_id to null and involvedUser to empty, making it a normal P2P transaction.
     */
    fun removeGroupFromTransaction(transactionId: String) {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                val request = EditTransactionRequest(
                    transaction_id = transactionId,
                    group_id = null,
                    involvedUser = emptyList()
                )
                api.editTransaction(request)

                // Refresh UI
                fetchDashboard(forceRefresh = true)
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to remove group from transaction: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateSplitAmounts(
        transactionId: String,
        updatedSplits: List<com.example.version1sp.data.SplitDetail>,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                updatedSplits.forEach { split ->
                    api.editSplit(
                        EditSplitRequest(
                            transactionId = transactionId,
                            splitId       = split.splitId,
                            amount        = split.amount,
                            status        = null   // preserve existing paid status
                        )
                    )
                }
                fetchTransactionDetails(transactionId)  // refresh screen state
                onDone()
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Failed to update splits: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun clearTransactionDetails() {
        transactionDetails = null
        error = null
    }

//    ================ Group fetching =================

    fun fectchAllGroup(){

    }


}
