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

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun login(username: String, password: String) {

        _loading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val response = repository.login(username, password)

                if (response.isSuccessful && response.body() != null) {
                    _loginResponse.value = response.body()
                } else {
                    _error.value = "Invalid username or password"
                    _loginResponse.value = null
                }

            } catch (e: Exception) {
                Log.e("LoginViewModel", "Error", e)
                _error.value = e.localizedMessage ?: "Server error"
                _loginResponse.value = null
            } finally {
                _loading.value = false
            }
        }
    }
}

