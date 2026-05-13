package com.khaga.mobile.quick.distr.dayend

import com.khaga.mobile.quick.api.ApiService


class DayEndRepository(private val apiService: ApiService) {

    suspend fun getDayEndSummary(date: String,deliveryId: Int): Resource<DayEndSummary> {
        return try {
            val response = apiService.getDayEndSummary(date,deliveryId)
            if (response.isSuccessful) {
                response.body()?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Empty response body")
            } else {
                Resource.Error("Error: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error occurred")
        }
    }

    suspend fun createDayEnd(request: DayEndCreateRequest): Resource<DayEndCreateResponse> {
        return try {
            val response = apiService.createDayEnd(request)
            if (response.isSuccessful) {
                response.body()?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Empty response body")
            } else {
                Resource.Error("Error: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error occurred")
        }
    }
}