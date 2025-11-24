package com.dev.jcctech.agroguardian.data.repository.auth

import android.util.Log
import com.dev.jcctech.agroguardian.data.remote.model.auth.LoginRequest
import com.dev.jcctech.agroguardian.data.remote.model.auth.RegisterRequest
import com.dev.jcctech.agroguardian.data.remote.model.auth.TokenResponse
import com.dev.jcctech.agroguardian.data.remote.provider.token.TokenProvider
import com.dev.jcctech.agroguardian.data.remote.service.AuthApiService

class AndroidAuthRepository(
    private val authApi: AuthApiService,
    private val tokenProvider: TokenProvider
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<TokenResponse> {
        return try {
            val request = LoginRequest(userName = username, password = password)
            val response = authApi.login(request)
            
            // Guardar tokens
            tokenProvider.saveAccessToken(response.accessToken)
            tokenProvider.saveRefreshToken(response.refreshToken)
            
            // Guardar credenciales para autenticación biométrica
            tokenProvider.saveCredentials(username, password)
            
            Result.success(response)
        } catch (e: retrofit2.HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.e("AuthRepository", "Error HTTP al iniciar sesión: ${e.code()} - $errorBody", e)
            Result.failure(Exception("Error ${e.code()}: ${errorBody ?: e.message}"))
        } catch (e: Exception) {
            Log.e("AuthRepository", "Error al iniciar sesión", e)
            Result.failure(e)
        }
    }

    override suspend fun register(username: String, email: String, password: String): Result<TokenResponse> {
        return try {
            val request = RegisterRequest(username = username, email = email, password = password)
            Log.d("AuthRepository", "Intentando registrar: username=$username, email=$email")
            val response = authApi.register(request)
            
            // Guardar tokens
            tokenProvider.saveAccessToken(response.accessToken)
            tokenProvider.saveRefreshToken(response.refreshToken)
            
            // Guardar credenciales para autenticación biométrica
            tokenProvider.saveCredentials(username, password)
            
            Result.success(response)
        } catch (e: retrofit2.HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.e("AuthRepository", "Error HTTP al registrar: ${e.code()} - $errorBody", e)
            Result.failure(Exception("Error ${e.code()}: ${errorBody ?: e.message}"))
        } catch (e: Exception) {
            Log.e("AuthRepository", "Error al registrar", e)
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        tokenProvider.clearTokens()
        tokenProvider.clearCredentials()
    }

    override suspend fun isLoggedIn(): Boolean {
        return tokenProvider.getAccessToken() != null
    }

    override suspend fun getSavedCredentials(): Pair<String?, String?> {
        return tokenProvider.getCredentials()
    }
}

