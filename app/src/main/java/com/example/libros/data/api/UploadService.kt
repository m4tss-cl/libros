package com.example.libros.data.api

import com.example.libros.data.model.ImageData
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface UploadService {
    @Multipart
    @POST("/upload/image")
    suspend fun uploadImage(@Part content: MultipartBody.Part): Response<ImageData>
}

