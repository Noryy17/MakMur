package com.makmur.app.data

import com.google.gson.JsonParseException
import com.makmur.app.data.auth.AuthApi
import com.makmur.app.data.auth.RefreshRequest
import com.makmur.app.data.session.SessionStore
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

// Dipanggil OkHttp ketika server menjawab 401. Access token hanya berlaku 15 menit,
// jadi token baru diminta memakai refresh token lalu permintaan diulang satu kali.
internal object TokenRefresher : Authenticator {
    private val api by lazy { ApiClient.retrofit.create(AuthApi::class.java) }

    // synchronized: kalau beberapa permintaan gagal bersamaan, refresh cukup sekali.
    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val sentToken = response.request.header("Authorization") ?: return null
        if (response.priorResponse != null) return null
        val session = SessionStore.session.value ?: return null

        val newToken = if ("Bearer " + session.accessToken != sentToken) {
            session.accessToken
        } else {
            refresh(session.refreshToken) ?: return null
        }
        return response.request.newBuilder().header("Authorization", "Bearer $newToken").build()
    }

    private fun refresh(refreshToken: String): String? {
        val result = try {
            api.refresh(RefreshRequest(refreshToken)).execute()
        } catch (error: JsonParseException) {
            throw IOException("Jawaban refresh tidak terbaca.", error)
        }
        // 401 berarti sesi benar-benar berakhir, pengguna harus masuk lagi.
        if (result.code() == 401) SessionStore.expire(refreshToken)
        val tokens = result.body() ?: return null
        SessionStore.replaceTokens(refreshToken, tokens.accessToken, tokens.refreshToken)
        return tokens.accessToken
    }
}
