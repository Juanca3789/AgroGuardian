package com.dev.jcctech.agroguardian

import androidx.compose.runtime.*
import com.dev.jcctech.agroguardian.data.repository.forum.ForumRepository
import com.dev.jcctech.agroguardian.ui.theme.AgroGuardianTheme
import com.dev.jcctech.agroguardian.data.inyection.AppProviders
import com.dev.jcctech.agroguardian.data.repository.GroqRepository
import com.dev.jcctech.agroguardian.data.repository.agribrain.AgriBrainRepository
import com.dev.jcctech.agroguardian.data.repository.auth.AuthRepository
import com.dev.jcctech.agroguardian.data.repository.cropguardian.CropGuardianRepository
import com.dev.jcctech.agroguardian.data.repository.weather.WeatherRepository
import com.dev.jcctech.agroguardian.ui.Main

@Composable
fun App(
    weatherRepository: WeatherRepository,
    forumRepository: ForumRepository,
    agriBrainRepository: AgriBrainRepository,
    cropGuardianRepository: CropGuardianRepository,
    groqRepository: GroqRepository,
    authRepository: AuthRepository,
    getCurrentLocation: suspend () -> Pair<Double, Double>?
) {

    CompositionLocalProvider(
        AppProviders.LocalWeatherRepository provides weatherRepository,
        AppProviders.LocalForumRepository provides forumRepository,
        AppProviders.LocalLocationProvider provides getCurrentLocation,
        AppProviders.LocalAgriBrainRepository provides agriBrainRepository,
        AppProviders.LocalCropGuardianRepository provides cropGuardianRepository,
        AppProviders.LocalGroqRepository provides groqRepository,
        AppProviders.LocalAuthRepository provides authRepository
    ) {
        AgroGuardianTheme {
            Main()
        }
    }
}