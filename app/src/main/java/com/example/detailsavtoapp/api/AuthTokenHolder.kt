package com.example.detailsavtoapp.api

/**
 * Хранит токен авторизации. Обновляйте после login/register.
 * Для эмулятора: http://10.0.2.2:8080/
 * Для реального устройства: http://<IP_компьютера>:8080/
 */
object AuthTokenHolder {
    @Volatile
    var token: String? = null
        private set

    fun setToken(newToken: String?) {
        token = newToken
    }

    fun clearToken() {
        token = null
    }

    fun isLoggedIn(): Boolean = token != null
}
