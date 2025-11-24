package com.dev.jcctech.agroguardian.data.repository.auth

import com.dev.jcctech.agroguardian.data.remote.model.auth.TokenResponse

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<TokenResponse>
    suspend fun register(username: String, email: String, password: String): Result<TokenResponse>
    suspend fun logout()
    suspend fun isLoggedIn(): Boolean
    suspend fun getSavedCredentials(): Pair<String?, String?>
}

