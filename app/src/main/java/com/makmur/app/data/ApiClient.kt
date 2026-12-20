package com.makmur.app.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Satu-satunya tempat alamat server ditulis.
// 10.0.2.2 adalah alamat laptop kalau dilihat dari emulator.
internal object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3007/api/"

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
