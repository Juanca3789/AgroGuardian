package com.dev.jcctech.agroguardian.data.state

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.ui.graphics.vector.ImageVector

sealed interface NavigationScreen {
    val icon: ImageVector
    val name: String
    object Home : NavigationScreen {
        override val icon: ImageVector = Icons.Filled.Home
        override val name: String = "Inicio"
    }
    object CropGuardian : NavigationScreen {
        override val icon = Icons.Filled.CameraAlt
        override val name = "Diagnóstico de Cultivos"
    }

    object CropsPlanning : NavigationScreen {
        override val icon = Icons.Filled.Spa
        override val name = "Cultivos y Planificación"
    }

    object WeatherAndWater : NavigationScreen {
        override val icon = Icons.Filled.Cloud
        override val name = "Clima y Agua"
    }

    object Community : NavigationScreen {
        override val icon = Icons.Filled.People
        override val name = "Comunidad"
    }

    object Settings : NavigationScreen {
        override val icon = Icons.Filled.Settings
        override val name = "Ajustes y Privacidad"
    }

    object GuideAndAbout : NavigationScreen {
        override val icon = Icons.Filled.Info
        override val name = "Acerca de"
    }
}