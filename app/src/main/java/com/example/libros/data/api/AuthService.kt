package com.example.libros.data.api

import com.example.libros.data.model.AuthResponse
import com.example.libros.data.model.LoginRequest
import com.example.libros.data.model.SignupRequest
import com.example.libros.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthService {
    @POST("/auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<AuthResponse>

    @POST("/auth/signup")
    suspend fun signup(@Body signupRequest: SignupRequest): Response<AuthResponse>

    @GET("/auth/me")
    suspend fun getMe(): Response<User>
}

