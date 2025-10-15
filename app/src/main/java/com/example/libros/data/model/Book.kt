package com.example.libros.data.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Book(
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
) : Serializable

data class ImageData(
    @SerializedName("path")
    val path: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("mime")
    val mime: String?,
    @SerializedName("meta")
    val meta: ImageMeta?
) : Serializable

data class ImageMeta(
    @SerializedName("width")
    val width: Int?,
    @SerializedName("height")
    val height: Int?
) : Serializable
