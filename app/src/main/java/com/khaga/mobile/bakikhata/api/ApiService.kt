package com.khaga.mobile.bakikhata.api

import com.khaga.mobile.bakikhata.api.model.ApiResponse
import com.khaga.mobile.bakikhata.api.model.CustomerResponse
import com.khaga.mobile.bakikhata.api.model.DeliveryStatusRequest
import com.khaga.mobile.bakikhata.api.model.DeliverySummary
import com.khaga.mobile.bakikhata.api.model.LoginRequest
import com.khaga.mobile.bakikhata.api.model.LoginResponse
import com.khaga.mobile.bakikhata.api.model.SendOtpRequest
import com.khaga.mobile.bakikhata.api.model.SendOtpResponse
import com.khaga.mobile.bakikhata.api.model.UpdateCustomerRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("api/picklists")
    suspend fun getPicklists(): Response<List<PicklistItem>>
    @POST("delivery/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    @GET("sales")
    suspend fun getSalesByPicklistNo(
        @Query("Picklist_No") picklistNo: String
    ): Response<List<PicklistItem>>

    @GET("delivery/deliveryList")
    suspend fun getDeliveryList(
        @Query("delivery_id") deliveryId: String
    ): Response<List<PicklistItem>>

    @POST("delivery/send-otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>

    @POST("delivery/delivery-status")
    suspend fun updateDelivery(@Body request: DeliveryStatusRequest): Response<ApiResponse>

    @GET("excel/customerList")   // <-- Only ONE call
    suspend fun getAllCustomers(): Response<List<CustomerResponse>>
    @POST("excel/saveCustomer")
    suspend fun updateCustomer(@Body req: UpdateCustomerRequest): Response<ApiResponse>
        @GET("dashboard/delivery-summary")
        suspend fun getDeliverySummary(
            @Query("boyId") boyId: Int
        ): Response<DeliverySummary>
}
