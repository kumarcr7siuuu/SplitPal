package com.example.version1sp.data

/**
 * Represents the authentication state of the app.
 */
enum class AuthState {
    LOADING,        // Checking stored tokens
    AUTHENTICATED,  // User is logged in
    UNAUTHENTICATED // User needs to login
}
