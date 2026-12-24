package com.makmur.app.ui.screen.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.makmur.app.ui.screen.catalog.CatalogState

// Kerangka halaman kelola: tombol kembali, judul, pesan, lalu isi daftar.
@Composable
fun AdminPage(
    title: String,
    onBack: () -> Unit,
    notice: String? = null,
    error: String? = null,
    content: LazyListScope.() -> Unit
) {
    val listState = rememberLazyListState()
    // Pesan ada di atas, jadi daftar digulir ke atas saat pesan baru muncul.
    LaunchedEffect(notice, error) {
        if (notice != null || error != null) listState.animateScrollToItem(0)
    }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TextButton(onClick = onBack) { Text("Kembali") }
                Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            }
            if (notice != null) item { Text(notice, color = MaterialTheme.colorScheme.primary) }
            if (error != null) item { Text(error, color = MaterialTheme.colorScheme.error) }
            content()
        }
    }
}

// Menampilkan indikator memuat, pesan gagal, atau data yang sudah siap.
fun <T> LazyListScope.adminContent(state: CatalogState<T>, onRetry: () -> Unit, ready: LazyListScope.(T) -> Unit) {
    when (state) {
        CatalogState.Idle, CatalogState.Loading -> item { CircularProgressIndicator() }
        is CatalogState.Failed -> item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text("Coba lagi") }
            }
        }
        is CatalogState.Ready -> ready(state.data)
    }
}

@Composable
fun AdminTextField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    error: String?,
    enabled: Boolean,
    hint: String? = null,
    singleLine: Boolean = true,
    keyboard: KeyboardType = KeyboardType.Text
) {
    val support = error ?: hint
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        enabled = enabled,
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        supportingText = if (support != null) { { Text(support) } } else null,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun FormDialog(
    title: String,
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    fields: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        // Sentuhan di luar dialog tidak menutup formulir, supaya isian tidak hilang.
        properties = DialogProperties(dismissOnClickOutside = false),
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                fields()
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !busy) { Text(if (busy) "Menyimpan…" else "Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Batal") } }
    )
}

@Composable
fun DeleteDialog(name: String, detail: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hapus $name?") },
        text = { Text(detail) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
