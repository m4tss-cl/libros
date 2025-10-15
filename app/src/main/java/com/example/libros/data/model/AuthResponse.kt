package com.example.libros.data.model

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("authToken")
    val authToken: String
)

