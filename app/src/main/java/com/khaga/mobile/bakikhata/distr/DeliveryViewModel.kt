package com.khaga.mobile.bakikhata.distr

import androidx.lifecycle.*
import com.khaga.mobile.bakikhata.api.PicklistRepository
import com.khaga.mobile.bakikhata.api.model.DeliverySummary
import kotlinx.coroutines.launch

class DeliveryViewModel : ViewModel() {

    private val repository = PicklistRepository()

    private val _deliveryData = MutableLiveData<DeliverySummary>()
    val deliveryData: LiveData<DeliverySummary> = _deliveryData

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun fetchDeliverySummary(boyId: Int) {
        _loading.value = true

        viewModelScope.launch {
            try {
                val response = repository.getDeliverySummary(boyId)

                _loading.value = false

                if (response.isSuccessful && response.body() != null) {
                    _deliveryData.value = response.body()
                } else {
                    _error.value = "Failed to load data"
                }

            } catch (e: Exception) {
                _loading.value = false
                _error.value = e.message
            }
        }
    }
}