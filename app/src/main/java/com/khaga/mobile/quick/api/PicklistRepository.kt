package com.khaga.mobile.quick.api

import com.khaga.mobile.quick.api.model.ApiResponse
import com.khaga.mobile.quick.api.model.DeliveryStatusRequest
import com.khaga.mobile.quick.api.model.ReturnRequest
import com.khaga.mobile.quick.api.model.ReturnSaveResponse
import com.khaga.mobile.quick.api.model.DeliverySummary
import com.khaga.mobile.quick.api.model.LoginRequest
import com.khaga.mobile.quick.api.model.LoginResponse
import com.khaga.mobile.quick.api.model.SendOtpRequest
import com.khaga.mobile.quick.api.model.SendOtpResponse
import com.khaga.mobile.quick.api.model.UpdateCustomerRequest
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import com.khaga.mobile.quick.distr.dayend.DeliveryStatusItem
import retrofit2.Response

class PicklistRepository {
    private val api = RetrofitClient.api
    suspend fun getPicklists(): Result<List<PicklistItem>> = getFilteredList("new")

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
    suspend fun getDeliverySummary(boyId: Long): Response<DeliverySummary> {
        return api.getDeliverySummary(boyId)
    }

    suspend fun acceptAssignment(direId: Long): Result<Unit> = try {
        val response = api.acceptAssignment(mapOf("direId" to direId))
        if (response.isSuccessful) Result.success(Unit)
        else Result.failure(Exception("Server error: ${response.code()}"))
    } catch (e: Exception) { Result.failure(e) }

    suspend fun rejectAssignment(direId: Long): Result<Unit> = try {
        val response = api.rejectAssignment(mapOf("direId" to direId))
        if (response.isSuccessful) Result.success(Unit)
        else Result.failure(Exception("Server error: ${response.code()}"))
    } catch (e: Exception) { Result.failure(e) }

    suspend fun getFilteredList(statusFilter: String): Result<List<PicklistItem>> = try {
        val status = when (statusFilter) {
            "delivered" -> "delivered"
            "cancelled" -> "cancelled"
            "all"       -> "all"
            "new"       -> "new"
            else        -> "pending"
        }
        val response = api.getDeliveryList(DELIVEREY_ID, status)
        if (response.isSuccessful && response.body() != null)
            Result.success(response.body()!!)
        else
            Result.failure(Exception("Server error: ${response.code()}"))
    } catch (e: Exception) { Result.failure(e) }

    suspend fun getStatusList(fromDate: String, toDate: String): List<DeliveryStatusItem> =
        try {
            val r = api.getDeliveryStatusList(fromDate, toDate)
            if (r.isSuccessful) r.body() ?: emptyList() else emptyList()
        } catch (_: Exception) { emptyList() }

    suspend fun updateCustomerMobile(
        customerNo: String, custDesc: String, mobile: String, lat: Double, lon: Double
    ) {
        try {
            api.updateCustomer(UpdateCustomerRequest(
                custNo     = customerNo,
                custDesc   = custDesc,
                custMobile = mobile,
                lat        = lat,
                lon        = lon,
                address    = ""
            ))
        } catch (_: Exception) { /* best-effort, ignore failures */ }
    }

    suspend fun submitReturn(request: ReturnRequest): ReturnSaveResponse {
        return try {
            val response = api.submitReturn(request)
            when {
                response.isSuccessful -> response.body()
                    ?: ReturnSaveResponse(false, null, null, "Empty response from server")
                else -> ReturnSaveResponse(false, null, null,
                    "Server error ${response.code()}: ${response.message()}")
            }
        } catch (e: Exception) {
            ReturnSaveResponse(false, null, null, e.localizedMessage ?: "Network error")
        }
    }
}
