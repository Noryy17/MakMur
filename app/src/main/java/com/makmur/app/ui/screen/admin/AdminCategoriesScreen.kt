package com.makmur.app.ui.screen.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import com.makmur.app.data.admin.AdminCategory
import com.makmur.app.data.admin.AdminRepository

private val categoryTypes = listOf("rasa" to "Rasa", "penyajian" to "Penyajian")

class AdminCategoriesViewModel : AdminViewModel<List<AdminCategory>>() {
    private val repository = AdminRepository()

    var form by mutableStateOf<CategoryForm?>(null)
        private set
    var deleting by mutableStateOf<AdminCategory?>(null)
        private set

    override suspend fun fetch() = repository.categories()

    fun openForm(category: AdminCategory? = null) {
        clearMessages()
        form = CategoryForm(category?.id, category?.name.orEmpty(), category?.type ?: "rasa")
    }

    fun edit(value: CategoryForm) { form = value }

    fun closeForm() {
        clearMessages()
        form = null
    }

    fun save() {
        val current = form ?: return
        submit(current.errors(), onDone = { form = null }) {
            repository.saveCategory(current.id, current.name.trim(), current.type)
        }
    }

    fun askDelete(category: AdminCategory?) { deleting = category }

    fun delete() {
        val category = deleting ?: return
        deleting = null
        submit(onDone = {}) { repository.deleteCategory(category.id) }
    }
}

@Composable
fun AdminCategoriesScreen(onBack: () -> Unit, vm: AdminCategoriesViewModel = viewModel()) {
    LaunchedEffect(vm) { vm.load() }
    val form = vm.form

    AdminPage("Kategori", onBack, vm.notice, if (form == null) vm.error else null) {
        item {
            Button(onClick = { vm.openForm() }, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                Text("Tambah kategori")
            }
        }
        adminContent(vm.data, vm::load) { categories ->
            categoryTypes.forEach { (type, label) ->
                val group = categories.filter { it.type == type }
                item(key = type) { Text(label, style = MaterialTheme.typography.titleLarge) }
                if (group.isEmpty()) item { Text("Belum ada kategori.") }
                items(group, key = { it.id }) { category ->
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)) {
                            Text(category.name, style = MaterialTheme.typography.titleMedium)
                            Text("Dipakai ${category.menuCount} menu", style = MaterialTheme.typography.bodyMedium)
                            Row {
                                TextButton(onClick = { vm.openForm(category) }, enabled = !vm.busy) { Text("Ubah") }
                                TextButton(onClick = { vm.askDelete(category) }, enabled = !vm.busy) {
                                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (form != null) {
        FormDialog(
            title = if (form.id == null) "Tambah kategori" else "Ubah kategori",
            busy = vm.busy, error = vm.error.takeIf { vm.fieldErrors.isEmpty() },
            onDismiss = vm::closeForm, onSave = vm::save
        ) {
            AdminTextField("Nama kategori", form.name, { vm.edit(form.copy(name = it)) }, vm.fieldErrors["name"], !vm.busy)
            // Jenis hanya dipilih saat membuat kategori baru.
            if (form.id == null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categoryTypes.forEach { (type, label) ->
                    FilterChip(
                        selected = form.type == type,
                        onClick = { vm.edit(form.copy(type = type)) },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
    vm.deleting?.let { category ->
        DeleteDialog(
            category.name,
            if (category.menuCount == 0) "Kategori ini belum dipakai menu mana pun."
            else "${category.menuCount} menu akan kehilangan label ini. Menunya tidak ikut terhapus.",
            onDismiss = { vm.askDelete(null) }, onConfirm = vm::delete
        )
    }
}
