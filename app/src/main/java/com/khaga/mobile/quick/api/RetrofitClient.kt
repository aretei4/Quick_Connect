package com.khaga.mobile.quick.api

import com.khaga.mobile.quick.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /**
     * Central registry server for company lookup — value comes from BuildConfig,
     * which is set per-flavor in build.gradle:
     *   dev  → https://device4autism.in/api/
     *   uat  → http://10.0.2.2:8080/api/
     *   prod → https://device4autism.in/api/
     */
    private val REGISTRY_URL: String = BuildConfig.REGISTRY_URL

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // ── Registry API (hardcoded — company list endpoint lives here) ───────────

    /** Always points to the central registry server. Used only for company search. */
    val registryApi: ApiService by lazy { buildApi(REGISTRY_URL) }

    // ── Tenant API (set after company selection) ──────────────────────────────

    private var tenantApi: ApiService? = null

    /**
     * The main API client. Returns the tenant-specific instance after [init] is
     * called, falling back to the registry URL until then so the rest of the app
     * compiles/runs safely on first install.
     */
    val api: ApiService
        get() = tenantApi ?: registryApi

    /**
     * Must be called once the user selects a company (and on every cold-start
     * if the selection is already persisted in [PreferenceHelper]).
     */
    fun init(baseUrl: String) {
        tenantApi = buildApi(baseUrl)
    }

    // ── Shared factory ────────────────────────────────────────────────────────

    private fun buildApi(baseUrl: String): ApiService =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(httpClient)
            .build()
            .create(ApiService::class.java)
}
