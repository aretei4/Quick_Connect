package com.khaga.mobile.quick.distr.valid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class StorekeeperViewModelFactory(private val repo: StorekeeperRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        StorekeeperViewModel(repo) as T
}
