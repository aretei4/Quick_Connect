package com.khaga.mobile.bakikhata.distr

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.bakikhata.api.PicklistItem
import com.khaga.mobile.bakikhata.api.PicklistItemResponse
import com.khaga.mobile.bakikhata.api.PicklistRepository
import kotlinx.coroutines.launch

class PicklistViewModel : ViewModel() {

    private val repository = PicklistRepository()

    private val _picklists = MutableLiveData<List<PicklistItem>>()
    val picklists: LiveData<List<PicklistItem>> = _picklists

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadPicklists() {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.getPicklists()
            _loading.value = false

            result.onSuccess {
               _picklists.value = it
                _error.value = null
            }.onFailure { e ->
                _error.value = e.localizedMessage ?: "Unknown error"
            }
        }
    }
}
