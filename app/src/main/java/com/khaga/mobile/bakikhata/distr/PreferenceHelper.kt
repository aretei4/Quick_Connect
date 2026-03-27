package com.khaga.mobile.bakikhata.distr


import android.content.Context
import android.content.SharedPreferences

object PreferenceHelper {
    private const val PREF_NAME = "my_prefs"
    private const val KEY_LOGGED_IN = "is_logged_in"
    private const val KEY_LOGIN_ID = "login_id"

    private const val KEY_LOGIN_NAME = "login_NAME"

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
    fun setLoginName(context: Context, loginId: String) {
        getPrefs(context).edit().putString(KEY_LOGIN_NAME, loginId).apply()
    }

    fun getLoginName(context: Context): String? {
        return getPrefs(context).getString(KEY_LOGIN_NAME, "null")
    }

}
