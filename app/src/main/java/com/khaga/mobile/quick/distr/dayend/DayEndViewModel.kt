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

    // ── 1. Enriched summary (powers both Step 1 + Step 2) ────────────────────
    private val _summaryState = MutableLiveData<Resource<DayEndSummary>>()
    val summaryState: LiveData<Resource<DayEndSummary>> = _summaryState

    // ── 2. Pamt check result ──────────────────────────────────────────────────
    private val _pamtState = MutableLiveData<Resource<List<PamtReturnItem>>>()
    val pamtState: LiveData<Resource<List<PamtReturnItem>>> = _pamtState

    // ── 3. Create day-end result ──────────────────────────────────────────────
    private val _createState = MutableLiveData<Resource<DayEndCreateResponse>>()
    val createState: LiveData<Resource<DayEndCreateResponse>> = _createState

    init { loadSummary() }

    /** Service 1 — load enriched summary for a given date. */
    fun loadSummary(date: String = todayDate()) {
        viewModelScope.launch {
            _summaryState.value = Resource.Loading
            _summaryState.value = repository.getSummary(date, DELIVEREY_ID.toInt())
        }
    }

    /** Check for pamt returns (amount-only partial returns missing full details). */
    fun loadPamtReturns() {
        viewModelScope.launch {
            _pamtState.value = Resource.Loading
            _pamtState.value = repository.getPamtReturns(DELIVEREY_ID.toLong())
        }
    }

    /** Service 3 — submit day-end record. */
    fun createDayEnd(totalAmount: Double) {
        viewModelScope.launch {
            _createState.value = Resource.Loading
            _createState.value = repository.createDayEnd(
                DayEndCreateRequest(
                    date        = todayDate(),
                    deliveryId  = DELIVEREY_ID.toInt(),
                    totalAmount = totalAmount
                )
            )
        }
    }

    private fun todayDate(): String =
        SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
}
