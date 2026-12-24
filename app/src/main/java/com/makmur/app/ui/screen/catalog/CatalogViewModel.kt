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
import kotlinx.coroutines.Job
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
    private var placesJob: Job? = null
    private var detailJob: Job? = null

    var places by mutableStateOf<CatalogState<List<FoodPlace>>>(CatalogState.Idle)
        private set

    var detail by mutableStateOf<CatalogState<PlaceDetail>>(CatalogState.Idle)
        private set

    // Data lama tetap tampil selama data baru diambil, supaya layar tidak berkedip.
    fun loadPlaces() {
        if (places !is CatalogState.Ready) places = CatalogState.Loading
        placesJob?.cancel()
        placesJob = viewModelScope.launch {
            places = fetch { repository.places() }
        }
    }

    fun loadPlace(id: Long) {
        if (detail !is CatalogState.Ready) detail = CatalogState.Loading
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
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
