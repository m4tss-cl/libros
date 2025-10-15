package com.example.libros.data.repository

import android.content.Context
import com.example.libros.data.api.BookService
import com.example.libros.data.api.RetrofitClient
import com.example.libros.data.model.Book
import com.example.libros.data.model.CreateBookRequest

class BookRepository(context: Context) {
    private val bookService: BookService = RetrofitClient.getStoreRetrofit(context).create(BookService::class.java)

    suspend fun getAllBooks(): Result<List<Book>> {
        return try {
            val response = bookService.getAllBooks()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener libros: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBook(id: Int): Result<Book> {
        return try {
            val response = bookService.getBook(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener libro: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createBook(request: CreateBookRequest): Result<Book> {
        return try {
            val response = bookService.createBook(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!! as Book)
            } else {
                Result.failure(Exception("Error al crear libro: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBook(id: Int, request: CreateBookRequest): Result<Book> {
        return try {
            val response = bookService.updateBook(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al actualizar libro: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBook(id: Int): Result<Unit> {
        return try {
            val response = bookService.deleteBook(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al eliminar libro: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

