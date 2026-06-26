package com.dev.jcctech.agroguardian.data.remote.model.ai

import kotlinx.serialization.Serializable

@Serializable
data class GroqChoice(
    val index: Int,
    val message: GroqMessage,
    val finish_reason: String? = null
)