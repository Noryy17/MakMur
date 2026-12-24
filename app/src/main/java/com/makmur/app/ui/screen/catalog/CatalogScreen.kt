package com.makmur.app.ui.screen.catalog

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.makmur.app.data.catalog.FoodMenu
import com.makmur.app.ui.format.formatDate
import com.makmur.app.ui.format.formatRupiah

@Composable
fun CatalogScreen(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
    onSearch: () -> Unit,
    onOpenPlace: (Long) -> Unit,
    onAdmin: (() -> Unit)? = null,
    vm: CatalogViewModel = viewModel()
) {
    // Dimuat ulang setiap layar dibuka, jadi perubahan dari Admin langsung terlihat.
    LaunchedEffect(vm) { vm.loadPlaces() }
    CatalogPage {
        LazyColumn(
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TextButton(onClick = onAction) { Text(actionLabel) }
                Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                Text(subtitle, style = MaterialTheme.typography.titleMedium)
            }
            item {
                // Pintu masuk ke halaman pencarian dan filter (SRS 4.1, kolom pencarian cepat).
                OutlinedButton(onClick = onSearch, modifier = Modifier.fillMaxWidth()) {
                    Text("Cari warung, menu, atau filter harga")
                }
            }
            if (onAdmin != null) item {
                Button(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) { Text("Menu Admin") }
            }
            item { Text("Tempat makan", style = MaterialTheme.typography.titleLarge) }
            when (val state = vm.places) {
                CatalogState.Idle, CatalogState.Loading -> item { CircularProgressIndicator() }
                is CatalogState.Failed -> item { CatalogError(state.message, vm::loadPlaces) }
                is CatalogState.Ready -> {
                    if (state.data.isEmpty()) item { Text("Belum ada tempat makan.") }
                    items(state.data, key = { it.id }) { place ->
                        OutlinedCard(
                            onClick = { onOpenPlace(place.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(place.name, style = MaterialTheme.typography.titleMedium)
                                Text(place.address, style = MaterialTheme.typography.bodyMedium)
                                Text("Lihat menu", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceDetailScreen(id: Long, onBack: () -> Unit, vm: CatalogViewModel = viewModel()) {
    val context = LocalContext.current
    var copied by remember(id) { mutableStateOf(false) }
    LaunchedEffect(id) { vm.loadPlace(id) }

    CatalogPage {
        LazyColumn(
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { TextButton(onClick = onBack) { Text("Kembali") } }
            when (val state = vm.detail) {
                CatalogState.Idle, CatalogState.Loading -> item { CircularProgressIndicator() }
                is CatalogState.Failed -> item { CatalogError(state.message) { vm.loadPlace(id) } }
                is CatalogState.Ready -> {
                    item {
                        Text(state.data.place.name, style = MaterialTheme.typography.headlineMedium)
                        Text(state.data.place.address)
                        TextButton(onClick = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText("Alamat tempat makan", state.data.place.address))
                            copied = clipboard != null
                        }) { Text(if (copied) "Alamat disalin" else "Salin alamat") }
                    }
                    item { Text("Menu", style = MaterialTheme.typography.titleLarge) }
                    if (state.data.menus.isEmpty()) item { Text("Belum ada menu.") }
                    items(state.data.menus, key = { it.id }) { menu -> MenuCard(menu) }
                    item {
                        Text(
                            "Harga dapat berubah sewaktu-waktu. Sebelum membeli, pastikan kembali harga kepada penjual.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogPage(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) { content() }
    }
}

@Composable
private fun CatalogError(message: String, retry: () -> Unit) {
    Text(message, color = MaterialTheme.colorScheme.error)
    Button(onClick = retry) { Text("Coba lagi") }
}

@Composable
private fun MenuCard(menu: FoodMenu) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        // Foto bersifat opsional (REQ-MENU-003). Kartu tetap utuh kalau foto kosong.
        if (!menu.photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = menu.photoUrl,
                contentDescription = "Foto " + menu.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(160.dp)
            )
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(menu.name, style = MaterialTheme.typography.titleMedium)
            Text(formatRupiah(menu.price), color = MaterialTheme.colorScheme.primary)
            if (menu.categories.isNotEmpty()) {
                Text(menu.categories.joinToString(" · ") { it.name })
            }
            if (menu.available != null) Text(if (menu.available) "Tersedia" else "Tidak tersedia")
            Text("Harga diverifikasi " + formatDate(menu.verifiedAt), style = MaterialTheme.typography.bodySmall)
        }
    }
}
