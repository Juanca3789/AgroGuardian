package com.dev.jcctech.agroguardian.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dev.jcctech.agroguardian.data.inyection.AppProviders
import com.dev.jcctech.agroguardian.data.repository.auth.AuthRepository
import com.dev.jcctech.agroguardian.ui.viewmodel.AuthViewModel
import com.dev.jcctech.agroguardian.ui.viewmodel.factory.AuthFactory

private const val SETTINGS_HOME_ROUTE = "settings_home"
private const val SETTINGS_LOGIN_ROUTE = "settings_login"
private const val SETTINGS_REGISTER_ROUTE = "settings_register"

@Composable
fun SettingsScreen() {
    val navController = rememberNavController()
    val authRepository = AppProviders.LocalAuthRepository.current
    val factory = remember(authRepository) { AuthFactory(authRepository) }
    // Usar viewModel con key para mantener la instancia entre navegaciones
    val viewModel: AuthViewModel = viewModel(
        key = "auth_viewmodel",
        factory = factory
    )

    NavHost(
        navController = navController,
        startDestination = SETTINGS_HOME_ROUTE
    ) {
        composable(SETTINGS_HOME_ROUTE) {
            SettingsHomeScreen(
                onNavigateToLogin = { navController.navigate(SETTINGS_LOGIN_ROUTE) },
                onNavigateToRegister = { navController.navigate(SETTINGS_REGISTER_ROUTE) },
                viewModel = viewModel
            )
        }

        composable(SETTINGS_LOGIN_ROUTE) {
            LoginScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(SETTINGS_REGISTER_ROUTE) },
                viewModel = viewModel
            )
        }

        composable(SETTINGS_REGISTER_ROUTE) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(SETTINGS_LOGIN_ROUTE) },
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun SettingsHomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: AuthViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    // Actualizar estado al volver a esta pantalla
    LaunchedEffect(Unit) {
        viewModel.checkLoginStatus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Configuración",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (uiState.isLoggedIn) {
            Text(
                text = "Sesión iniciada",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = { viewModel.logout() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        } else {
            Text(
                text = "No has iniciado sesión",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onNavigateToLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Iniciar sesión")
            }
            Button(
                onClick = onNavigateToRegister,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrarse")
            }
        }
    }
}

