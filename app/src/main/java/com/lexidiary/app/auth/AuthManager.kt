package com.lexidiary.app.auth

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthManager(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    
    private val _isLoggedIn = MutableStateFlow(checkIfLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
    
    private val _currentUser = MutableStateFlow(getCurrentUser())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    data class User(
        val email: String,
        val name: String? = null
    )
    
    fun login(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        Log.d(TAG, "Attempting login for email: $email")
        
        // Validate inputs
        when {
            email.isEmpty() -> {
                onError("Email is required")
                return
            }
            password.isEmpty() -> {
                onError("Password is required")
                return
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                onError("Please enter a valid email address")
                return
            }
            password.length < 6 -> {
                onError("Password must be at least 6 characters")
                return
            }
        }
        
        // TODO: Replace with actual authentication logic (Firebase, etc.)
        // For now, simulate successful login
        val user = User(email = email)
        saveUserSession(user)
        _isLoggedIn.value = true
        _currentUser.value = user
        Log.d(TAG, "Login successful for user: $email")
        onSuccess()
    }
    
    fun signup(name: String, email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        Log.d(TAG, "Attempting signup for email: $email, name: $name")
        
        // Validate inputs
        when {
            name.isEmpty() -> {
                onError("Name is required")
                return
            }
            email.isEmpty() -> {
                onError("Email is required")
                return
            }
            password.isEmpty() -> {
                onError("Password is required")
                return
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                onError("Please enter a valid email address")
                return
            }
            password.length < 6 -> {
                onError("Password must be at least 6 characters")
                return
            }
            !password.any { it.isUpperCase() } -> {
                onError("Password must contain at least one uppercase letter")
                return
            }
            !password.any { it.isDigit() } -> {
                onError("Password must contain at least one number")
                return
            }
        }
        
        // TODO: Replace with actual signup logic (Firebase, etc.)
        // For now, simulate successful signup with email verification
        val user = User(email = email, name = name)
        saveUserSession(user)
        _isLoggedIn.value = true
        _currentUser.value = user
        Log.d(TAG, "Signup successful for user: $email")
        onSuccess()
    }
    
    fun sendPasswordResetEmail(email: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        Log.d(TAG, "Sending password reset email to: $email")
        
        // Validate email
        if (email.isEmpty()) {
            onError("Email is required")
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            onError("Please enter a valid email address")
            return
        }
        
        // TODO: Replace with actual password reset logic (Firebase, etc.)
        // For now, simulate successful email send
        Log.d(TAG, "Password reset email sent to: $email")
        onSuccess()
    }
    
    fun logout() {
        Log.d(TAG, "Logging out user")
        clearUserSession()
        _isLoggedIn.value = false
        _currentUser.value = null
    }
    
    // For testing purposes - clear authentication state
    fun clearAuthState() {
        Log.d(TAG, "Clearing authentication state")
        clearUserSession()
        _isLoggedIn.value = false
        _currentUser.value = null
    }
    
    private fun checkIfLoggedIn(): Boolean {
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)
        Log.d(TAG, "Checking login state: $isLoggedIn")
        return isLoggedIn
    }
    
    private fun getCurrentUser(): User? {
        val email = prefs.getString("user_email", null)
        val name = prefs.getString("user_name", null)
        
        val user = if (email != null) {
            User(email = email, name = name)
        } else {
            null
        }
        Log.d(TAG, "Getting current user: $user")
        return user
    }
    
    private fun saveUserSession(user: User) {
        Log.d(TAG, "Saving user session: $user")
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("user_email", user.email)
            .putString("user_name", user.name)
            .apply()
    }
    
    private fun clearUserSession() {
        Log.d(TAG, "Clearing user session")
        prefs.edit()
            .clear()
            .apply()
    }
    
    companion object {
        private const val TAG = "AuthManager"
        
        @Volatile
        private var INSTANCE: AuthManager? = null
        
        fun getInstance(context: Context): AuthManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AuthManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
