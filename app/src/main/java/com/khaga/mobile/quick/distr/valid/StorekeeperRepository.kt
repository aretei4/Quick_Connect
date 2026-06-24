package com.khaga.mobile.quick.distr.valid

import com.khaga.mobile.quick.api.RetrofitClient
import com.khaga.mobile.quick.distr.valid.model.AuthRequest
import com.khaga.mobile.quick.distr.valid.model.AuthResponse
import com.khaga.mobile.quick.distr.valid.model.DanItem
import com.khaga.mobile.quick.distr.valid.model.DanPaymentReq
import com.khaga.mobile.quick.distr.valid.model.ReturnItemReq
import retrofit2.Response

class StorekeeperRepository {

    private val api = RetrofitClient.api

    suspend fun login(username: String, password: String): Response<AuthResponse> =
        api.storekeeperlLogin(AuthRequest(username, password))

    suspend fun getDanList(token: String): Response<List<DanItem>> =
        api.getDanList("Bearer $token")

    suspend fun savePayment(token: String, danId: Long, direId: Long, req: DanPaymentReq): Response<Map<String, Any>> =
        api.saveDanPayment("Bearer $token", danId, direId, req)

    suspend fun saveReturns(token: String, direId: Long, items: List<ReturnItemReq>): Response<Map<String, Any>> =
        api.saveDanReturns("Bearer $token", direId, items)

    suspend fun submitDan(token: String, danId: Long): Response<Map<String, Any>> =
        api.submitDan("Bearer $token", danId)
}
