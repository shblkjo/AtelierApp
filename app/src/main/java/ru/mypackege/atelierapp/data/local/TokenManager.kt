package ru.mypackege.atelierapp.data.local
import android.content.Context
import ru.mypackege.atelierapp.data.model.auth.AuthResponse

/**
 * Класс для управления JWT-токеном пользователя.
 *
 * Обеспечивает сохранение, получение и удаление токена
 * с использованием SharedPreferences.
 */
class TokenManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "atelier_auth",
        Context.MODE_PRIVATE
    )

    fun saveAuth(response: AuthResponse) {

        preferences.edit()
            .putString("token", response.token)
            .putLong("userId", response.userId)
            .putString("username", response.username)
            .putString("role", response.role)
            .putString("firstName", response.firstName)
            .putString("lastName", response.lastName)
            .apply()
    }

    fun getValidToken(): String? {

        val token = getToken() ?: return null
        try {
            val parts = token.split(".")

            if (parts.size != 3) {
                logout()
                return null
            }
            val payload = String(
                android.util.Base64.decode(
                    parts[1],
                    android.util.Base64.URL_SAFE or
                            android.util.Base64.NO_WRAP or
                            android.util.Base64.NO_PADDING
                )
            )

            val json = org.json.JSONObject(payload)
            val expiration = json.getLong("exp")
            val currentTime = System.currentTimeMillis() / 1000

            if (currentTime >= expiration) {
                logout()
                return null
            }
            return token

        } catch (e: Exception) {
            logout()
            return null
        }
    }
    fun getToken(): String? {
        return preferences.getString("token", null)
    }

    fun getRole(): String? {
        return preferences.getString("role", null)
    }

    fun isLoggedIn(): Boolean {
        return getValidToken() != null
    }

    fun logout() {
        preferences.edit().clear().apply()
    }
}