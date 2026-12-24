package com.makmur.app.data

import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

// message untuk pesan umum, errors untuk pesan per kolom, misalnya errors["email"].
data class ApiError(
    val message: String? = null,
    val errors: Map<String, String>? = null
)

// Mengubah semua jenis kegagalan menjadi pesan yang bisa dibaca pengguna.
fun Exception.toApiError(): ApiError = when (this) {
    is HttpException -> try {
        val json = response()?.errorBody()?.use { it.string() }
        json?.let { Gson().fromJson(it, ApiError::class.java) }
            ?: ApiError("Permintaan gagal (HTTP " + code() + ").")
    } catch (_: JsonParseException) {
        ApiError("Gagal membaca jawaban server.")
    } catch (_: IOException) {
        ApiError("Gagal membaca jawaban server.")
    }
    is JsonParseException -> ApiError("Gagal membaca jawaban server.")
    is SocketTimeoutException -> ApiError("Server terlalu lama merespons. Coba lagi sebentar lagi.")
    is IOException -> ApiError("Tidak bisa menghubungi server MakMur. Pastikan backend menyala.")
    else -> ApiError("Terjadi kesalahan. Coba lagi.")
}
