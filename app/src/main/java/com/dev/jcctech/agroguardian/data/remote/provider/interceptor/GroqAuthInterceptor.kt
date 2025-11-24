package com.dev.jcctech.agroguardian.data.remote.provider.interceptor

import okhttp3.Interceptor
import okhttp3.Response

class GroqAuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val apiKey = ""

        val request = chain.request()
            .newBuilder()
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .build()

        return chain.proceed(request)
    }
}