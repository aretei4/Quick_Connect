package com.khaga.mobile.quick.distr

import android.content.Context
import com.khaga.mobile.quick.api.PicklistRepository
import com.khaga.mobile.quick.api.model.ApiResponse
import com.khaga.mobile.quick.api.model.ReturnRequest
import com.khaga.mobile.quick.api.model.ReturnSaveResponse
import com.khaga.mobile.quick.api.model.SendOtpResponse


import androidx.lifecycle.*
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.khaga.mobile.quick.api.model.DeliveryStatusRequest

import kotlinx.coroutines.launch

class PicklistDetailsViewModel : ViewModel() {

    private var fusedLocationClient: FusedLocationProviderClient? = null
    val locationData = MutableLiveData<Pair<Double, Double>>()

    private val repo = PicklistRepository()

    private val _otpResponse = MutableLiveData<SendOtpResponse?>()
    val otpResponse: LiveData<SendOtpResponse?> get() = _otpResponse

    private val _deliveryResponse = MutableLiveData<ApiResponse?>()
    val deliveryResponse: LiveData<ApiResponse?> get() = _deliveryResponse

    private val _returnResponse = MutableLiveData<ReturnSaveResponse?>()
    val returnResponse: LiveData<ReturnSaveResponse?> get() = _returnResponse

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
    fun updateDeliveryStatus(poReq: DeliveryStatusRequest) {
        viewModelScope.launch {
            val result = repo.updateDeliveryStatus(poReq)
            _deliveryResponse.postValue(result)
        }
    }

    fun submitReturn(request: ReturnRequest) {
        viewModelScope.launch {
            _returnResponse.postValue(repo.submitReturn(request))
        }
    }

    fun updateCustomerMobile(
        customerNo: String, custDesc: String, mobile: String, lat: Double, lon: Double
    ) {
        viewModelScope.launch {
            repo.updateCustomerMobile(customerNo, custDesc, mobile, lat, lon)
        }
    }
}
