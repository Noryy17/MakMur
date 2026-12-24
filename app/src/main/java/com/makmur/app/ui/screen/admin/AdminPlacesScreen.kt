package com.makmur.app.ui.screen.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.data.admin.AdminRepository
import com.makmur.app.data.catalog.FoodPlace

class AdminPlacesViewModel : AdminViewModel<List<FoodPlace>>() {
    private val repository = AdminRepository()

    // null berarti dialog tertutup.
    var form by mutableStateOf<PlaceForm?>(null)
        private set
    var deleting by mutableStateOf<FoodPlace?>(null)
        private set

    override suspend fun fetch() = repository.places()

    fun openForm(place: FoodPlace? = null) {
        clearMessages()
        form = PlaceForm(place?.id, place?.name.orEmpty(), place?.address.orEmpty())
    }

    fun edit(value: PlaceForm) { form = value }

    fun closeForm() {
        clearMessages()
        form = null
    }

    fun save() {
        val current = form ?: return
        submit(current.errors(), onDone = { form = null }) {
            repository.savePlace(current.id, current.name.trim(), current.address.trim())
        }
    }

    fun askDelete(place: FoodPlace?) { deleting = place }

    fun delete() {
        val place = deleting ?: return
        deleting = null
        submit(onDone = {}) { repository.deletePlace(place.id) }
    }
}

@Composable
fun AdminPlacesScreen(onBack: () -> Unit, onMenus: (Long) -> Unit, vm: AdminPlacesViewModel = viewModel()) {
    LaunchedEffect(vm) { vm.load() }
    val form = vm.form

    AdminPage("Tempat makan", onBack, vm.notice, if (form == null) vm.error else null) {
        item {
            Button(onClick = { vm.openForm() }, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                Text("Tambah tempat makan")
            }
        }
        adminContent(vm.data, vm::load) { places ->
            if (places.isEmpty()) item { Text("Belum ada tempat makan.") }
            items(places, key = { it.id }) { place ->
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)) {
                        Text(place.name, style = MaterialTheme.typography.titleMedium)
                        Text(place.address, style = MaterialTheme.typography.bodyMedium)
                        Row {
                            TextButton(onClick = { onMenus(place.id) }) { Text("Kelola menu") }
                            TextButton(onClick = { vm.openForm(place) }, enabled = !vm.busy) { Text("Ubah") }
                            TextButton(onClick = { vm.askDelete(place) }, enabled = !vm.busy) {
                                Text("Hapus", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (form != null) {
        FormDialog(
            title = if (form.id == null) "Tambah tempat makan" else "Ubah tempat makan",
            busy = vm.busy, error = vm.error, onDismiss = vm::closeForm, onSave = vm::save
        ) {
            AdminTextField("Nama", form.name, { vm.edit(form.copy(name = it)) }, vm.fieldErrors["name"], !vm.busy)
            AdminTextField(
                "Alamat lengkap", form.address, { vm.edit(form.copy(address = it)) },
                vm.fieldErrors["address"], !vm.busy, singleLine = false
            )
        }
    }
    vm.deleting?.let { place ->
        DeleteDialog(
            place.name, "Tempat makan yang masih punya menu tidak bisa dihapus.",
            onDismiss = { vm.askDelete(null) }, onConfirm = vm::delete
        )
    }
}
