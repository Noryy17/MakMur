package com.makmur.app.ui.screen.home

import androidx.compose.runtime.Composable
import com.makmur.app.ui.screen.catalog.CatalogScreen

@Composable
fun GuestHomeScreen(onBack: () -> Unit, onSearch: () -> Unit, onOpenPlace: (Long) -> Unit) {
    CatalogScreen(
        title = "Mode Tamu",
        subtitle = "Selamat datang di aplikasi MakMur",
        actionLabel = "Kembali ke halaman awal",
        onAction = onBack,
        onSearch = onSearch,
        onOpenPlace = onOpenPlace
    )
}
