package com.example.libros.data.repository

import android.content.Context
import com.example.libros.data.api.AuthService
import com.example.libros.data.api.RetrofitClient
import com.example.libros.data.model.LoginRequest
import com.example.libros.data.model.SignupRequest

class AuthRepository(private val context: Context) {
    private val authService: AuthService = RetrofitClient.getAuthRetrofit(context).create(AuthService::class.java)
    private val sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = authService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val token = response.body()!!.authToken
                saveToken(token)
                Result.success(token)
            } else {
                Result.failure(Exception("Error en el login: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signup(name: String, apellido: String, email: String, password: String): Result<String> {
        return try {
            val response = authService.signup(SignupRequest(name, apellido, email, password))
            if (response.isSuccessful && response.body() != null) {
                val token = response.body()!!.authToken
                saveToken(token)
                Result.success(token)
            } else {
                Result.failure(Exception("Error en el registro: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMe() = try {
        val response = authService.getMe()
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            Result.failure(Exception("Error al obtener usuario: ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun saveToken(token: String) {
        sharedPreferences.edit().putString("auth_token", token).apply()
    }

    fun getToken(): String? {
        return sharedPreferences.getString("auth_token", null)
    }

    fun clearToken() {
        sharedPreferences.edit().remove("auth_token").apply()
    }

    fun isLoggedIn(): Boolean {
        return getToken() != null
    }
}

