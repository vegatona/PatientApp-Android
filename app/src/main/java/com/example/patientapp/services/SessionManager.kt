package com.example.patientapp.services

import android.content.Context
import android.content.SharedPreferences

object SessionManager {
    private const val PREFS_NAME = "patient_app_session"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_CORREO = "correo"
    private const val KEY_TOKEN = "jwt_token"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    private fun getPrefs(context: Context): SharedPreferences {
        init(context)
        return prefs!!
    }

    fun saveSession(context: Context, correo: String, token: String) {
        getPrefs(context).edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_CORREO, correo)
            .putString(KEY_TOKEN, token)
            .apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getCorreo(context: Context): String {
        return getPrefs(context).getString(KEY_CORREO, "jesus@gmail.com") ?: "jesus@gmail.com"
    }

    fun getToken(): String? {
        return prefs?.getString(KEY_TOKEN, null)
    }

    fun clearSession(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}