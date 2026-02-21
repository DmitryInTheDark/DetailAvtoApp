package com.example.detailsavtoapp.data

import android.content.Context
import com.example.detailsavtoapp.api.AuthTokenHolder
import com.example.detailsavtoapp.api.model.Role
import com.example.detailsavtoapp.api.model.auth.AuthResponse
import androidx.core.content.edit

object SessionStorage {

    private const val PREFS_NAME = "session_prefs"
    private const val KEY_TOKEN = "token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_ROLE = "role"
    private const val KEY_NAME = "name"
    private const val KEY_EMAIL = "email"

    fun saveAuth(context: Context, auth: AuthResponse) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString(KEY_TOKEN, auth.token)
                .putLong(KEY_USER_ID, auth.userId)
                .putString(KEY_ROLE, auth.role.name)
                .putString(KEY_NAME, auth.name)
                .putString(KEY_EMAIL, auth.email)
        }
        AuthTokenHolder.setToken(auth.token)
    }

    fun loadAuth(context: Context): AuthResponse? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        val userId = prefs.getLong(KEY_USER_ID, -1L)
        val roleName = prefs.getString(KEY_ROLE, null) ?: return null
        val name = prefs.getString(KEY_NAME, null) ?: ""
        val email = prefs.getString(KEY_EMAIL, null) ?: ""

        val role = runCatching { Role.valueOf(roleName) }.getOrNull() ?: return null

        AuthTokenHolder.setToken(token)
        return AuthResponse(
            token = token,
            userId = userId,
            role = role,
            name = name,
            email = email
        )
    }

    fun clear(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { clear() }
        AuthTokenHolder.clearToken()
    }
}

