package com.khaga.mobile.quick.distr

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.quick.api.PicklistItem
import com.khaga.mobile.quick.api.PicklistRepository
import com.khaga.mobile.quick.distr.dayend.DeliveryStatusItem
import kotlinx.coroutines.launch

class PicklistViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = PicklistRepository()

    // ── Picklist list ─────────────────────────────────────────────────────────
    private val _picklists = MutableLiveData<List<PicklistItem>>()
    val picklists: LiveData<List<PicklistItem>> = _picklists

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // ── Accept assignment (status 9 → 0) ──────────────────────────────────────
    private val _acceptSuccess = MutableLiveData<Boolean>()
    val acceptSuccess: LiveData<Boolean> = _acceptSuccess

    // ── Init ──────────────────────────────────────────────────────────────────
    init {
        // Initial load driven by ListFragment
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

    // ── Filtered picklist (for filter-chip navigation) ────────────────────────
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

    // kept for any legacy callers
    private val _statusMap = MutableLiveData<Map<String, DeliveryStatusItem>>(emptyMap())
    val statusMap: LiveData<Map<String, DeliveryStatusItem>> = _statusMap
}
