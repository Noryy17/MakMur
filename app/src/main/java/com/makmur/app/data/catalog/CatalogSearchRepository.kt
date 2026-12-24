package com.makmur.app.data.catalog

import com.google.gson.annotations.SerializedName
import com.makmur.app.data.ApiClient
import retrofit2.http.GET
import retrofit2.http.Query

// Satu pilihan filter kategori dari API. type berisi "rasa" atau "penyajian".
data class CatalogFilterOption(
    @SerializedName("category_id") val id: Long,
    val name: String,
    val type: String
)

// Satu menu hasil pencarian, lengkap dengan warung pemiliknya.
data class MenuSearchResult(
    @SerializedName("menu_id") val menuId: Long,
    val name: String,
    val price: Long,
    @SerializedName("place_id") val placeId: Long,
    @SerializedName("place_name") val placeName: String
)

data class CatalogSearchResults(
    val categories: List<CatalogFilterOption>,
    val places: List<FoodPlace>,
    val menus: List<MenuSearchResult>
)

internal interface CatalogSearchApi {
    // Parameter bernilai null tidak dikirim oleh Retrofit, artinya filter tidak aktif.
    @GET("places/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("taste") tasteId: Long?,
        @Query("serving") servingId: Long?,
        @Query("maxPrice") maxPrice: Int?
    ): CatalogSearchResults
}

internal class CatalogSearchRepository {
    private val api = ApiClient.retrofit.create(CatalogSearchApi::class.java)

    suspend fun search(query: String, tasteId: Long?, servingId: Long?, maxPrice: Int?) =
        api.search(query.trim(), tasteId, servingId, maxPrice)
}
