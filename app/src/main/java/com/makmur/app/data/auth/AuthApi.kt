package com.makmur.app.data.auth

import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

internal data class RegisterRequest(val name: String, val email: String, val password: String)
internal data class LoginRequest(val email: String, val password: String)
internal data class RefreshRequest(val refreshToken: String)

data class MakMurUser(
    @SerializedName("user_id") val id: Int,
    val name: String,
    val email: String,
    val role: String
) {
    val isAdmin: Boolean get() = role == "admin"
}

internal data class UserResponse(val user: MakMurUser)
internal data class LoginResponse(
    val user: MakMurUser,
    val accessToken: String,
    val refreshToken: String
)
internal data class TokenResponse(val accessToken: String, val refreshToken: String)
internal data class MessageResponse(val message: String)

internal interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): UserResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // Dipakai TokenRefresher, yang berjalan di thread jaringan milik OkHttp.
    @POST("auth/refresh")
    fun refresh(@Body request: RefreshRequest): Call<TokenResponse>

    @GET("auth/me")
    suspend fun me(): UserResponse

    @POST("auth/logout")
    suspend fun logout(): MessageResponse
}
