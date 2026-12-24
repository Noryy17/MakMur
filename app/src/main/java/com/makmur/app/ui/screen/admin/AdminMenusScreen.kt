package com.makmur.app.ui.screen.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.data.admin.AdminCategory
import com.makmur.app.data.admin.AdminRepository
import com.makmur.app.data.admin.MenuInput
import com.makmur.app.data.catalog.FoodMenu
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.ui.format.formatDate
import com.makmur.app.ui.format.formatRupiah
import com.makmur.app.ui.screen.catalog.CatalogState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

data class AdminMenus(val place: FoodPlace, val menus: List<FoodMenu>, val categories: List<AdminCategory>)

// placeId diisi otomatis oleh Navigation dari alamat admin_menus/{placeId}.
class AdminMenusViewModel(handle: SavedStateHandle) : AdminViewModel<AdminMenus>() {
    private val placeId = checkNotNull(handle.get<Long>("placeId"))
    private val repository = AdminRepository()

    var form by mutableStateOf<MenuForm?>(null)
        private set
    var deleting by mutableStateOf<FoodMenu?>(null)
        private set

    override suspend fun fetch(): AdminMenus {
        val detail = repository.place(placeId)
        return AdminMenus(detail.place, detail.menus, repository.categories())
    }

    fun openForm(menu: FoodMenu? = null) {
        clearMessages()
        form = if (menu == null) MenuForm() else MenuForm(
            id = menu.id,
            name = menu.name,
            price = menu.price.toString(),
            verifiedAt = LocalDate.parse(menu.verifiedAt),
            categoryIds = menu.categories.map { it.id }.toSet(),
            photoUrl = menu.photoUrl.orEmpty()
        )
    }

    fun edit(value: MenuForm) { form = value }

    fun closeForm() {
        clearMessages()
        form = null
    }

    fun save() {
        val current = form ?: return
        submit(current.errors(), onDone = { form = null }) {
            repository.saveMenu(
                current.id, placeId,
                MenuInput(
                    name = current.name.trim(),
                    price = current.price.trim().toLong(),
                    verifiedAt = current.verifiedAt.toString(),
                    categoryIds = current.categoryIds.toList(),
                    photoUrl = current.photoUrl.trim().ifEmpty { null }
                )
            )
        }
    }

    fun askDelete(menu: FoodMenu?) { deleting = menu }

    fun delete() {
        val menu = deleting ?: return
        deleting = null
        submit(onDone = {}) { repository.deleteMenu(menu.id) }
    }
}

@Composable
fun AdminMenusScreen(onBack: () -> Unit, vm: AdminMenusViewModel = viewModel()) {
    LaunchedEffect(vm) { vm.load() }
    val form = vm.form
    val ready = (vm.data as? CatalogState.Ready)?.data

    if (form != null) {
        MenuFormPage(form, ready?.categories.orEmpty(), vm)
        return
    }

    AdminPage(ready?.place?.name ?: "Kelola menu", onBack, vm.notice, vm.error) {
        adminContent(vm.data, vm::load) { data ->
            item {
                Button(onClick = { vm.openForm() }, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Tambah menu")
                }
            }
            if (data.menus.isEmpty()) item { Text("Belum ada menu.") }
            items(data.menus, key = { it.id }) { menu ->
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)) {
                        Text(menu.name, style = MaterialTheme.typography.titleMedium)
                        Text(formatRupiah(menu.price), color = MaterialTheme.colorScheme.primary)
                        if (menu.categories.isNotEmpty()) Text(menu.categories.joinToString(" · ") { it.name })
                        Text("Harga diverifikasi " + formatDate(menu.verifiedAt), style = MaterialTheme.typography.bodySmall)
                        Row {
                            TextButton(onClick = { vm.openForm(menu) }, enabled = !vm.busy) { Text("Ubah") }
                            TextButton(onClick = { vm.askDelete(menu) }, enabled = !vm.busy) {
                                Text("Hapus", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    vm.deleting?.let { menu ->
        DeleteDialog(
            menu.name, "Menu ini akan hilang dari katalog dan tidak bisa dikembalikan.",
            onDismiss = { vm.askDelete(null) }, onConfirm = vm::delete
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MenuFormPage(form: MenuForm, categories: List<AdminCategory>, vm: AdminMenusViewModel) {
    var pickingDate by remember { mutableStateOf(false) }
    val close = { if (!vm.busy) vm.closeForm() }
    BackHandler(onBack = close)

    AdminPage(if (form.id == null) "Tambah menu" else "Ubah menu", close) {
        item {
            AdminTextField("Nama menu", form.name, { vm.edit(form.copy(name = it)) }, vm.fieldErrors["name"], !vm.busy)
        }
        item {
            AdminTextField(
                "Harga (rupiah)", form.price, { vm.edit(form.copy(price = it)) }, vm.fieldErrors["price"],
                !vm.busy, hint = "Contoh: 15000", keyboard = KeyboardType.Number
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Tanggal verifikasi harga", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(onClick = { pickingDate = true }, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(formatDate(form.verifiedAt))
                }
                Text(
                    vm.fieldErrors["verified_at"] ?: "Isi dengan tanggal harga dicek langsung di warung.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if ("verified_at" in vm.fieldErrors) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Column {
                listOf("rasa" to "Rasa", "penyajian" to "Penyajian").forEach { (type, label) ->
                    Text(label, style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.filter { it.type == type }.forEach { category ->
                            val selected = category.id in form.categoryIds
                            FilterChip(
                                selected = selected,
                                enabled = !vm.busy,
                                onClick = {
                                    val ids = if (selected) form.categoryIds - category.id else form.categoryIds + category.id
                                    vm.edit(form.copy(categoryIds = ids))
                                },
                                label = { Text(category.name) }
                            )
                        }
                    }
                }
                vm.fieldErrors["category_ids"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }
        item {
            AdminTextField(
                "Tautan foto (opsional)", form.photoUrl, { vm.edit(form.copy(photoUrl = it)) },
                vm.fieldErrors["photo_url"], !vm.busy, hint = "Diawali https://", keyboard = KeyboardType.Uri
            )
        }
        vm.error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error) } }
        item {
            Button(onClick = vm::save, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                Text(if (vm.busy) "Menyimpan…" else "Simpan")
            }
        }
    }

    if (pickingDate) {
        VerificationDateDialog(
            initial = form.verifiedAt,
            onDismiss = { pickingDate = false },
            onPicked = {
                vm.edit(form.copy(verifiedAt = it))
                pickingDate = false
            }
        )
    }
}

// Tanggal setelah hari ini tidak bisa dipilih, karena harga harus sudah dicek.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VerificationDateDialog(initial: LocalDate, onDismiss: () -> Unit, onPicked: (LocalDate) -> Unit) {
    val today = LocalDate.now()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        yearRange = 2000..today.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = !toDate(utcTimeMillis).isAfter(today)
            override fun isSelectableYear(year: Int) = year <= today.year
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onPicked(toDate(it)) } },
                enabled = state.selectedDateMillis != null
            ) { Text("Pilih") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    ) { DatePicker(state = state) }
}

private fun toDate(utcMillis: Long): LocalDate = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
