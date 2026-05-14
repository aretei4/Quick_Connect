package com.khaga.mobile.quick.distr.dayend

import com.khaga.mobile.quick.api.ApiService
import org.json.JSONObject

class DayEndRepository(private val apiService: ApiService) {

    suspend fun getDayEndSummary(date: String, deliveryId: Int): Resource<DayEndSummary> {
        return try {
            val response = apiService.getDayEndSummary(date, deliveryId)
            if (response.isSuccessful) {
                response.body()?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Empty response body")
            } else {
                Resource.Error(parseErrorBody(response.errorBody()?.string(), response.code()))
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error occurred")
        }
    }

    suspend fun createDayEnd(request: DayEndCreateRequest): Resource<DayEndCreateResponse> {
        return try {
            val response = apiService.createDayEnd(request)
            if (response.isSuccessful) {
                // Parse message from body if available, else use a safe fallback.
                // (API may return success:1 as integer — handle gracefully)
                val rawBody  = response.body()
                val message  = rawBody?.message?.takeIf { it.isNotBlank() }
                    ?: "Day-end submitted successfully"
                Resource.Success(DayEndCreateResponse(success = true, message = message))
            } else {
                // Extract the actual error text from the JSON body, e.g.
                // {"error":"DayEnd already exists for this delivery & date"}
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
            // Try common keys: "error", "message", "msg"
            json.optString("error").takeIf { it.isNotBlank() }
                ?: json.optString("message").takeIf { it.isNotBlank() }
                ?: json.optString("msg").takeIf { it.isNotBlank() }
                ?: "Error $httpCode"
        } catch (e: Exception) {
            "Error $httpCode"
        }
    }
}
