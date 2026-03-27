package com.khaga.mobile.quick.api

import android.util.Log
import com.khaga.mobile.quick.api.model.ApiResponse
import com.khaga.mobile.quick.api.model.DeliveryStatusRequest
import com.khaga.mobile.quick.api.model.DeliverySummary
import com.khaga.mobile.quick.api.model.LoginRequest
import com.khaga.mobile.quick.api.model.LoginResponse
import com.khaga.mobile.quick.api.model.SendOtpRequest
import com.khaga.mobile.quick.api.model.SendOtpResponse
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import okhttp3.ResponseBody
import retrofit2.Response

class PicklistRepository {
    private val api = RetrofitClient.api
    suspend fun getPicklists(): Result<List<PicklistItem>> {
        return try {
            val response = api.getDeliveryList(DELIVEREY_ID)
            if (response.isSuccessful && response.body() != null) {
                Log.d("PicklistRepository",response.body().toString())
                Result.success(response.body()!!)
            } else {
                Log.e("PicklistRepository",response.code().toString())
                Result.failure(Exception("Server error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e("PicklistRepository",e.message.toString())
            Result.failure(e)
        }
    }

    suspend fun sendOtp(picklistNo: String, mobile: String): SendOtpResponse? {
        val response = api.sendOtp(SendOtpRequest(picklistNo, mobile))
        return if (response.isSuccessful) response.body() else null
    }
    suspend fun login(username: String, password: String): Response<LoginResponse> {
        return api.login(LoginRequest(username, password))
    }
    suspend fun updateDeliveryStatus(
         poReq:DeliveryStatusRequest
    ): ApiResponse? {
        val req =poReq
        val response = api.updateDelivery(req)
        return if (response.isSuccessful) response.body() else null
    }
    suspend fun getDeliverySummary(boyId: Int): Response<DeliverySummary> {
        return api.getDeliverySummary(boyId)
    }
}
