package com.makmur.app.ui.screen.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.app.data.catalog.CatalogRepository
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.data.catalog.PlaceDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface CatalogState<out T> {
    data object Idle : CatalogState<Nothing>
    data object Loading : CatalogState<Nothing>
    data class Ready<T>(val data: T) : CatalogState<T>
    data class Failed(val message: String) : CatalogState<Nothing>
}

class CatalogViewModel : ViewModel() {
    private val repository = CatalogRepository()

    var places by mutableStateOf<CatalogState<List<FoodPlace>>>(CatalogState.Idle)
        private set

    var detail by mutableStateOf<CatalogState<PlaceDetail>>(CatalogState.Idle)
        private set

    fun loadPlaces() {
        if (places == CatalogState.Loading) return
        places = CatalogState.Loading
        viewModelScope.launch {
            places = fetch { repository.places() }
        }
    }

    fun loadPlace(id: Long) {
        if (detail == CatalogState.Loading) return
        detail = CatalogState.Loading
        viewModelScope.launch {
            detail = fetch { repository.place(id) }
        }
    }

    private suspend fun <T> fetch(request: suspend () -> T): CatalogState<T> =
        try {
            CatalogState.Ready(request())
        } catch (error: CancellationException) {
            throw error
        } catch (error: HttpException) {
            CatalogState.Failed(
                if (error.code() == 404) "Tempat makan tidak ditemukan."
                else "Katalog gagal dimuat. Coba lagi."
            )
        } catch (_: IOException) {
            CatalogState.Failed("Tidak bisa terhubung ke server MakMur.")
        } catch (_: Exception) {
            CatalogState.Failed("Data katalog gagal dibaca.")
        }
}
