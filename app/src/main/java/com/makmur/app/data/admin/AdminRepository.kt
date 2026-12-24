package com.makmur.app.data.admin

import com.google.gson.annotations.SerializedName
import com.makmur.app.data.ApiClient
import com.makmur.app.data.catalog.CatalogRepository
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.data.catalog.PlaceDetail
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class AdminCategory(
    @SerializedName("category_id") val id: Long,
    val name: String,
    val type: String,
    @SerializedName("menu_count") val menuCount: Int
)

data class MenuInput(
    val name: String,
    val price: Long,
    @SerializedName("verified_at") val verifiedAt: String,
    @SerializedName("category_ids") val categoryIds: List<Long>,
    @SerializedName("photo_url") val photoUrl: String?
)

internal data class PlaceInput(val name: String, val address: String)
internal data class CategoryInput(val name: String, val type: String?)
internal data class CategoryListResponse(val categories: List<AdminCategory>)
internal data class AdminMessage(val message: String)

internal interface AdminApi {
    @POST("admin/places")
    suspend fun addPlace(@Body input: PlaceInput): AdminMessage

    @PUT("admin/places/{id}")
    suspend fun updatePlace(@Path("id") id: Long, @Body input: PlaceInput): AdminMessage

    @DELETE("admin/places/{id}")
    suspend fun deletePlace(@Path("id") id: Long): AdminMessage

    @GET("admin/categories")
    suspend fun categories(): CategoryListResponse

    @POST("admin/categories")
    suspend fun addCategory(@Body input: CategoryInput): AdminMessage

    @PUT("admin/categories/{id}")
    suspend fun updateCategory(@Path("id") id: Long, @Body input: CategoryInput): AdminMessage

    @DELETE("admin/categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Long): AdminMessage

    @POST("admin/places/{id}/menus")
    suspend fun addMenu(@Path("id") placeId: Long, @Body input: MenuInput): AdminMessage

    @PUT("admin/menus/{id}")
    suspend fun updateMenu(@Path("id") id: Long, @Body input: MenuInput): AdminMessage

    @DELETE("admin/menus/{id}")
    suspend fun deleteMenu(@Path("id") id: Long): AdminMessage
}

// Setiap fungsi simpan dan hapus mengembalikan pesan sukses dari server.
internal class AdminRepository {
    private val api = ApiClient.authorized.create(AdminApi::class.java)
    private val catalog = CatalogRepository()

    suspend fun places(): List<FoodPlace> = catalog.places()
    suspend fun place(id: Long): PlaceDetail = catalog.place(id)
    suspend fun categories(): List<AdminCategory> = api.categories().categories

    suspend fun savePlace(id: Long?, name: String, address: String): String {
        val input = PlaceInput(name, address)
        return (if (id == null) api.addPlace(input) else api.updatePlace(id, input)).message
    }

    suspend fun deletePlace(id: Long): String = api.deletePlace(id).message

    suspend fun saveCategory(id: Long?, name: String, type: String): String =
        (if (id == null) api.addCategory(CategoryInput(name, type))
        else api.updateCategory(id, CategoryInput(name, null))).message

    suspend fun deleteCategory(id: Long): String = api.deleteCategory(id).message

    suspend fun saveMenu(id: Long?, placeId: Long, input: MenuInput): String =
        (if (id == null) api.addMenu(placeId, input) else api.updateMenu(id, input)).message

    suspend fun deleteMenu(id: Long): String = api.deleteMenu(id).message
}
