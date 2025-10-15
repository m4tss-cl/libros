package com.example.libros.data.model

import com.google.gson.annotations.SerializedName

data class CreateBookResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("title")
    val title: String,
    @SerializedName("author")
    val author: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("price")
    val price: Double,
    @SerializedName("stock")
    val stock: Int,
    @SerializedName("categoria")
    val categoria: String,
    @SerializedName("imagenes")
    val imagenes: List<ImageData>?
)

