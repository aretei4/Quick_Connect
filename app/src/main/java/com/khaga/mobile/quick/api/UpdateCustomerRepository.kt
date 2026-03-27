package com.khaga.mobile.quick.api

import com.khaga.mobile.quick.api.model.ApiResponse
import com.khaga.mobile.quick.api.model.UpdateCustomerRequest
import kotlinx.coroutines.delay
import retrofit2.Response

class UpdateCustomerRepository {
    private val api = RetrofitClient.api
    suspend fun fetchAllCustomers() =
        api.getAllCustomers()



    suspend fun updateCustomer(req: UpdateCustomerRequest): Response<ApiResponse> {
        return RetrofitClient.api.updateCustomer(req)
    }
}

