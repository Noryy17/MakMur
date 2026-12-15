package com.makmur.app.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.makmur.app.data.auth.MakMurUser

@Composable
fun AccountHomeScreen(user: MakMurUser, busy: Boolean, error: String?, onLogout: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("MakMur", style = MaterialTheme.typography.headlineLarge)
        Text("Hi " + user.name + ", mau makan apa nih?")
        Text(user.email)
        Text(if (user.role == "admin") "Admin" else "User")
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        Button(onClick = onLogout, enabled = !busy) {
            Text(if (busy) "Sedang keluar…" else "Keluar")
        }
    }
}
