package com.example.libros.data.api

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private var authRetrofit: Retrofit? = null
    private var storeRetrofit: Retrofit? = null

    private fun getOkHttpClient(context: Context): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(AuthInterceptor(context))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun getAuthRetrofit(context: Context): Retrofit {
        if (authRetrofit == null) {
            authRetrofit = Retrofit.Builder()
                .baseUrl(ApiConfig.AUTH_BASE_URL)
                .client(getOkHttpClient(context))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return authRetrofit!!
    }

    fun getStoreRetrofit(context: Context): Retrofit {
        if (storeRetrofit == null) {
            storeRetrofit = Retrofit.Builder()
                .baseUrl(ApiConfig.STORE_BASE_URL)
                .client(getOkHttpClient(context))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return storeRetrofit!!
    }
}

