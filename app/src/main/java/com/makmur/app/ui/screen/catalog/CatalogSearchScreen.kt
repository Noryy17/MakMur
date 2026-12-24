package com.makmur.app.ui.screen.catalog

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.data.catalog.CatalogFilterOption
import java.text.NumberFormat
import java.util.Locale

private val rupiahLocale = Locale.forLanguageTag("id-ID")
private val priceLimits = listOf(15000, 25000, 35000)

private fun formatRupiah(price: Long): String =
    "Rp" + NumberFormat.getIntegerInstance(rupiahLocale).format(price)

@Composable
fun CatalogSearchScreen(
    onBack: () -> Unit,
    onOpenPlace: (Long) -> Unit,
    vm: CatalogSearchViewModel = viewModel()
) {
    val filters = vm.filters
    val taste = vm.categories.filter { it.type == "rasa" }
    val serving = vm.categories.filter { it.type == "penyajian" }
    val active = listOfNotNull(
        taste.find { it.id == filters.tasteId }?.name,
        serving.find { it.id == filters.servingId }?.name,
        filters.maxPrice?.let { "Maks. " + formatRupiah(it.toLong()) }
    )

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TextButton(onClick = onBack) { Text("Kembali") }
                Text(
                    "Cari dan filter",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                OutlinedTextField(
                    value = filters.query,
                    onValueChange = vm::editQuery,
                    label = { Text("Cari warung atau menu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterGroup("Rasa", "Semua", taste, filters.tasteId, vm::selectTaste)
                    FilterGroup("Penyajian", "Semua Tipe", serving, filters.servingId, vm::selectServing)
                    Text("Batas harga maksimal", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        priceLimits.forEach { limit ->
                            FilterChip(
                                selected = filters.maxPrice == limit,
                                onClick = { vm.selectPrice(limit) },
                                label = { Text(formatRupiah(limit.toLong())) }
                            )
                        }
                    }
                    if (active.isNotEmpty()) {
                        Text(
                            "Filter aktif: " + active.joinToString(" · "),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    TextButton(onClick = vm::reset, enabled = filters != SearchFilters()) {
                        Text("Reset Filter")
                    }
                }
            }

            when (val state = vm.state) {
                CatalogState.Idle, CatalogState.Loading -> item { CircularProgressIndicator() }
                is CatalogState.Failed -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        Button(onClick = vm::retry) { Text("Coba lagi") }
                    }
                }
                is CatalogState.Ready -> {
                    val result = state.data
                    if (result.places.isEmpty() && result.menus.isEmpty()) {
                        item {
                            // Teks sesuai SRS 4.1 bagian Pencarian.
                            Text(
                                "Kami belum menemukan hasil yang sesuai. Coba gunakan kata kunci lain " +
                                    "atau cari menu favoritmu di tempat makan lainnya.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (result.places.isNotEmpty()) {
                        item { Text("Tempat makan", style = MaterialTheme.typography.titleLarge) }
                    }
                    items(result.places, key = { "place-" + it.id }) { place ->
                        SearchCard(place.name, place.address) { onOpenPlace(place.id) }
                    }
                    if (result.menus.isNotEmpty()) {
                        item { Text("Menu", style = MaterialTheme.typography.titleLarge) }
                    }
                    items(result.menus, key = { "menu-" + it.menuId }) { menu ->
                        SearchCard(
                            title = menu.name,
                            subtitle = menu.placeName,
                            price = formatRupiah(menu.price)
                        ) { onOpenPlace(menu.placeId) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterGroup(
    label: String,
    allLabel: String,
    options: List<CatalogFilterOption>,
    selected: Long?,
    onSelect: (Long?) -> Unit
) {
    if (options.isEmpty()) return
    Text(label, style = MaterialTheme.typography.titleSmall)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Pilihan "Semua" sesuai SRS 4.1: mematikan filter pada kelompok ini.
        FilterChip(
            selected = selected == null,
            onClick = { if (selected != null) onSelect(selected) },
            label = { Text(allLabel) }
        )
        options.forEach { option ->
            FilterChip(
                selected = selected == option.id,
                onClick = { onSelect(option.id) },
                label = { Text(option.name) }
            )
        }
    }
}

@Composable
private fun SearchCard(title: String, subtitle: String, price: String? = null, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (price != null) Text(price, color = MaterialTheme.colorScheme.primary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
