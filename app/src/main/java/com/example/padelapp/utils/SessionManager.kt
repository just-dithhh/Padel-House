package com.example.padelapp.utils

import android.content.Context

class SessionManager(context: Context) {

    private val prefs =
        context.getSharedPreferences(
            "PADEL_APP",
            Context.MODE_PRIVATE
        )

    fun saveLogin(
        token: String,
        userId: Int,
        name: String,
        email: String,
        role: String
    ) {
        prefs.edit()
            .putString("TOKEN", token)
            .putInt("USER_ID", userId)
            .putString("NAME", name)
            .putString("EMAIL", email)
            .putString("ROLE", role)
            .putString("USER_NAME", name)
            .putString("USER_EMAIL", email)
            .putString("USER_ROLE", role)
            .apply()
    }

    fun getToken(): String {
        return prefs.getString(
            "TOKEN",
            ""
        ) ?: ""
    }

    fun getName(): String {
        return prefs.getString(
            "NAME",
            prefs.getString("USER_NAME", "") ?: ""
        ) ?: ""
    }

    fun getEmail(): String {
        return prefs.getString(
            "EMAIL",
            prefs.getString("USER_EMAIL", "") ?: ""
        ) ?: ""
    }

    fun getRole(): String {
        return prefs.getString(
            "ROLE",
            prefs.getString("USER_ROLE", "") ?: ""
        ) ?: ""
    }

    fun isLoggedIn(): Boolean {
        return getToken().isNotEmpty()
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
