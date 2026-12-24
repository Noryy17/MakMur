package com.makmur.app.data.catalog

import com.google.gson.annotations.SerializedName
import com.makmur.app.data.ApiClient
import retrofit2.http.GET
import retrofit2.http.Path

data class FoodPlace(
    @SerializedName("place_id") val id: Long,
    val name: String,
    val address: String
)

data class FoodCategory(
    @SerializedName("category_id") val id: Long,
    val name: String,
    val type: String
)

data class FoodMenu(
    @SerializedName("menu_id") val id: Long,
    val name: String,
    val price: Long,
    @SerializedName("photo_url") val photoUrl: String?,
    val available: Boolean?,
    @SerializedName("verified_at") val verifiedAt: String,
    val categories: List<FoodCategory>
)

data class PlaceDetail(val place: FoodPlace, val menus: List<FoodMenu>)
internal data class PlaceListResponse(val places: List<FoodPlace>)

internal interface CatalogApi {
    @GET("places")
    suspend fun places(): PlaceListResponse

    @GET("places/{id}")
    suspend fun place(@Path("id") id: Long): PlaceDetail
}

internal class CatalogRepository {
    private val api = ApiClient.retrofit.create(CatalogApi::class.java)

    suspend fun places(): List<FoodPlace> = api.places().places
    suspend fun place(id: Long): PlaceDetail = api.place(id)
}
