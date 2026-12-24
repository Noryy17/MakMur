package com.makmur.app.data.session

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.makmur.app.data.auth.MakMurUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Session(val user: MakMurUser, val accessToken: String, val refreshToken: String)

// Satu-satunya tempat sesi login disimpan. Isinya bertahan walau aplikasi ditutup.
// File berada di penyimpanan pribadi aplikasi dan dikecualikan dari backup.
object SessionStore {
    private const val KEY = "session"
    private val gson = Gson()
    private lateinit var prefs: SharedPreferences
    private val state = MutableStateFlow<Session?>(null)

    val session: StateFlow<Session?> = state.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences("makmur_session", Context.MODE_PRIVATE)
        state.value = try {
            prefs.getString(KEY, null)?.let { gson.fromJson(it, Session::class.java) }
        } catch (_: JsonParseException) {
            null
        }
    }

    @Synchronized
    fun save(session: Session) {
        prefs.edit().putString(KEY, gson.toJson(session)).apply()
        state.value = session
    }

    @Synchronized
    fun clear() {
        prefs.edit().remove(KEY).apply()
        state.value = null
    }

    @Synchronized
    fun updateUser(user: MakMurUser) {
        val current = state.value ?: return
        if (current.user.id == user.id) save(current.copy(user = user))
    }

    // Token hanya diganti kalau sesi yang diperbarui masih sesi yang sama.
    @Synchronized
    fun replaceTokens(oldRefresh: String, access: String, refresh: String) {
        val current = state.value ?: return
        if (current.refreshToken == oldRefresh) {
            save(current.copy(accessToken = access, refreshToken = refresh))
        }
    }

    @Synchronized
    fun expire(oldRefresh: String) {
        if (state.value?.refreshToken == oldRefresh) clear()
    }
}
