package com.khaga.mobile.quick.distr

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.quick.api.PicklistItem
import com.khaga.mobile.quick.api.PicklistRepository
import com.khaga.mobile.quick.api.RetrofitClient
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import com.khaga.mobile.quick.distr.dayend.DayEndCreateRequest
import com.khaga.mobile.quick.distr.dayend.DeliveryStatusItem
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PicklistViewModel(app: Application) : AndroidViewModel(app) {

    private val api  = RetrofitClient.api
    private val repo = PicklistRepository()
    private val ctx  get() = getApplication<Application>()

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

    // ── Accept / Reject results ───────────────────────────────────────────────
    private val _acceptSuccess = MutableLiveData<Boolean>()
    val acceptSuccess: LiveData<Boolean> = _acceptSuccess

    private val _rejectSuccess = MutableLiveData<Boolean>()
    val rejectSuccess: LiveData<Boolean> = _rejectSuccess

    // ── Init ──────────────────────────────────────────────────────────────────
    init {
        loadDayStartStatus()
    }

    // ── Load new assignments (status 9 only) ──────────────────────────────────
    fun loadPicklists() {
        viewModelScope.launch {
            _loading.value = true
            val result = repo.getFilteredList("new")
            if (result.isSuccess) {
                _picklists.value = result.getOrDefault(emptyList())
                _error.value = null
            } else {
                _error.value = result.exceptionOrNull()?.localizedMessage ?: "Error loading list"
            }
            _loading.value = false
        }
    }

    // ── Filtered picklist ─────────────────────────────────────────────────────
    fun loadFilteredPicklists(filter: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val result = repo.getFilteredList(filter)
                if (result.isSuccess) {
                    _picklists.value = result.getOrDefault(emptyList())
                    _error.value     = null
                } else {
                    _error.value = result.exceptionOrNull()?.localizedMessage ?: "Error"
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Unknown error"
            }
            _loading.value = false
        }
    }

    fun acceptAssignment(direId: Long) {
        viewModelScope.launch {
            val result = repo.acceptAssignment(direId)
            _acceptSuccess.value = result.isSuccess
            if (!result.isSuccess) {
                _error.value = result.exceptionOrNull()?.localizedMessage ?: "Accept failed"
            }
        }
    }

    fun acceptAll(direIds: List<Long>) {
        viewModelScope.launch {
            _loading.value = true
            var anyFailed = false
            for (id in direIds) {
                val result = repo.acceptAssignment(id)
                if (!result.isSuccess) anyFailed = true
            }
            val result = repo.getFilteredList("new")
            if (result.isSuccess) _picklists.value = result.getOrDefault(emptyList())
            _loading.value   = false
            _acceptSuccess.value = !anyFailed
        }
    }

    fun rejectAll(direIds: List<Long>) {
        viewModelScope.launch {
            _loading.value = true
            var anyFailed = false
            for (id in direIds) {
                val result = repo.rejectAssignment(id)
                if (!result.isSuccess) anyFailed = true
            }
            val result = repo.getFilteredList("new")
            if (result.isSuccess) _picklists.value = result.getOrDefault(emptyList())
            _loading.value   = false
            _rejectSuccess.value = !anyFailed
        }
    }

    // ── Day Start ─────────────────────────────────────────────────────────────
    private fun loadDayStartStatus() {
        val cached = PreferenceHelper.getDayStartTime(ctx, DELIVEREY_ID, todayDate())
        if (cached != null) {
            _dayStartState.value = DayStartUiState.Started(cached)
            return
        }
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

    // ── Helpers ───────────────────────────────────────────────────────────────
    private fun todayDate(): String =
        SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())

    private fun formatStartTime(raw: String): String =
        try {
            val parse   = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault())
            val display = SimpleDateFormat("hh:mm a", Locale.getDefault())
            display.format(parse.parse(raw)!!)
        } catch (_: Exception) { raw }

    // kept for any legacy callers
    private val _statusMap = MutableLiveData<Map<String, DeliveryStatusItem>>(emptyMap())
    val statusMap: LiveData<Map<String, DeliveryStatusItem>> = _statusMap
}

// ── UI state ──────────────────────────────────────────────────────────────────
sealed class DayStartUiState {
    object Loading    : DayStartUiState()
    object NotStarted : DayStartUiState()
    data class Started(val time: String) : DayStartUiState()
    data class Error(val msg: String)    : DayStartUiState()
}
