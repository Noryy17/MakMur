package com.makmur.app.ui.screen.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.app.data.toApiError
import com.makmur.app.ui.screen.catalog.CatalogState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Perilaku yang sama untuk semua halaman kelola: memuat data, menyimpan, dan menampilkan pesan.
abstract class AdminViewModel<T> : ViewModel() {
    private var loadJob: Job? = null

    var data by mutableStateOf<CatalogState<T>>(CatalogState.Idle)
        private set
    var busy by mutableStateOf(false)
        private set
    var notice by mutableStateOf<String?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var fieldErrors by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    protected abstract suspend fun fetch(): T

    fun load() {
        if (data !is CatalogState.Ready) data = CatalogState.Loading
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            data = try {
                CatalogState.Ready(fetch())
            } catch (problem: CancellationException) {
                throw problem
            } catch (problem: Exception) {
                CatalogState.Failed(problem.toApiError().message ?: "Data gagal dimuat. Coba lagi.")
            }
        }
    }

    fun clearMessages() {
        notice = null
        error = null
        fieldErrors = emptyMap()
    }

    // Kalau isian salah, permintaan tidak dikirim dan kolom yang salah ditandai.
    protected fun submit(errors: Map<String, String> = emptyMap(), onDone: () -> Unit, action: suspend () -> String) {
        if (busy) return
        clearMessages()
        if (errors.isNotEmpty()) {
            fieldErrors = errors
            error = "Periksa kembali kolom yang ditandai."
            return
        }
        busy = true
        viewModelScope.launch {
            try {
                notice = action()
                onDone()
                load()
            } catch (problem: CancellationException) {
                throw problem
            } catch (problem: Exception) {
                val detail = problem.toApiError()
                error = detail.message ?: "Perubahan gagal disimpan. Coba lagi."
                fieldErrors = detail.errors.orEmpty()
            } finally {
                busy = false
            }
        }
    }
}
