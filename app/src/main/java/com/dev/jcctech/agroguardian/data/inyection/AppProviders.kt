package com.dev.jcctech.agroguardian.data.inyection

import androidx.compose.runtime.staticCompositionLocalOf
import com.dev.jcctech.agroguardian.data.repository.GroqRepository
import com.dev.jcctech.agroguardian.data.repository.agribrain.AgriBrainRepository
import com.dev.jcctech.agroguardian.data.repository.auth.AuthRepository
import com.dev.jcctech.agroguardian.data.repository.cropguardian.CropGuardianRepository
import com.dev.jcctech.agroguardian.data.repository.forum.ForumRepository
import com.dev.jcctech.agroguardian.data.repository.weather.WeatherRepository

object AppProviders {

    val LocalWeatherRepository = staticCompositionLocalOf<WeatherRepository> {
        error("LocalWeatherRepository no ha sido proporcionado.")
    }

    val LocalForumRepository = staticCompositionLocalOf<ForumRepository> {
        error("LocalForumRepository no ha sido proporcionado.")
    }

    val LocalLocationProvider = staticCompositionLocalOf<suspend () -> Pair<Double, Double>?> {
        error("LocalLocationProvider no ha sido proporcionado.")
    }

    val LocalAgriBrainRepository = staticCompositionLocalOf<AgriBrainRepository> {
        error("LocalAgriBrainRepository no ha sido proporcionado")
    }

    val LocalCropGuardianRepository = staticCompositionLocalOf<CropGuardianRepository> {
        error("LocalCropGuardianRepository no ha sido proporcionado")
    }

    val LocalGroqRepository = staticCompositionLocalOf<GroqRepository> {
        error("GroqRepository no ha sido proporcionado")
    }

    val LocalAuthRepository = staticCompositionLocalOf<AuthRepository> {
        error("LocalAuthRepository no ha sido proporcionado")
    }
}