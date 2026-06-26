package com.dev.jcctech.agroguardian.data.remote.model.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    @SerialName("username") val userName: String,
    val password: String
)