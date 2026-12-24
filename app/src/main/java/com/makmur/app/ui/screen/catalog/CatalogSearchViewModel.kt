package com.makmur.app.ui.screen.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.app.data.catalog.CatalogFilterOption
import com.makmur.app.data.catalog.CatalogSearchRepository
import com.makmur.app.data.catalog.CatalogSearchResults
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Pilihan pencarian yang sedang aktif. null berarti "Semua".
data class SearchFilters(
    val query: String = "",
    val tasteId: Long? = null,
    val servingId: Long? = null,
    val maxPrice: Int? = null
)

class CatalogSearchViewModel : ViewModel() {
    private val repository = CatalogSearchRepository()
    private var searchJob: Job? = null

    var filters by mutableStateOf(SearchFilters())
        private set
    var categories by mutableStateOf<List<CatalogFilterOption>>(emptyList())
        private set
    var state by mutableStateOf<CatalogState<CatalogSearchResults>>(CatalogState.Idle)
        private set

    init {
        load()
    }

    fun editQuery(value: String) {
        filters = filters.copy(query = value.take(100))
        load(waitForTyping = true)
    }

    // Menekan pilihan yang sama dua kali akan mematikannya lagi.
    fun selectTaste(id: Long?) {
        filters = filters.copy(tasteId = id.takeUnless { it == filters.tasteId })
        load()
    }

    fun selectServing(id: Long?) {
        filters = filters.copy(servingId = id.takeUnless { it == filters.servingId })
        load()
    }

    fun selectPrice(price: Int) {
        filters = filters.copy(maxPrice = price.takeUnless { it == filters.maxPrice })
        load()
    }

    fun reset() {
        filters = SearchFilters()
        load()
    }

    fun retry() = load()

    private fun load(waitForTyping: Boolean = false) {
        // Pencarian lama dibatalkan supaya hasil yang datang terlambat tidak menimpa hasil baru.
        searchJob?.cancel()
        val current = filters
        state = CatalogState.Loading
        searchJob = viewModelScope.launch {
            try {
                if (waitForTyping) delay(300)
                val result = repository.search(current.query, current.tasteId, current.servingId, current.maxPrice)
                if (current != filters) return@launch
                categories = result.categories
                state = CatalogState.Ready(result)
            } catch (error: CancellationException) {
                throw error
            } catch (error: HttpException) {
                state = CatalogState.Failed(
                    if (error.code() == 400) "Filter tidak valid. Tekan Reset Filter."
                    else "Pencarian gagal. Coba lagi."
                )
            } catch (_: IOException) {
                state = CatalogState.Failed("Tidak bisa terhubung ke server MakMur.")
            } catch (_: Exception) {
                state = CatalogState.Failed("Hasil pencarian gagal dibaca.")
            }
        }
    }
}
