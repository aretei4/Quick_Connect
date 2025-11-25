package com.khaga.mobile.bakikhata.distr

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Looper
import androidx.annotation.RequiresPermission
import androidx.core.os.postDelayed
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.khaga.mobile.bakikhata.api.UpdateCustomerRepository
import com.khaga.mobile.bakikhata.api.model.ApiResponse
import com.khaga.mobile.bakikhata.api.model.CustomerResponse

import com.khaga.mobile.bakikhata.api.model.UpdateCustomerRequest
import kotlinx.coroutines.launch
import okhttp3.internal.http2.Http2Reader
import retrofit2.Response


class UpdateCustomerViewModel : ViewModel() {
    private val repo = UpdateCustomerRepository()
    val customerList = MutableLiveData<List<CustomerResponse>>()
    val locationData = MutableLiveData<Pair<Double, Double>>()
    val loading = MutableLiveData<Boolean>()
    val updateSuccess = MutableLiveData<Boolean>()
    val error = MutableLiveData<String>()
    private var fusedLocationClient: FusedLocationProviderClient? = null

    private val _updateResult = MutableLiveData<ApiResponse>()
    val updateResult: LiveData<ApiResponse> get() = _updateResult
    private val _loading = MutableLiveData<Boolean>()
    val loadingUpdate: LiveData<Boolean> get() = _loading
    private val _error = MutableLiveData<String>()
    val errorUpdate: LiveData<String> get() = _error
    fun updateCustomer(req: UpdateCustomerRequest) {
        viewModelScope.launch {

            _loading.value = true

            try {
                val response = repo.updateCustomer(req)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        _updateResult.value = body
                    } else {
                        _error.value = "Empty response from server"
                    }
                } else {
                    _error.value = "Server Error: ${response.code()}"
                }

            } catch (e: Exception) {
                _error.value = when (e) {
                    is java.net.UnknownHostException -> "No Internet Connection"
                    is java.net.SocketTimeoutException -> "Request timed out"
                    is java.net.ConnectException -> "Unable to reach server"
                    else -> e.localizedMessage ?: "Something went wrong"
                }
            }

            _loading.value = false
        }
    }
    fun loadCustomerList() {
        viewModelScope.launch {
            loading.value = true
            try {
                val res = repo.fetchAllCustomers()
                if (res.isSuccessful) {
                    customerList.value = res.body()
                } else {
                    error.value = "Customer loading failed"
                }
            } catch (ex: Exception) {
                error.value = ex.localizedMessage
            }
            loading.value = false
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

    fun fetchLocation2(context: Context) {

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        try {
            val priority = Priority.PRIORITY_HIGH_ACCURACY

            fusedLocationClient!!.getCurrentLocation(priority, null)
                .addOnSuccessListener @androidx.annotation.RequiresPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) { loc ->
                    if (loc != null) {
                        locationData.value = Pair(loc.latitude, loc.longitude)
                    } else {
                        // fallback to last known
                        getLastKnownLocation()
                    }
                }
                .addOnFailureListener {
                    locationData.value = Pair(0.00001, 0.00)
                }

        } catch (e: SecurityException) {
            locationData.value = Pair(0.00001, 0.00)
        }
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun getLastKnownLocation() {
        fusedLocationClient!!.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    locationData.value = Pair(loc.latitude, loc.longitude)
                } else {
                    locationData.value = Pair(0.00001, 0.00)
                }
            }
    }

}
