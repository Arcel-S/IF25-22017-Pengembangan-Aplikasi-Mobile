package com.itera.pam.p7.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p7.db.AppDatabase

// Hands-on 1: Preferensi Sederhana
// Simulasi key-value persisten memakai tabel `Preferensi` pada SQLDelight.
// Catatan: query `selectByKey` di `Preferensi.sq` hanya memilih kolom `prefValue`
// (`SELECT prefValue FROM Preferensi WHERE key = ?`), sehingga SQLDelight
// mengembalikan `String?` langsung (bukan objek baris dengan properti `.prefValue`).

private const val KEY_JUMLAH_DIBUKA = "jumlah_dibuka"

@Composable
fun Handson1Screen(database: AppDatabase) {
    var jumlah by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        val nilaiLama = database.preferensiQueries
            .selectByKey(KEY_JUMLAH_DIBUKA)
            .executeAsOneOrNull()
            ?.toLongOrNull() ?: 0L
        val nilaiBaru = nilaiLama + 1L
        database.preferensiQueries.upsert(KEY_JUMLAH_DIBUKA, nilaiBaru.toString())
        jumlah = nilaiBaru
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hands-on 1: Preferensi Sederhana", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("Aplikasi ini sudah dibuka: $jumlah kali", style = MaterialTheme.typography.headlineSmall)
    }
}
