package com.khaga.mobile.bakikhata.distr

import android.content.Context
import com.khaga.mobile.bakikhata.api.PicklistRepository
import com.khaga.mobile.bakikhata.api.model.ApiResponse
import com.khaga.mobile.bakikhata.api.model.SendOtpResponse


import androidx.lifecycle.*
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.khaga.mobile.bakikhata.api.model.DeliveryStatusRequest

import kotlinx.coroutines.launch

class PicklistDetailsViewModel : ViewModel() {

    private var fusedLocationClient: FusedLocationProviderClient? = null
    val locationData = MutableLiveData<Pair<Double, Double>>()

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
    fun fetchLocation(context: Context) {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        val priority = Priority.PRIORITY_HIGH_ACCURACY
        try {
            fusedLocationClient!!.getCurrentLocation(priority,null)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        locationData.value = Pair(loc.latitude, loc.longitude)
                    }
                }
                .addOnFailureListener {
                    locationData.value = Pair(0.00001,.00)
                }
        } catch (e: SecurityException) {
            locationData.value = Pair(0.00001,.00)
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
