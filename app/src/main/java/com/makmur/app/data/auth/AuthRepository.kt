package com.makmur.app.data.auth

import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

internal data class AuthError(
    val message: String? = null,
    val errors: Map<String, String>? = null
)

internal class AuthRepository {
    private val gson = Gson()
    private val api = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:3007/api/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(AuthApi::class.java)

    suspend fun register(name: String, email: String, password: String): String {
        return api.register(RegisterRequest(name, email, password)).user.email
    }

    suspend fun login(email: String, password: String): LoginResponse {
        return api.login(LoginRequest(email, password))
    }

    suspend fun logout(session: LoginResponse, onRefreshed: (LoginResponse) -> Unit) {
        try {
            api.logout("Bearer " + session.accessToken)
        } catch (error: HttpException) {
            if (error.code() != 401) throw error
            val newTokens = try {
                api.refresh(RefreshRequest(session.refreshToken))
            } catch (refreshError: HttpException) {
                if (refreshError.code() == 401) return
                throw refreshError
            }
            onRefreshed(session.copy(accessToken = newTokens.accessToken, refreshToken = newTokens.refreshToken))
            api.logout("Bearer " + newTokens.accessToken)
        }
    }

    fun describe(error: Exception): AuthError = when (error) {
        is HttpException -> try {
            val json = error.response()?.errorBody()?.use { it.string() }
            val parsed = json?.let { gson.fromJson(it, AuthError::class.java) }
            parsed ?: AuthError("Permintaan gagal (HTTP " + error.code() + ").")
        } catch (_: JsonParseException) {
            AuthError("Gagal membaca jawaban server.")
        } catch (_: IOException) {
            AuthError("Gagal membaca jawaban server.")
        }
        is JsonParseException -> AuthError("Gagal membaca jawaban server.")
        is IOException -> AuthError("Tidak bisa menghubungi server MakMur. Pastikan backend menyala.")
        else -> AuthError("Terjadi kesalahan. Coba lagi.")
    }
}
