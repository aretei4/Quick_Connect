package com.khaga.mobile.quick.distr

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.quick.api.PicklistItem
import com.khaga.mobile.quick.api.RetrofitClient
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import com.khaga.mobile.quick.distr.dayend.DayEndCreateRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PicklistViewModel(app: Application) : AndroidViewModel(app) {

    private val api = RetrofitClient.api
    private val ctx get() = getApplication<Application>()

    // ── Picklist list ─────────────────────────────────────────────────────────
    private val _picklists = MutableLiveData<List<PicklistItem>>()
    val picklists: LiveData<List<PicklistItem>> = _picklists

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // ── Day Start ─────────────────────────────────────────────────────────────
    private val _dayStartState = MutableLiveData<DayStartUiState>()
    val dayStartState: LiveData<DayStartUiState> = _dayStartState

    // ── Accept (local) ────────────────────────────────────────────────────────
    private val _acceptedSet = MutableLiveData<Set<String>>(emptySet())
    val acceptedSet: LiveData<Set<String>> = _acceptedSet

    // ── Init ──────────────────────────────────────────────────────────────────
    init {
        loadPicklists()
        loadDayStartStatus()
        _acceptedSet.value = PreferenceHelper.getAcceptedPicklists(ctx, DELIVEREY_ID)
    }

    // ── Picklist ──────────────────────────────────────────────────────────────
    fun loadPicklists() {
        viewModelScope.launch {
            _loading.value = true
            try {
                val resp = api.getDeliveryList(DELIVEREY_ID)
                if (resp.isSuccessful) {
                    _picklists.value = resp.body() ?: emptyList()
                    _error.value = null
                } else {
                    _error.value = "Error ${resp.code()}"
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Unknown error"
            }
            _loading.value = false
        }
    }

    // ── Day Start ─────────────────────────────────────────────────────────────

    /** On open: check local cache first, then DB if not cached */
    private fun loadDayStartStatus() {
        val cached = PreferenceHelper.getDayStartTime(ctx, DELIVEREY_ID, todayDate())
        if (cached != null) {
            _dayStartState.value = DayStartUiState.Started(cached)
            return
        }
        // No local cache — check DB (handles app reinstall / new device)
        viewModelScope.launch {
            try {
                val today = todayDate()
                val resp  = api.getDayEndList(DELIVEREY_ID.toLong(), today, today)
                if (resp.isSuccessful) {
                    val startTime = resp.body()?.firstOrNull()?.startTime
                    if (!startTime.isNullOrBlank()) {
                        val fmt = formatStartTime(startTime)
                        PreferenceHelper.saveDayStartTime(ctx, DELIVEREY_ID, today, fmt)
                        _dayStartState.value = DayStartUiState.Started(fmt)
                    } else {
                        _dayStartState.value = DayStartUiState.NotStarted
                    }
                } else {
                    _dayStartState.value = DayStartUiState.NotStarted
                }
            } catch (_: Exception) {
                _dayStartState.value = DayStartUiState.NotStarted
            }
        }
    }

    /** Button tap: POST to /api/dayend/start → records start_time in dayend_approval table */
    fun startDay() {
        _dayStartState.value = DayStartUiState.Loading
        viewModelScope.launch {
            try {
                val resp = api.startDayEnd(
                    DayEndCreateRequest(
                        date        = todayDate(),
                        deliveryId  = DELIVEREY_ID.toInt(),
                        totalAmount = 0.0
                    )
                )
                if (resp.isSuccessful && resp.body()?.success == true) {
                    val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                    PreferenceHelper.saveDayStartTime(ctx, DELIVEREY_ID, todayDate(), time)
                    _dayStartState.value = DayStartUiState.Started(time)
                } else {
                    val msg = resp.body()?.message ?: "Failed (${resp.code()})"
                    _dayStartState.value = DayStartUiState.Error(msg)
                }
            } catch (e: Exception) {
                _dayStartState.value = DayStartUiState.Error(e.localizedMessage ?: "Error")
            }
        }
    }

    // ── Accept — stored locally in SharedPreferences ──────────────────────────
    fun acceptPicklist(picklistNo: String) {
        PreferenceHelper.acceptPicklist(ctx, DELIVEREY_ID, picklistNo)
        val current = _acceptedSet.value?.toMutableSet() ?: mutableSetOf()
        current.add(picklistNo)
        _acceptedSet.value = current
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private fun todayDate(): String =
        SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())

    private fun formatStartTime(raw: String): String =
        try {
            val parse   = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault())
            val display = SimpleDateFormat("hh:mm a", Locale.getDefault())
            display.format(parse.parse(raw)!!)
        } catch (_: Exception) { raw }
}

// ── UI state ──────────────────────────────────────────────────────────────────
sealed class DayStartUiState {
    object Loading    : DayStartUiState()
    object NotStarted : DayStartUiState()
    data class Started(val time: String) : DayStartUiState()
    data class Error(val msg: String)    : DayStartUiState()
}
