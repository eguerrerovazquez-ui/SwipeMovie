package com.example.swipemovie

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private val cliente = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val peticion = chain.request().newBuilder()
                .header("Authorization", "Bearer ${BuildConfig.TMDB_TOKEN}")
                .header("accept", "application/json")
                .build()
            chain.proceed(peticion)
        }
        .addInterceptor ( HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    val api: TmdbAPI = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .client(cliente)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TmdbAPI::class.java)
}