package com.example.libros.data.repository

import android.content.Context
import android.net.Uri
import com.example.libros.data.api.RetrofitClient
import com.example.libros.data.api.UploadService
import com.example.libros.data.model.ImageData
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class UploadRepository(private val context: Context) {
    private val uploadService: UploadService = RetrofitClient.getStoreRetrofit(context).create(UploadService::class.java)

    suspend fun uploadImage(file: File): Result<ImageData> {
        return try {
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("content", file.name, requestFile)

            val response = uploadService.uploadImage(body)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al subir imagen: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadImageFromUri(uri: Uri): Result<ImageData> {
        return try {
            val file = createTempFileFromUri(uri)
            uploadImage(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun createTempFileFromUri(uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("upload", ".jpg", context.cacheDir)
        tempFile.outputStream().use { outputStream ->
            inputStream?.copyTo(outputStream)
        }
        return tempFile
    }
}

