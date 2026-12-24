package com.makmur.app.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.makmur.app.data.auth.MakMurUser
import com.makmur.app.ui.screen.catalog.CatalogScreen

@Composable
fun AccountHomeScreen(
    user: MakMurUser,
    onProfile: () -> Unit,
    onSearch: () -> Unit,
    onOpenPlace: (Long) -> Unit,
    onAdmin: () -> Unit
) {
    CatalogScreen(
        title = "MakMur",
        subtitle = "Hi " + user.name + ", mau makan apa nih?",
        actionLabel = "Profil",
        onAction = onProfile,
        onSearch = onSearch,
        onOpenPlace = onOpenPlace,
        // Tombol ini hanya mempermudah tampilan. Pembatasan yang sebenarnya ada di server.
        onAdmin = if (user.isAdmin) onAdmin else null
    )
}

@Composable
fun AccountProfileScreen(
    user: MakMurUser,
    busy: Boolean,
    error: String?,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack, enabled = !busy) { Text("Kembali") }
        Text("Profil", style = MaterialTheme.typography.headlineLarge)
        Text(user.name)
        Text(user.email)
        Text(if (user.isAdmin) "Admin" else "User")
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        Button(onClick = onLogout, enabled = !busy) {
            Text(if (busy) "Sedang keluar…" else "Keluar")
        }
    }
}
