package com.dev.jcctech.agroguardian.ui.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dev.jcctech.agroguardian.data.repository.cropguardian.CropGuardianRepository
import com.dev.jcctech.agroguardian.ui.viewmodel.HomeViewModel

class HomeViewModelFactory(
    private val repository: CropGuardianRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}