package com.example.libros.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.libros.data.api.RetrofitClient
import com.example.libros.data.api.AuthService
import com.example.libros.data.api.TokenManager
import com.example.libros.data.model.SignupRequest
import com.example.libros.databinding.ActivitySignupBinding
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding
    private lateinit var authService: AuthService
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)
        authService = RetrofitClient.getAuthRetrofit(this).create(AuthService::class.java)

        setupListeners()
    }

    private fun setupListeners() {
        binding.buttonSignup.setOnClickListener {
            val name = binding.editTextName.text.toString()
            val apellido = binding.editTextApellido.text.toString()
            val email = binding.editTextEmail.text.toString()
            val password = binding.editTextPassword.text.toString()

            if (name.isEmpty() || apellido.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            signup(name, apellido, email, password)
        }

        binding.buttonGoToLogin.setOnClickListener {
            finish()
        }
    }

    private fun signup(name: String, apellido: String, email: String, password: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.buttonSignup.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = authService.signup(SignupRequest(name, apellido, email, password))

                binding.progressBar.visibility = View.GONE
                binding.buttonSignup.isEnabled = true

                if (response.isSuccessful && response.body() != null) {
                    val token = response.body()!!.authToken
                    tokenManager.saveToken(token)
                    Toast.makeText(this@SignupActivity, "Registro exitoso", Toast.LENGTH_SHORT).show()
                    navigateToHome()
                } else {
                    Toast.makeText(this@SignupActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.buttonSignup.isEnabled = true
                Toast.makeText(this@SignupActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
