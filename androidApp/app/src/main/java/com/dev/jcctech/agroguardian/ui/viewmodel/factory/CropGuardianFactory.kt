package com.dev.jcctech.agroguardian.ui.viewmodel.factory

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dev.jcctech.agroguardian.data.repository.cropguardian.CropGuardianRepository
import com.dev.jcctech.agroguardian.ui.viewmodel.CropGuardianViewModel

class CropGuardianFactory(
    private val context: Context,
    private val repository: CropGuardianRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CropGuardianViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CropGuardianViewModel(context, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}