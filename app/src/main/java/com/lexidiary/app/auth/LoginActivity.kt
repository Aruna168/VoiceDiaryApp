package com.lexidiary.app.auth

import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView
import com.lexidiary.app.MainActivity
import com.lexidiary.app.R

class LoginActivity : AppCompatActivity() {
    
    private lateinit var emailLayout: TextInputLayout
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var loginButton: MaterialButton
    private lateinit var signupLink: MaterialTextView
    private lateinit var passwordToggleButton: MaterialButton
    private lateinit var forgotPasswordLink: MaterialTextView
    
    private lateinit var authManager: AuthManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        
        authManager = AuthManager.getInstance(this)
        
        initializeViews()
        setupListeners()
        setupValidation()
    }
    
    private fun initializeViews() {
        emailLayout = findViewById(R.id.emailLayout)
        emailEditText = findViewById(R.id.emailEditText)
        passwordLayout = findViewById(R.id.passwordLayout)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        signupLink = findViewById(R.id.signupLink)
        passwordToggleButton = findViewById(R.id.passwordToggleButton)
        forgotPasswordLink = findViewById(R.id.forgotPasswordLink)
    }
    
    private fun setupListeners() {
        // Login button click
        loginButton.setOnClickListener {
            if (validateForm()) {
                performLogin()
            }
        }
        
        // Sign up link click
        signupLink.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
        
        // Forgot password link click
        forgotPasswordLink.setOnClickListener {
            showForgotPasswordDialog()
        }
        
        // Password toggle
        passwordToggleButton.setOnClickListener {
            togglePasswordVisibility()
        }
        
        // Real-time validation
        emailEditText.addTextChangedListener {
            validateEmail()
        }
        
        passwordEditText.addTextChangedListener {
            validatePassword()
        }
    }
    
    private fun setupValidation() {
        // Enable button by default
        loginButton.isEnabled = true
    }
    
    private fun validateForm(): Boolean {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString()
        
        // Simple validation - just check if fields are not empty
        val isValid = email.isNotEmpty() && password.isNotEmpty()
        
        // Enable button if both fields have content
        loginButton.isEnabled = isValid
        
        return isValid
    }
    
    private fun validateEmail(): Boolean {
        val email = emailEditText.text.toString().trim()
        
        return when {
            email.isEmpty() -> {
                emailLayout.error = "Email is required"
                false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                emailLayout.error = "Please enter a valid email address"
                false
            }
            else -> {
                emailLayout.error = null
                true
            }
        }
    }
    
    private fun validatePassword(): Boolean {
        val password = passwordEditText.text.toString()
        
        return when {
            password.isEmpty() -> {
                passwordLayout.error = "Password is required"
                false
            }
            password.length < 6 -> {
                passwordLayout.error = "Password must be at least 6 characters"
                false
            }
            else -> {
                passwordLayout.error = null
                true
            }
        }
    }
    
    private fun togglePasswordVisibility() {
        val isPasswordVisible = passwordEditText.transformationMethod == null
        
        if (isPasswordVisible) {
            passwordEditText.transformationMethod = PasswordTransformationMethod.getInstance()
            passwordToggleButton.text = "Show"
        } else {
            passwordEditText.transformationMethod = null
            passwordToggleButton.text = "Hide"
        }
        
        // Move cursor to end
        passwordEditText.setSelection(passwordEditText.text?.length ?: 0)
    }
    
    private fun performLogin() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString()
        
        // Show loading state
        loginButton.isEnabled = false
        loginButton.text = "Logging in..."
        
        authManager.login(
            email = email,
            password = password,
            onSuccess = {
                // Navigate to MainActivity
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            },
            onError = { errorMessage ->
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                loginButton.isEnabled = true
                loginButton.text = "Login"
            }
        )
    }
    
    /**
     * Show forgot password dialog
     */
    private fun showForgotPasswordDialog() {
        val emailInput = TextInputEditText(this)
        emailInput.hint = "Enter your email"
        emailInput.inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        
        AlertDialog.Builder(this)
            .setTitle("Reset Password")
            .setMessage("Enter your email address and we'll send you a password reset link.")
            .setView(emailInput)
            .setPositiveButton("Send") { _, _ ->
                val email = emailInput.text.toString().trim()
                authManager.sendPasswordResetEmail(
                    email = email,
                    onSuccess = {
                        Toast.makeText(this, "Password reset link sent to $email", Toast.LENGTH_LONG).show()
                    },
                    onError = { errorMessage ->
                        Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
