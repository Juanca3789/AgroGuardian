package com.dev.jcctech.agroguardian.data.remote.provider

import com.dev.jcctech.agroguardian.data.inyection.KotlinxJson
import com.dev.jcctech.agroguardian.data.remote.service.ForumApiService
import com.dev.jcctech.agroguardian.data.remote.service.WeatherApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.Retrofit
import okhttp3.MediaType.Companion.toMediaType

object RetrofitProvider {
    private val contentType = "application/json".toMediaType()

    val weatherApi: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/v1/")
            .addConverterFactory(KotlinxJson.asConverterFactory(contentType))
            .build()
            .create(WeatherApiService::class.java)
    }

    val forumApi: ForumApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://vm.jcctech.dev/")
            .addConverterFactory(KotlinxJson.asConverterFactory(contentType))
            .build()
            .create(ForumApiService::class.java)
    }
}
