package com.example.lelangonline.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("LelangPrefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_ID = "user_id"
        const val KEY_USERNAME = "username"
        const val KEY_NAME = "name"
        const val KEY_ROLE = "role" // "masyarakat", "petugas", "administrator"
        const val ROLE_MASYARAKAT = "masyarakat"
        const val ROLE_PETUGAS = "petugas"
        const val ROLE_ADMIN = "administrator"
    }

    fun saveUserSession(id: Int, username: String, name: String, role: String) {
        prefs.edit().apply {
            putInt(KEY_ID, id)
            putString(KEY_USERNAME, username)
            putString(KEY_NAME, name)
            putString(KEY_ROLE, role)
            apply()
        }
    }

    fun getUserId(): Int = prefs.getInt(KEY_ID, -1)
    fun getUserRole(): String? = prefs.getString(KEY_ROLE, null)
    fun getUserName(): String? = prefs.getString(KEY_NAME, null)

    fun isLoggedIn(): Boolean = prefs.getInt(KEY_ID, -1) != -1

    fun logout() {
        prefs.edit().clear().apply()
    }
}
