package com.lexidiary.app.auth

import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView
import com.lexidiary.app.MainActivity
import com.lexidiary.app.R

class SignupActivity : AppCompatActivity() {
    
    private lateinit var nameLayout: TextInputLayout
    private lateinit var nameEditText: TextInputEditText
    private lateinit var emailLayout: TextInputLayout
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var confirmPasswordLayout: TextInputLayout
    private lateinit var confirmPasswordEditText: TextInputEditText
    private lateinit var signupButton: MaterialButton
    private lateinit var loginLink: MaterialTextView
    private lateinit var passwordToggleButton: MaterialButton
    private lateinit var confirmPasswordToggleButton: MaterialButton
    
    private lateinit var authManager: AuthManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)
        
        authManager = AuthManager.getInstance(this)
        
        initializeViews()
        setupListeners()
        setupValidation()
    }
    
    private fun initializeViews() {
        nameLayout = findViewById(R.id.nameLayout)
        nameEditText = findViewById(R.id.nameEditText)
        emailLayout = findViewById(R.id.emailLayout)
        emailEditText = findViewById(R.id.emailEditText)
        passwordLayout = findViewById(R.id.passwordLayout)
        passwordEditText = findViewById(R.id.passwordEditText)
        confirmPasswordLayout = findViewById(R.id.confirmPasswordLayout)
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText)
        signupButton = findViewById(R.id.signupButton)
        loginLink = findViewById(R.id.loginLink)
        passwordToggleButton = findViewById(R.id.passwordToggleButton)
        confirmPasswordToggleButton = findViewById(R.id.confirmPasswordToggleButton)
    }
    
    private fun setupListeners() {
        // Sign up button click
        signupButton.setOnClickListener {
            if (validateForm()) {
                performSignup()
            }
        }
        
        // Login link click
        loginLink.setOnClickListener {
            finish() // Go back to LoginActivity
        }
        
        // Password toggles
        passwordToggleButton.setOnClickListener {
            togglePasswordVisibility(passwordEditText, passwordToggleButton)
        }
        
        confirmPasswordToggleButton.setOnClickListener {
            togglePasswordVisibility(confirmPasswordEditText, confirmPasswordToggleButton)
        }
        
        // Real-time validation
        nameEditText.addTextChangedListener {
            validateName()
        }
        
        emailEditText.addTextChangedListener {
            validateEmail()
        }
        
        passwordEditText.addTextChangedListener {
            validatePassword()
            validateConfirmPassword()
        }
        
        confirmPasswordEditText.addTextChangedListener {
            validateConfirmPassword()
        }
    }
    
    private fun setupValidation() {
        // Enable button by default
        signupButton.isEnabled = true
    }
    
    private fun validateForm(): Boolean {
        val name = nameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString()
        val confirmPassword = confirmPasswordEditText.text.toString()
        
        // Simple validation - just check if all fields are not empty
        val isValid = name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty() && confirmPassword.isNotEmpty()
        
        // Enable button if all fields have content
        signupButton.isEnabled = isValid
        
        return isValid
    }
    
    private fun validateName(): Boolean {
        val name = nameEditText.text.toString().trim()
        
        return when {
            name.isEmpty() -> {
                nameLayout.error = "Name is required"
                false
            }
            name.length < 2 -> {
                nameLayout.error = "Name must be at least 2 characters"
                false
            }
            else -> {
                nameLayout.error = null
                true
            }
        }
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
            !password.any { it.isUpperCase() } -> {
                passwordLayout.error = "Password must contain at least one uppercase letter"
                false
            }
            !password.any { it.isDigit() } -> {
                passwordLayout.error = "Password must contain at least one number"
                false
            }
            else -> {
                passwordLayout.error = null
                true
            }
        }
    }
    
    private fun validateConfirmPassword(): Boolean {
        val password = passwordEditText.text.toString()
        val confirmPassword = confirmPasswordEditText.text.toString()
        
        return when {
            confirmPassword.isEmpty() -> {
                confirmPasswordLayout.error = "Please confirm your password"
                false
            }
            password != confirmPassword -> {
                confirmPasswordLayout.error = "Passwords do not match"
                false
            }
            else -> {
                confirmPasswordLayout.error = null
                true
            }
        }
    }
    
    private fun togglePasswordVisibility(editText: TextInputEditText, toggleButton: MaterialButton) {
        val isPasswordVisible = editText.transformationMethod == null
        
        if (isPasswordVisible) {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
            toggleButton.text = "Show"
        } else {
            editText.transformationMethod = null
            toggleButton.text = "Hide"
        }
        
        // Move cursor to end
        editText.setSelection(editText.text?.length ?: 0)
    }
    
    private fun performSignup() {
        val name = nameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString()
        
        // Show loading state
        signupButton.isEnabled = false
        signupButton.text = "Creating account..."
        
        authManager.signup(
            name = name,
            email = email,
            password = password,
            onSuccess = {
                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                
                // Navigate to MainActivity
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            },
            onError = { errorMessage ->
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                signupButton.isEnabled = true
                signupButton.text = "Sign Up"
            }
        )
    }
}
