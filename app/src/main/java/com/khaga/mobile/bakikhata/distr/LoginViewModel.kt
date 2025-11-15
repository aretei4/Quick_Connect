package com.khaga.mobile.bakikhata.distr

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.bakikhata.api.PicklistRepository
import com.khaga.mobile.bakikhata.api.model.LoginResponse
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: PicklistRepository) : ViewModel() {

    private val _loginResponse = MutableLiveData<LoginResponse?>()
    val loginResponse: LiveData<LoginResponse?> get() = _loginResponse

    fun login(username: String, password: String) {
        viewModelScope.launch {
            try {
                val response = repository.login(username, password)
                if (response.isSuccessful) {
                    _loginResponse.value = response.body()
                } else {
                    _loginResponse.value = null
                }
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Error: ${e.message}")
                _loginResponse.value = null
            }
        }
    }
}
