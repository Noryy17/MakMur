package com.makmur.app

import android.app.Application
import com.makmur.app.data.session.SessionStore

// Dijalankan sekali saat aplikasi dibuka, sebelum layar pertama tampil.
class MakMurApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SessionStore.init(this)
    }
}
