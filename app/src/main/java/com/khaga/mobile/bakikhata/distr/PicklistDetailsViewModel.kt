package com.khaga.mobile.quick.distr

import com.khaga.mobile.quick.api.PicklistRepository
import com.khaga.mobile.quick.api.model.ApiResponse
import com.khaga.mobile.quick.api.model.SendOtpResponse


import androidx.lifecycle.*
import com.khaga.mobile.quick.api.model.DeliveryStatusRequest

import kotlinx.coroutines.launch

class PicklistDetailsViewModel : ViewModel() {

    private val repo = PicklistRepository()

    private val _otpResponse = MutableLiveData<SendOtpResponse?>()
    val otpResponse: LiveData<SendOtpResponse?> get() = _otpResponse

    private val _deliveryResponse = MutableLiveData<ApiResponse?>()
    val deliveryResponse: LiveData<ApiResponse?> get() = _deliveryResponse

    fun sendOtp(picklistNo: String, mobile: String) {
        viewModelScope.launch {
            val result = repo.sendOtp(picklistNo, mobile)
            _otpResponse.postValue(result)
        }
    }

    fun updateDeliveryStatus(
        poReq:DeliveryStatusRequest
    ) {
        viewModelScope.launch {
            val result = repo.updateDeliveryStatus(poReq)
            _deliveryResponse.postValue(result)
        }
    }
}
