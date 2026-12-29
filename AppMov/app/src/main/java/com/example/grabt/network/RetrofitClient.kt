package com.example.grabt.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton that builds and exposes the Retrofit API client
object RetrofitClient {

    // 10.0.2.2 points from the Android Emulator to 127.0.0.1 (localhost) on your PC
    private const val BASE_URL = "http://10.0.2.2:8000/api/"

    // Always send Accept: application/json so Laravel always returns JSON responses
    private val httpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Accept", "application/json")
                .build()
            chain.proceed(request)
        }
        .build()

    val api: GrabitApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GrabitApiService::class.java)
    }
}