package com.makmur.app.data.auth

import com.makmur.app.data.ApiClient
import com.makmur.app.data.session.Session
import com.makmur.app.data.session.SessionStore
import retrofit2.HttpException

internal class AuthRepository {
    private val publicApi = ApiClient.retrofit.create(AuthApi::class.java)
    private val accountApi = ApiClient.authorized.create(AuthApi::class.java)

    suspend fun register(name: String, email: String, password: String): String =
        publicApi.register(RegisterRequest(name, email, password)).user.email

    suspend fun login(email: String, password: String) {
        val result = publicApi.login(LoginRequest(email, password))
        SessionStore.save(Session(result.user, result.accessToken, result.refreshToken))
    }

    // Mengambil nama dan role terbaru dari server untuk sesi yang tersimpan.
    suspend fun refreshProfile() = SessionStore.updateUser(accountApi.me().user)

    suspend fun logout() {
        try {
            accountApi.logout()
        } catch (error: HttpException) {
            // 401 berarti sesi di server memang sudah tidak berlaku.
            if (error.code() != 401) throw error
        }
        SessionStore.clear()
    }
}
