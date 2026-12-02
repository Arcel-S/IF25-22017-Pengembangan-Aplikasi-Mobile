package com.itera.pam.p10

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p10.latihan.Handson1Screen
import com.itera.pam.p10.latihan.Handson2Screen
import com.itera.pam.p10.latihan.Handson3Screen
import com.itera.pam.p10.solusi.Handson1ScreenSolusi
import com.itera.pam.p10.solusi.Handson2ScreenSolusi
import com.itera.pam.p10.solusi.Handson3ScreenSolusi

// Menu sederhana berbasis state untuk membuka layar UI Latihan 1-3 dan Solusi 1-3.
private enum class Screen(val label: String) {
    Menu("Menu"),
    Latihan1("Latihan 1 - Panggil AI API Dasar"),
    Latihan2("Latihan 2 - Prompt Engineering"),
    Latihan3("Latihan 3 - AI-Powered Chat UI"),
    Solusi1("Solusi 1 - Panggil AI API Dasar"),
    Solusi2("Solusi 2 - Prompt Engineering"),
    Solusi3("Solusi 3 - AI-Powered Chat UI"),
}

@Composable
fun App() {
    MaterialTheme {
        var screen by remember { mutableStateOf(Screen.Menu) }

        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (screen != Screen.Menu) {
                    Button(onClick = { screen = Screen.Menu }) { Text("< Kembali ke Menu") }
                }
                when (screen) {
                    Screen.Menu -> {
                        Text("Hands-on Pertemuan 9/10 (${getPlatformName()})")
                        Text("Integrasi Sistem Cerdas (AI API)")
                        Screen.entries.filter { it != Screen.Menu }.forEach { s ->
                            Button(onClick = { screen = s }) { Text(s.label) }
                        }
                    }

                    Screen.Latihan1 -> Handson1Screen()
                    Screen.Latihan2 -> Handson2Screen()
                    Screen.Latihan3 -> Handson3Screen()
                    Screen.Solusi1 -> Handson1ScreenSolusi()
                    Screen.Solusi2 -> Handson2ScreenSolusi()
                    Screen.Solusi3 -> Handson3ScreenSolusi()
                }
            }
        }
    }
}
