package com.khaga.mobile.quick.api

import com.khaga.mobile.quick.api.model.ApiResponse
import com.khaga.mobile.quick.api.model.CompanyResponse
import com.khaga.mobile.quick.api.model.ReturnRequest
import com.khaga.mobile.quick.api.model.ReturnSaveResponse
import com.khaga.mobile.quick.api.model.CustomerResponse
import com.khaga.mobile.quick.api.model.DayEndStatusItem
import com.khaga.mobile.quick.api.model.DayStartResponse
import com.khaga.mobile.quick.api.model.DeliveryStatusRequest
import com.khaga.mobile.quick.api.model.DeliverySummary
import com.khaga.mobile.quick.api.model.LoginRequest
import com.khaga.mobile.quick.api.model.LoginResponse
import com.khaga.mobile.quick.api.model.SendOtpRequest
import com.khaga.mobile.quick.api.model.SendOtpResponse
import com.khaga.mobile.quick.api.model.UpdateCustomerRequest
import com.khaga.mobile.quick.distr.dayend.DayEndCreateRequest
import com.khaga.mobile.quick.distr.dayend.DayEndCreateResponse
import com.khaga.mobile.quick.distr.dayend.DayEndSummary
import com.khaga.mobile.quick.distr.dayend.DeliveryStatusItem
import com.khaga.mobile.quick.distr.dayend.PamtReturnItem
import com.khaga.mobile.quick.distr.valid.model.AuthRequest
import com.khaga.mobile.quick.distr.valid.model.AuthResponse
import com.khaga.mobile.quick.distr.valid.model.DanItem
import com.khaga.mobile.quick.distr.valid.model.DanPaymentReq
import com.khaga.mobile.quick.distr.valid.model.ReturnItemReq
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ── Company registry (public — no auth, always hits central server) ──────
    @GET("company/search")
    suspend fun searchCompanies(@Query("q") query: String): Response<List<CompanyResponse>>

    // ── Picklist / Delivery ───────────────────────────────────────────────────
    @GET("api/picklists")
    suspend fun getPicklists(): Response<List<PicklistItem>>

    @POST("delivery/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("delivery/deliveryList")
    suspend fun getDeliveryList(
        @Query("delivery_id") deliveryId: String,
        @Query("status")      status: String? = null
    ): Response<List<PicklistItem>>

    /** Accept a newly-assigned delivery (status 9 → 0). */
    @POST("delivery/accept")
    suspend fun acceptAssignment(@Body body: Map<String, Long>): Response<ApiResponse>

    /** Reject a newly-assigned delivery (status 9 → removed/rejected). */
    @POST("delivery/reject-assignments")
    suspend fun rejectAssignment(@Body body: Map<String, Long>): Response<ApiResponse>

    @POST("delivery/send-otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>

    @POST("delivery/delivery-status")
    suspend fun updateDelivery(@Body request: DeliveryStatusRequest): Response<ApiResponse>

    /** POST /api/dan/returns — save non-delivery / partial return; response contains dirId */
    @POST("dan/returns")
    suspend fun submitReturn(@Body request: ReturnRequest): Response<ReturnSaveResponse>

    /** Date format: "dd/MM/yyyy" */
    @GET("delivery/statusList")
    suspend fun getDeliveryStatusList(
        @Query("fromDate") fromDate: String,
        @Query("toDate")   toDate: String
    ): Response<List<DeliveryStatusItem>>

    // ── Day End ───────────────────────────────────────────────────────────────
    /** POST /api/dayend/start — logs shift start time in dayend_approval table */
    @POST("dayend/start")
    suspend fun startDayEnd(@Body request: DayEndCreateRequest): Response<DayStartResponse>




    /** GET /api/dayend/dayEndSummery — check if shift started today (read startTime field) */
    @GET("dayend/dayEndSummery")
    suspend fun getDayEndList(
        @Query("deliveryId") deliveryId: Long,
        @Query("fromDate")   fromDate: String,
        @Query("toDate")     toDate: String
    ): Response<List<DayEndStatusItem>>

    @GET("dayend/summary")
    suspend fun getDayEndSummary(
        @Query("date")       date: String,
        @Query("deliveryId") deliveryId: Int
    ): Response<DayEndSummary>

    @POST("dayend/create")
    suspend fun createDayEnd(@Body request: DayEndCreateRequest): Response<DayEndCreateResponse>

    // ── Dashboard ─────────────────────────────────────────────────────────────
    @GET("dashboard/delivery-summary")
    suspend fun getDeliverySummary(
        @Query("boyId") boyId: Long
    ): Response<DeliverySummary>

    // ── Customers ─────────────────────────────────────────────────────────────
    @GET("excel/customerList")
    suspend fun getAllCustomers(): Response<List<CustomerResponse>>

    @POST("excel/saveCustomer")
    suspend fun updateCustomer(@Body req: UpdateCustomerRequest): Response<ApiResponse>

    /** GET /api/dan/pamt-check?deliveryId=X — returns pamt rows missing full return details */
    @GET("dan/pamt-check")
    suspend fun getPamtReturns(
        @Query("deliveryId") deliveryId: Long
    ): Response<List<PamtReturnItem>>

    // ── Storekeeper / DAN ────────────────────────────────────────────────────

    @POST("auth/login")
    suspend fun storekeeperlLogin(@Body request: AuthRequest): Response<AuthResponse>

    @GET("dan/list")
    suspend fun getDanList(@Header("Authorization") token: String): Response<List<DanItem>>

    @POST("dan/{danId}/payment/dire/{direId}")
    suspend fun saveDanPayment(
        @Header("Authorization") token: String,
        @Path("danId")  danId:  Long,
        @Path("direId") direId: Long,
        @Body           body:   DanPaymentReq
    ): Response<Map<String, Any>>

    @POST("dan/returns/dire/{direId}")
    suspend fun saveDanReturns(
        @Header("Authorization") token:  String,
        @Path("direId")          direId: Long,
        @Body                    items:  List<ReturnItemReq>
    ): Response<Map<String, Any>>

    @POST("dan/{danId}/submit")
    suspend fun submitDan(
        @Header("Authorization") token: String,
        @Path("danId")           danId: Long
    ): Response<Map<String, Any>>
}
