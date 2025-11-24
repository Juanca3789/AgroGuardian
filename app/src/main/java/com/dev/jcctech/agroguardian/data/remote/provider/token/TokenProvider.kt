package com.dev.jcctech.agroguardian.data.remote.provider.token

interface TokenProvider {
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun saveAccessToken(token: String)
    suspend fun saveRefreshToken(token: String)
    suspend fun clearTokens()
    
    // Credenciales para autenticación biométrica
    suspend fun saveCredentials(username: String, password: String)
    suspend fun getCredentials(): Pair<String?, String?>
    suspend fun clearCredentials()
}