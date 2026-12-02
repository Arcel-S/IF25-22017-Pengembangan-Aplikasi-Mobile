package com.itera.pam.p6

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p6.latihan.Handson1Screen
import com.itera.pam.p6.latihan.Handson2Screen
import com.itera.pam.p6.latihan.Handson3Screen
import com.itera.pam.p6.solusi.Handson1ScreenSolusi
import com.itera.pam.p6.solusi.Handson2ScreenSolusi
import com.itera.pam.p6.solusi.Handson3ScreenSolusi

// Menu sederhana berbasis state untuk membuka seluruh Latihan 1-3 dan Solusi 1-3.
private enum class Screen(val label: String) {
    Menu("Menu"),
    Latihan1("Latihan 1 - Ktor Client Dasar"),
    Solusi1("Solusi 1"),
    Latihan2("Latihan 2 - Repository & UiState"),
    Solusi2("Solusi 2"),
    Latihan3("Latihan 3 - Loading/Error UI"),
    Solusi3("Solusi 3"),
}

@Composable
fun App() {
    MaterialTheme {
        var screen by remember { mutableStateOf(Screen.Menu) }

        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    if (screen != Screen.Menu) {
                        Button(onClick = { screen = Screen.Menu }) { Text("< Kembali ke Menu") }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        when (screen) {
                            Screen.Menu -> Column(
                                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Hands-on Pertemuan 6", style = MaterialTheme.typography.titleLarge)
                                Text("Networking — Ktor Client & JSON", style = MaterialTheme.typography.bodyMedium)
                                Screen.entries.filter { it != Screen.Menu }.forEach { s ->
                                    Button(onClick = { screen = s }) { Text(s.label) }
                                }
                            }

                            Screen.Latihan1 -> Handson1Screen()
                            Screen.Solusi1 -> Handson1ScreenSolusi()
                            Screen.Latihan2 -> Handson2Screen()
                            Screen.Solusi2 -> Handson2ScreenSolusi()
                            Screen.Latihan3 -> Handson3Screen()
                            Screen.Solusi3 -> Handson3ScreenSolusi()
                        }
                    }
                }
            }
        }
    }
}
