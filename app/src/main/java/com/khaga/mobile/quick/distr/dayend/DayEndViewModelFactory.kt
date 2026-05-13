package com.khaga.mobile.quick.distr.dayend


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider


class DayEndViewModelFactory(
    private val repository: DayEndRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DayEndViewModel::class.java)) {
            return DayEndViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}