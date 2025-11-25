package com.khaga.mobile.bakikhata.api

import com.khaga.mobile.bakikhata.api.model.ApiResponse
import com.khaga.mobile.bakikhata.api.model.UpdateCustomerRequest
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

