package com.example.libros.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.libros.data.api.AuthService
import com.example.libros.data.api.RetrofitClient
import com.example.libros.data.api.TokenManager
import com.example.libros.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var tokenManager: TokenManager
    private lateinit var authService: AuthService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)
        authService = RetrofitClient.getAuthRetrofit(this).create(AuthService::class.java)

        // Verificar si ya está logueado
        if (tokenManager.isLoggedIn()) {
            navigateToHome()
        } else {
            setupUI()
        }
    }

    private fun setupUI() {
        // Configurar la interfaz para login/signup
        binding.buttonLogin.setOnClickListener {
            navigateToHome()
        }

        binding.buttonSignup.setOnClickListener {
            navigateToHome()
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
