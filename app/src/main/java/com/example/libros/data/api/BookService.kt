package com.example.libros.data.api

import com.example.libros.data.model.Book
import com.example.libros.data.model.CreateBookRequest
import com.example.libros.data.model.CreateBookResponse
import retrofit2.Response
import retrofit2.http.*

interface BookService {
    @GET("/product")
    suspend fun getAllBooks(): Response<List<Book>>

    @GET("/product/{product_id}")
    suspend fun getBook(@Path("product_id") productId: Int): Response<Book>

    @POST("/product")
    suspend fun createBook(@Body createBookRequest: CreateBookRequest): Response<CreateBookResponse>

    @PATCH("/product/{product_id}")
    suspend fun updateBook(
        @Path("product_id") productId: Int,
        @Body updateBookRequest: CreateBookRequest
    ): Response<Book>

    @DELETE("/product/{product_id}")
    suspend fun deleteBook(@Path("product_id") productId: Int): Response<Unit>
}

