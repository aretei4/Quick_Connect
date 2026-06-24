package com.khaga.mobile.quick.distr


import android.content.Context
import android.content.SharedPreferences

object PreferenceHelper {
    private const val PREF_NAME      = "my_prefs"
    private const val KEY_LOGGED_IN  = "is_logged_in"
    private const val KEY_LOGIN_ID   = "login_id"
    private const val KEY_LOGIN_NAME = "login_NAME"
    private const val KEY_BASE_URL   = "company_base_url"
    private const val KEY_COMPANY_CODE = "company_code"
    private const val KEY_COMPANY_NAME = "company_name"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isLoggedIn(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_LOGGED_IN, false)
    }

    fun setLoggedIn(context: Context, value: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_LOGGED_IN, value).apply()
    }

    fun setLoginId(context: Context, loginId: String) {
        getPrefs(context).edit().putString(KEY_LOGIN_ID, loginId).apply()
    }

    fun getLoginId(context: Context): String? {
        return getPrefs(context).getString(KEY_LOGIN_ID, null)
    }

    fun logout(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    // ── Company / tenant URL ──────────────────────────────────────────────────

    fun setBaseUrl(context: Context, url: String) =
        getPrefs(context).edit().putString(KEY_BASE_URL, url).apply()

    fun getBaseUrl(context: Context): String? =
        getPrefs(context).getString(KEY_BASE_URL, null)

    fun setCompanyCode(context: Context, code: String) =
        getPrefs(context).edit().putString(KEY_COMPANY_CODE, code).apply()

    fun getCompanyCode(context: Context): String? =
        getPrefs(context).getString(KEY_COMPANY_CODE, null)

    fun setCompanyName(context: Context, name: String) =
        getPrefs(context).edit().putString(KEY_COMPANY_NAME, name).apply()

    fun getCompanyName(context: Context): String? =
        getPrefs(context).getString(KEY_COMPANY_NAME, null)
    fun setLoginName(context: Context, loginId: String) {
        getPrefs(context).edit().putString(KEY_LOGIN_NAME, loginId).apply()
    }

    fun getLoginName(context: Context): String? {
        return getPrefs(context).getString(KEY_LOGIN_NAME, "null")
    }

    // ── Day Start (local — logs start time per delivery+date) ────────────────
    private fun dayStartKey(deliveryId: String, date: String) = "day_start_${deliveryId}_$date"

    fun getDayStartTime(context: Context, deliveryId: String, date: String): String? =
        getPrefs(context).getString(dayStartKey(deliveryId, date), null)

    fun saveDayStartTime(context: Context, deliveryId: String, date: String, time: String) =
        getPrefs(context).edit().putString(dayStartKey(deliveryId, date), time).apply()

    // ── Picklist acceptance (local, per delivery-day key) ─────────────────────
    private fun acceptKey(deliveryId: String): String = "accepted_$deliveryId"

    fun getAcceptedPicklists(context: Context, deliveryId: String): MutableSet<String> =
        getPrefs(context).getStringSet(acceptKey(deliveryId), emptySet())?.toMutableSet()
            ?: mutableSetOf()

    fun acceptPicklist(context: Context, deliveryId: String, picklistNo: String) {
        val set = getAcceptedPicklists(context, deliveryId)
        set.add(picklistNo)
        getPrefs(context).edit().putStringSet(acceptKey(deliveryId), set).apply()
    }
}
