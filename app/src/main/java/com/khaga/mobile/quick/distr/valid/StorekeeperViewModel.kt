package com.khaga.mobile.quick.distr.valid

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.quick.distr.valid.model.AuthResponse
import com.khaga.mobile.quick.distr.valid.model.DanItem
import com.khaga.mobile.quick.distr.valid.model.DanPaymentReq
import com.khaga.mobile.quick.distr.valid.model.ReturnItemReq
import kotlinx.coroutines.launch

sealed class Lce<out T> {
    object Loading : Lce<Nothing>()
    data class Success<T>(val data: T) : Lce<T>()
    data class Error(val msg: String) : Lce<Nothing>()
}

class StorekeeperViewModel(private val repo: StorekeeperRepository) : ViewModel() {

    private val _auth = MutableLiveData<Lce<AuthResponse>>()
    val auth: LiveData<Lce<AuthResponse>> = _auth

    private val _danList = MutableLiveData<Lce<List<DanItem>>>()
    val danList: LiveData<Lce<List<DanItem>>> = _danList

    private val _savePayment = MutableLiveData<Lce<Boolean>>()
    val savePayment: LiveData<Lce<Boolean>> = _savePayment

    private val _saveReturns = MutableLiveData<Lce<Boolean>>()
    val saveReturns: LiveData<Lce<Boolean>> = _saveReturns

    private val _submitDan = MutableLiveData<Lce<Boolean>>()
    val submitDan: LiveData<Lce<Boolean>> = _submitDan

    var token: String = ""

    fun login(username: String, password: String) {
        _auth.value = Lce.Loading
        viewModelScope.launch {
            try {
                val resp = repo.login(username, password)
                if (resp.isSuccessful && resp.body() != null) {
                    token = resp.body()!!.token ?: ""
                    _auth.value = Lce.Success(resp.body()!!)
                } else {
                    _auth.value = Lce.Error("Invalid credentials")
                }
            } catch (e: Exception) {
                _auth.value = Lce.Error(e.localizedMessage ?: "Login failed")
            }
        }
    }

    fun loadDanList() {
        _danList.value = Lce.Loading
        viewModelScope.launch {
            try {
                val resp = repo.getDanList(token)
                if (resp.isSuccessful && resp.body() != null) {
                    _danList.value = Lce.Success(resp.body()!!)
                } else {
                    _danList.value = Lce.Error("Failed to load DAN list: ${resp.code()}")
                }
            } catch (e: Exception) {
                _danList.value = Lce.Error(e.localizedMessage ?: "Network error")
            }
        }
    }

    fun savePayment(danId: Long, direId: Long, req: DanPaymentReq) {
        _savePayment.value = Lce.Loading
        viewModelScope.launch {
            try {
                val resp = repo.savePayment(token, danId, direId, req)
                if (resp.isSuccessful) _savePayment.value = Lce.Success(true)
                else _savePayment.value = Lce.Error("Save payment failed: ${resp.code()}")
            } catch (e: Exception) {
                _savePayment.value = Lce.Error(e.localizedMessage ?: "Network error")
            }
        }
    }

    fun saveReturns(direId: Long, items: List<ReturnItemReq>) {
        _saveReturns.value = Lce.Loading
        viewModelScope.launch {
            try {
                val resp = repo.saveReturns(token, direId, items)
                if (resp.isSuccessful) _saveReturns.value = Lce.Success(true)
                else _saveReturns.value = Lce.Error("Save returns failed: ${resp.code()}")
            } catch (e: Exception) {
                _saveReturns.value = Lce.Error(e.localizedMessage ?: "Network error")
            }
        }
    }

    fun submitDan(danId: Long) {
        _submitDan.value = Lce.Loading
        viewModelScope.launch {
            try {
                val resp = repo.submitDan(token, danId)
                if (resp.isSuccessful) _submitDan.value = Lce.Success(true)
                else _submitDan.value = Lce.Error("Submit failed: ${resp.code()}")
            } catch (e: Exception) {
                _submitDan.value = Lce.Error(e.localizedMessage ?: "Network error")
            }
        }
    }
}
