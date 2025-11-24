package com.dev.jcctech.agroguardian.data.remote.service

import com.dev.jcctech.agroguardian.data.remote.model.ai.GroqRequest
import com.dev.jcctech.agroguardian.data.remote.model.ai.GroqResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface GroqService {

    @POST("v1/chat/completions")
    suspend fun getChatCompletion(
        @Body request: GroqRequest
    ): GroqResponse
}