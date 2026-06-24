package com.khaga.mobile.quick.distr.dayend

import com.khaga.mobile.quick.api.ApiService
import org.json.JSONObject

/**
 * Two service methods:
 *  1. getSummary   — enriched summary (aggregate + per-picklist details + payment breakdown)
 *  2. createDayEnd — submit day-end record
 */
class DayEndRepository(private val apiService: ApiService) {

    // ── 1. GET enriched summary ───────────────────────────────────────────────
    suspend fun getSummary(date: String, deliveryId: Int): Resource<DayEndSummary> {
        return try {
            val response = apiService.getDayEndSummary(date, deliveryId)
            if (response.isSuccessful) {
                response.body()?.let { Resource.Success(it) }
                    ?: Resource.Error("Empty response body")
            } else {
                Resource.Error(parseErrorBody(response.errorBody()?.string(), response.code()))
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error occurred")
        }
    }

    // ── 2. GET pamt-check ────────────────────────────────────────────────────
    suspend fun getPamtReturns(deliveryId: Long): Resource<List<PamtReturnItem>> {
        return try {
            val response = apiService.getPamtReturns(deliveryId)
            if (response.isSuccessful) {
                Resource.Success(response.body() ?: emptyList())
            } else {
                Resource.Error(parseErrorBody(response.errorBody()?.string(), response.code()))
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }

    // ── 3. POST create day-end ────────────────────────────────────────────────
    suspend fun createDayEnd(request: DayEndCreateRequest): Resource<DayEndCreateResponse> {
        return try {
            val response = apiService.createDayEnd(request)
            if (response.isSuccessful) {
                val message = response.body()?.message?.takeIf { it.isNotBlank() }
                    ?: "Day-end submitted successfully"
                Resource.Success(DayEndCreateResponse(success = true, message = message))
            } else {
                Resource.Error(parseErrorBody(response.errorBody()?.string(), response.code()))
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error occurred")
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private fun parseErrorBody(body: String?, httpCode: Int): String {
        if (body.isNullOrBlank()) return "Error $httpCode"
        return try {
            val json = JSONObject(body)
            json.optString("error").takeIf { it.isNotBlank() }
                ?: json.optString("message").takeIf { it.isNotBlank() }
                ?: json.optString("msg").takeIf { it.isNotBlank() }
                ?: "Error $httpCode"
        } catch (e: Exception) {
            "Error $httpCode"
        }
    }
}
