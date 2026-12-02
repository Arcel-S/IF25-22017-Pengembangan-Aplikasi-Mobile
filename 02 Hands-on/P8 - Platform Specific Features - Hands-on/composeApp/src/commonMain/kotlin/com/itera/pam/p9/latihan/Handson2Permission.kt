package com.itera.pam.p9.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p9.TombolFotoPlatform
import com.itera.pam.p9.hasCameraPermission

// Hands-on 2: Permission Check (Platform-Aware) + TombolFoto izin asli (Modul 8 Langkah 7)
@Composable
fun Handson2Screen() {
    var granted by remember { mutableStateOf(hasCameraPermission()) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hands-on 2: Permission Check")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (granted) "Status izin kamera: DIBERIKAN" else "Status izin kamera: DITOLAK",
            color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
        Text(
            text = if (granted) {
                "Kamera siap dipakai untuk mengambil foto bukti."
            } else {
                "Aplikasi belum diizinkan mengakses kamera; fitur foto tidak aktif sampai izin diberikan."
            },
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = { granted = hasCameraPermission() }) {
            Text("Periksa Ulang Izin")
        }
        Spacer(modifier = Modifier.height(16.dp))
        TombolFotoPlatform(onIzinBerubah = { granted = hasCameraPermission() })
    }
}
