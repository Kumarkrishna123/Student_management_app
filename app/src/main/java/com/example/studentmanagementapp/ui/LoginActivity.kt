
package com.example.studentmanagementapp.ui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentmanagementapp.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("StudentAppPrefs", MODE_PRIVATE)

        // Check if user is already logged in
        if (isUserLoggedIn()) {
            navigateToDashboard()
            return
        }

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (validateInputs(email, password)) {
                performLogin(email, password)
            }
        }

        binding.btnSignUp.setOnClickListener {
            // Navigate to SignUp Activity
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Forgot Password feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        binding.tvGuestMode.setOnClickListener {
            // Navigate to Dashboard without login
            navigateToDashboard()
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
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

        return true
    }

    private fun performLogin(email: String, password: String) {
        showLoading(true)

        // Simulate network delay
        binding.root.postDelayed({
            // Check if user is registered
            val registeredEmail = sharedPreferences.getString("user_email", null)
            val registeredPassword = sharedPreferences.getString("user_password", null)
            val registeredName = sharedPreferences.getString("user_name", null)

            if (registeredEmail != null && registeredEmail == email && registeredPassword == password) {
                // Login successful
                saveLoginSession(email, registeredName ?: "User")

                showLoading(false)
                Toast.makeText(this, "Welcome back, $registeredName!", Toast.LENGTH_SHORT).show()
                navigateToDashboard()
            } else if (registeredEmail == null) {
                // No user registered, allow any email to login
                saveLoginSession(email, email.substringBefore("@"))

                showLoading(false)
                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                navigateToDashboard()
            } else {
                // Wrong credentials
                showLoading(false)
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
            }
        }, 1500)
    }

    private fun saveLoginSession(email: String, name: String) {
        sharedPreferences.edit().apply {
            putBoolean("is_logged_in", true)
            putString("logged_in_email", email)
            putString("logged_in_name", name)
            apply()
        }
    }

    private fun isUserLoggedIn(): Boolean {
        return sharedPreferences.getBoolean("is_logged_in", false)
    }

    private fun navigateToDashboard() {
        startActivity(Intent(this, StudentListActivity::class.java))
        finish()
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnLogin.isEnabled = false
            binding.btnSignUp.isEnabled = false
        } else {
            binding.progressBar.visibility = View.GONE
            binding.btnLogin.isEnabled = true
            binding.btnSignUp.isEnabled = true
        }
    }
}