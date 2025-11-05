
package com.example.studentmanagementapp.ui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentmanagementapp.databinding.ActivitySignUpBinding

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("StudentAppPrefs", MODE_PRIVATE)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnSignUp.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (validateInputs(fullName, email, password, confirmPassword)) {
                performSignUp(fullName, email, password)
            }
        }

        binding.tvHaveAccount.setOnClickListener {
            // Go back to Login Activity
            finish()
        }
    }

    private fun validateInputs(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {

        // Validate Full Name
        if (fullName.isEmpty()) {
            binding.tilFullName.error = "Full name is required"
            binding.etFullName.requestFocus()
            return false
        } else if (fullName.length < 3) {
            binding.tilFullName.error = "Name must be at least 3 characters"
            binding.etFullName.requestFocus()
            return false
        } else {
            binding.tilFullName.error = null
        }

        // Validate Email
        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            binding.etEmail.requestFocus()
            return false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Please enter valid email"
            binding.etEmail.requestFocus()
            return false
        } else {
            binding.tilEmail.error = null
        }

        // Validate Password
        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            binding.etPassword.requestFocus()
            return false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            binding.etPassword.requestFocus()
            return false
        } else {
            binding.tilPassword.error = null
        }

        // Validate Confirm Password
        if (confirmPassword.isEmpty()) {
            binding.tilConfirmPassword.error = "Please confirm password"
            binding.etConfirmPassword.requestFocus()
            return false
        } else if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            binding.etConfirmPassword.requestFocus()
            return false
        } else {
            binding.tilConfirmPassword.error = null
        }

        return true
    }

    private fun performSignUp(fullName: String, email: String, password: String) {
        // Check if email already registered
        val existingEmail = sharedPreferences.getString("user_email", null)

        if (existingEmail != null && existingEmail == email) {
            Toast.makeText(this, "Email already registered! Please login.", Toast.LENGTH_LONG).show()
            return
        }

        // Save user data
        sharedPreferences.edit().apply {
            putString("user_name", fullName)
            putString("user_email", email)
            putString("user_password", password)
            apply()
        }

        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()

        // Navigate back to Login
        finish()
    }
}