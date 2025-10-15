package com.example.libros.data.model

import com.google.gson.annotations.SerializedName

data class SignupRequest(
    @SerializedName("name")
    val name: String,
    @SerializedName("apellido")
    val apellido: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

