package com.example.patientapp.services

import android.content.Context

object SessionManager {
    private const val PREFS_NAME = "patient_app_session"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_CORREO = "correo"

    fun saveSession(context: Context, correo: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_CORREO, correo)
            .apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getCorreo(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CORREO, "jesus@gmail.com") ?: "jesus@gmail.com"
    }

    fun clearSession(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}