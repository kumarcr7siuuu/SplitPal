package com.example.version1sp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.version1sp.data.CreateGroupRequest
import com.example.version1sp.data.Group
import com.example.version1sp.data.GroupDataInput
import com.example.version1sp.data.LoginRequest
import com.example.version1sp.data.LoginResponse
import com.example.version1sp.data.Transaction
import com.example.version1sp.data.FlatCard
import com.example.version1sp.data.NetworkModule
import com.example.version1sp.data.SignupRequest
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    var groups by mutableStateOf<List<Group>>(emptyList())
    var isLoading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var currentUser by mutableStateOf<LoginResponse?>(null)

    private val api = NetworkModule.api

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                // Assuming username is not strictly needed for login request if backend only uses email/pass,
                // or we pass email as username.
                val response = api.login(LoginRequest(userName = "demo", email = email, password = pass))
                currentUser = response
                println(response)
                NetworkModule.setToken(response.secureToken ?: "") 
                fetchGroups()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                error = "Login failed: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun signup(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                // Using email as username since UI doesn't have a specific field for it
                val response = api.signup(SignupRequest(email, email, pass))
                println("client called")
                // Optionally auto-login here or just let the user login

                onSuccess()
            } catch (e: Exception) {
                error = "Signup failed: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    var debts by mutableStateOf<List<FlatCard>>(emptyList())

    fun fetchDebts() {
        viewModelScope.launch {
            try {
                // ID is handled by token
                api.getDebts("507f1f77bcf86cd799439011") 
            } catch (e: Exception) {
                error = "Failed to fetch debts: ${e.message}"
            }
        }
    }

    var transactions by mutableStateOf<List<Transaction>>(emptyList())

    fun fetchTransactions() {
        viewModelScope.launch {
            try {
                transactions = api.getAllTransactions()
            } catch (e: Exception) {
                // Log error or handle it
                println("Failed to fetch transactions: ${e.message}")
            }
        }
    }

    fun fetchGroups() {
        viewModelScope.launch {
            try {
                groups = api.getUserGroups()
                // Auto fetch debts for demo
                val response = api.getDebts("507f1f77bcf86cd799439011") 
                debts = response
                fetchTransactions() // Fetch transactions as well
            } catch (e: Exception) {
                error = "Failed to fetch data: ${e.message}"
            }
        }
    }

    fun createGroup(name: String, desc: String) {
        viewModelScope.launch {
            try {
                api.createGroup("me", CreateGroupRequest(GroupDataInput(name, desc), emptyList()))
                fetchGroups()
            } catch (e: Exception) {
                error = "Create Group failed: ${e.message}"
            }
        }
    }
}
