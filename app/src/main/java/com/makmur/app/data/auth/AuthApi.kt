package com.makmur.app.data.auth

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

internal data class RegisterRequest(val name: String, val email: String, val password: String)
internal data class LoginRequest(val email: String, val password: String)
internal data class RefreshRequest(val refreshToken: String)

data class MakMurUser(
    @SerializedName("user_id") val id: Int,
    val name: String,
    val email: String,
    val role: String
)

internal data class RegisterResponse(val user: MakMurUser)
internal data class LoginResponse(
    val user: MakMurUser,
    val accessToken: String,
    val refreshToken: String
)
internal data class TokenResponse(val accessToken: String, val refreshToken: String)
internal data class MessageResponse(val message: String)

internal interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): TokenResponse

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") bearer: String): MessageResponse
}
