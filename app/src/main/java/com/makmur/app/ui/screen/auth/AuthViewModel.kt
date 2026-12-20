package com.makmur.app.ui.screen.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.app.data.auth.AuthRepository
import com.makmur.app.data.auth.LoginResponse
import com.makmur.app.data.auth.MakMurUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()
    private var session by mutableStateOf<LoginResponse?>(null)

    val user: MakMurUser? get() = session?.user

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

    fun register(name: String, email: String, password: String) = request {
        loginEmail = repository.register(name, email, password)
        registeredEmail = loginEmail
        successMessage = "Akun berhasil dibuat. Silakan masuk."
    }

    fun login(email: String, password: String) = request {
        session = repository.login(email, password)
        loginEmail = ""
    }

    fun logout() {
        val currentSession = session ?: return
        request {
            repository.logout(currentSession) { refreshedSession -> session = refreshedSession }
            session = null
        }
    }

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
                val problem = repository.describe(error)
                message = problem.message
                fieldErrors = problem.errors.orEmpty()
            } finally {
                busy = false
            }
        }
    }
}
