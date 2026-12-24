package com.makmur.app.ui.screen.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.app.data.auth.AuthRepository
import com.makmur.app.data.session.Session
import com.makmur.app.data.session.SessionStore
import com.makmur.app.data.toApiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    // null berarti belum masuk atau sesi sudah berakhir.
    val session: StateFlow<Session?> = SessionStore.session

    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var fieldErrors by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var registeredEmail by mutableStateOf<String?>(null)
        private set
    var successMessage by mutableStateOf<String?>(null)
        private set
    var loginEmail by mutableStateOf("")
        private set

    init {
        if (session.value != null) checkSavedSession()
    }

    // Saat aplikasi dibuka lagi, sesi tersimpan dicek ke server.
    // Kalau server sedang mati, profil terakhir tetap dipakai.
    private fun checkSavedSession() {
        viewModelScope.launch {
            try {
                repository.refreshProfile()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // Sesi yang ditolak server sudah dihapus oleh TokenRefresher.
            }
        }
    }

    fun register(name: String, email: String, password: String) = request {
        loginEmail = repository.register(name, email, password)
        registeredEmail = loginEmail
        successMessage = "Akun berhasil dibuat. Silakan masuk."
    }

    fun login(email: String, password: String) = request {
        repository.login(email, password)
        loginEmail = ""
    }

    fun logout() = request { repository.logout() }

    fun clearRegistration() {
        registeredEmail = null
    }

    fun clearErrors() {
        message = null
        successMessage = null
        fieldErrors = emptyMap()
    }

    private fun request(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        clearErrors()
        viewModelScope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val problem = error.toApiError()
                message = problem.message
                fieldErrors = problem.errors.orEmpty()
            } finally {
                busy = false
            }
        }
    }
}
