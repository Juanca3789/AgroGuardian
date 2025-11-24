package com.dev.jcctech.agroguardian.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.jcctech.agroguardian.data.repository.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false,
    val registerSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkLoginStatus()
    }

    fun checkLoginStatus() {
        viewModelScope.launch {
            val isLoggedIn = authRepository.isLoggedIn()
            _uiState.update { it.copy(isLoggedIn = isLoggedIn) }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, loginSuccess = false) }
            
            authRepository.login(username, password)
                .onSuccess {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            loginSuccess = true,
                            errorMessage = null
                        ) 
                    }
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Error al iniciar sesión"
                        ) 
                    }
                }
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, registerSuccess = false) }
            
            authRepository.register(username, email, password)
                .onSuccess {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            registerSuccess = true,
                            errorMessage = null
                        ) 
                    }
                }
                .onFailure { exception ->
                    val errorMsg = when {
                        exception.message?.contains("400") == true -> {
                            "Datos inválidos. Verifica que el email sea válido y el usuario no exista."
                        }
                        exception.message?.contains("409") == true -> {
                            "El usuario o email ya está registrado."
                        }
                        else -> exception.message ?: "Error al registrar. Intenta nuevamente."
                    }
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = errorMsg
                        ) 
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { 
                it.copy(
                    isLoggedIn = false,
                    loginSuccess = false,
                    registerSuccess = false
                ) 
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSuccessFlags() {
        _uiState.update { it.copy(loginSuccess = false, registerSuccess = false) }
    }

    suspend fun getSavedCredentials(): Pair<String?, String?> {
        return authRepository.getSavedCredentials()
    }
}

