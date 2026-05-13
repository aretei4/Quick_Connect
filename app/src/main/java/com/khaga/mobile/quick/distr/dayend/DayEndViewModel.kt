package com.khaga.mobile.quick.distr.dayend



import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID

import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
class DayEndViewModel(
    private val repository: DayEndRepository
) : ViewModel() {

    // --- Summary (GET) ---
    private val _summaryState = MutableLiveData<Resource<DayEndSummary>>()
    val summaryState: LiveData<Resource<DayEndSummary>> = _summaryState

    // --- Create day-end (POST) ---
    private val _createState = MutableLiveData<Resource<DayEndCreateResponse>>()
    val createState: LiveData<Resource<DayEndCreateResponse>> = _createState

    init {
        fetchSummary()
    }

    fun fetchSummary(date: String = getTodayDate()) {
        viewModelScope.launch {
            _summaryState.value = Resource.Loading
            _summaryState.value = repository.getDayEndSummary(date,DELIVEREY_ID.toInt())
        }
    }

    fun createDayEnd( totalAmount: Double) {
        viewModelScope.launch {
            _createState.value = Resource.Loading
            val request = DayEndCreateRequest(
                date        = getTodayDate(),
                deliveryId  = DELIVEREY_ID.toInt(),
                totalAmount = totalAmount
            )
            _createState.value = repository.createDayEnd(request)
        }
    }

    private fun getTodayDate(): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return sdf.format(Date())
    }
}