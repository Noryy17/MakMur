package com.makmur.app.ui.screen.auth

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

// Mengizinkan huruf, spasi, serta tanda hubung dan apostrof di antara bagian nama.
private val polaNama = Regex("""\p{L}[\p{L}\p{M}]*(?:(?: +|['’-])\p{L}[\p{L}\p{M}]*)*""")

@Composable
fun AuthFormScreen(
    isRegister: Boolean,
    onBack: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var sandi by remember { mutableStateOf("") }
    var sudahDiperiksa by remember { mutableStateOf(false) }
    var formatValid by remember { mutableStateOf(false) }

    val judul = if (isRegister) "Daftar" else "Masuk"
    val focusManager = LocalFocusManager.current

    val errorNama = when {
        !isRegister -> null
        nama.isBlank() -> "Nama wajib diisi."
        !polaNama.matches(nama.trim()) -> "Gunakan huruf. Spasi, tanda hubung, dan apostrof boleh di antara bagian nama."
        else -> null
    }
    val errorEmail = when {
        email.isBlank() -> "Email wajib diisi."
        !formatEmailValid(email.trim()) -> "Masukkan email yang valid, misalnya arya12+kampus@example.com."
        else -> null
    }
    val errorSandi = if (sandi.isBlank()) "Kata sandi wajib diisi." else null

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = onBack) {
                Text("Kembali")
            }

            Text(
                text = judul,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            if (isRegister) {
                val pesanNama = if (sudahDiperiksa) errorNama else null

                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        formatValid = false
                    },
                    label = { Text("Nama") },
                    singleLine = true,
                    isError = pesanNama != null,
                    supportingText = if (pesanNama != null) {
                        { Text(pesanNama) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val pesanEmail = if (sudahDiperiksa) errorEmail else null
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    formatValid = false
                },
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                isError = pesanEmail != null,
                supportingText = if (pesanEmail != null) {
                    { Text(pesanEmail) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )

            val pesanSandi = if (sudahDiperiksa) errorSandi else null
            OutlinedTextField(
                value = sandi,
                onValueChange = {
                    sandi = it
                    formatValid = false
                },
                label = { Text("Kata sandi") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                isError = pesanSandi != null,
                supportingText = if (pesanSandi != null) {
                    { Text(pesanSandi) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    sudahDiperiksa = true
                    formatValid = errorNama == null && errorEmail == null && errorSandi == null
                    if (formatValid) focusManager.clearFocus()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(judul)
            }

            if (formatValid) {
                Text(
                    text = "Format input valid. Akun belum diproses.",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun formatEmailValid(email: String): Boolean {
    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false

    val sebelumAt = email.substringBefore('@')
    return !sebelumAt.startsWith('.') &&
            !sebelumAt.endsWith('.') &&
            ".." !in sebelumAt
}
