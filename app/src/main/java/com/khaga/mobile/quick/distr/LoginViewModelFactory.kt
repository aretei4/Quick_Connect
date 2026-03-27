package com.khaga.mobile.bakikhata.distr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.khaga.mobile.bakikhata.api.PicklistRepository

class LoginViewModelFactory(
    private val repository: PicklistRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
