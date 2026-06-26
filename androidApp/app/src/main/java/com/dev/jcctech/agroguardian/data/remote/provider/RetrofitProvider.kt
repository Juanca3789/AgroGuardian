package com.dev.jcctech.agroguardian.data.remote.provider

import com.dev.jcctech.agroguardian.data.inyection.KotlinxJson
import com.dev.jcctech.agroguardian.data.remote.provider.interceptor.GroqAuthInterceptor
import com.dev.jcctech.agroguardian.data.remote.service.AuthApiService
import com.dev.jcctech.agroguardian.data.remote.service.ForumApiService
import com.dev.jcctech.agroguardian.data.remote.service.GroqService
import com.dev.jcctech.agroguardian.data.remote.service.WeatherApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.Interceptor
import retrofit2.Retrofit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object RetrofitProvider {
    const val WEATHER_API_URI = "https://api.open-meteo.com/v1/"
    const val AGRO_GUARDIAN_API_URI = "http://149.130.190.51:8000/"
    const val GROQ_API_URI = "https://api.groq.com/openai/"
    private val contentType = "application/json".toMediaType()

    val authApi: AuthApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
        
        Retrofit.Builder()
            .baseUrl(AGRO_GUARDIAN_API_URI)
            .client(client)
            .addConverterFactory(KotlinxJson.asConverterFactory(contentType))
            .build()
            .create(AuthApiService::class.java)
    }

    val weatherApi: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(WEATHER_API_URI)
            .addConverterFactory(KotlinxJson.asConverterFactory(contentType))
            .build()
            .create(WeatherApiService::class.java)
    }

    fun forumApi(authInterceptor: Interceptor): ForumApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(AGRO_GUARDIAN_API_URI)
            .client(authClient)
            .addConverterFactory(KotlinxJson.asConverterFactory(contentType))
            .build()
            .create(ForumApiService::class.java)
    }

    fun groqApi(): GroqService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(GroqAuthInterceptor())
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(GROQ_API_URI)
            .client(client)
            .addConverterFactory(KotlinxJson.asConverterFactory(contentType))
            .build()
            .create(GroqService::class.java)
    }
}