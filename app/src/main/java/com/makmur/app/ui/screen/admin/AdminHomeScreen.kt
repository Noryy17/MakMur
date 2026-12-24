package com.makmur.app.ui.screen.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminHomeScreen(onBack: () -> Unit, onPlaces: () -> Unit, onCategories: () -> Unit) {
    AdminPage(title = "Menu Admin", onBack = onBack) {
        item { AdminMenuCard("Tempat makan dan menu", "Kelola warung, menu, harga, dan tanggal verifikasi.", onPlaces) }
        item { AdminMenuCard("Kategori", "Kelola pilihan rasa dan cara penyajian.", onCategories) }
    }
}

@Composable
private fun AdminMenuCard(title: String, detail: String, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
