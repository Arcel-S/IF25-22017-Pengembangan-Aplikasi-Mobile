package com.itera.pam.p7.solusi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.itera.pam.p7.db.AppDatabase
import com.itera.pam.p7.db.Catatan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

// ==============================================================================
// Hands-on 1: Preferensi Sederhana (Key-Value Persistence)
// ==============================================================================

private const val KEY_JUMLAH_DIBUKA_SOLUSI = "jumlah_dibuka"

@Composable
fun Handson1ScreenSolusi(database: AppDatabase) {
    var jumlah by remember { mutableStateOf(0L) }

    // 1. Jalankan pembacaan dan pembaruan preferensi saat Composable pertama kali dipasang
    LaunchedEffect(Unit) {
        // 2. Baca nilai tersimpan sebelumnya dari tabel Preferensi SQLite:
        //    SELECT prefValue mengembalikan String? langsung, gunakan default 0L jika belum ada record.
        val nilaiLama = database.preferensiQueries.selectByKey(KEY_JUMLAH_DIBUKA_SOLUSI)
            .executeAsOneOrNull()?.toLongOrNull() ?: 0L

        // 3. Tambahkan counter 1 untuk sesi pembukaan saat ini
        val nilaiBaru = nilaiLama + 1L

        // 4. Lakukan operasi Upsert (Insert or Replace) ke database SQLDelight
        database.preferensiQueries.upsert(KEY_JUMLAH_DIBUKA_SOLUSI, nilaiBaru.toString())

        // 5. Mutasikan state Compose agar tampilan UI diperbarui secara reaktif
        jumlah = nilaiBaru
    }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 1: Preferensi Sederhana (Key-Value)", style = MaterialTheme.typography.titleMedium)
        Text(
            "Mensimulasikan mekanisme DataStore Preferences menggunakan tabel key-value SQLDelight.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Aplikasi ini sudah dibuka:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "$jumlah kali",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Nilai di atas disimpan secara persisten di penyimpanan lokal perangkat. Coba restart aplikasi, angkanya akan terus berlanjut.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

// ==============================================================================
// Hands-on 2: SQLDelight Repository — Non-UI
// ==============================================================================

// 1. Repository Pattern untuk Enkapsulasi Akses Database:
//    Menyediakan interface terisolasi untuk operasi CRUD Catatan.
class CatatanRepositorySolusi(private val database: AppDatabase) {

    // 2. Query reaktif Flow menggunakan ekstensi coroutines SQLDelight:
    //    Setiap kali ada INSERT/UPDATE/DELETE pada tabel Catatan, Flow ini akan otomatis
    //    memancarkan list Catatan terbaru ke UI tanpa perlu query manual ulang.
    fun getAll(): Flow<List<Catatan>> {
        return database.catatanQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
    }

    // 3. Menambahkan catatan baru secara sinkron ke dalam database SQLite
    fun tambah(judul: String, isi: String) {
        database.catatanQueries.insertCatatan(judul, isi)
    }

    // 4. Menghapus record catatan berdasarkan primary key (id)
    fun hapus(id: Long) {
        database.catatanQueries.deleteById(id)
    }
}

// ==============================================================================
// Hands-on 3: Offline-First Notes Application
// ==============================================================================

@Composable
fun Handson3ScreenSolusi(database: AppDatabase) {
    // 1. Inisialisasi Repository dengan database singleton yang diteruskan dari App
    val repository = remember(database) { CatatanRepositorySolusi(database) }

    // 2. Berlangganan Flow Catatan secara reaktif ke Compose State
    val catatanList by repository.getAll().collectAsState(initial = emptyList())

    // 3. State form input lokal
    var judulInput by remember { mutableStateOf("") }
    var isiInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 3: Aplikasi Catatan Offline-First", style = MaterialTheme.typography.titleMedium)
        Text(
            "Data disimpan secara lokal di SQLite perangkat. Berfungsi 100% tanpa jaringan internet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        // 4. Form input penambahan catatan baru
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Tambah Catatan Baru", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = judulInput,
                    onValueChange = { judulInput = it },
                    label = { Text("Judul Catatan") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = isiInput,
                    onValueChange = { isiInput = it },
                    label = { Text("Isi Catatan") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (judulInput.isNotBlank() && isiInput.isNotBlank()) {
                            // 5. Simpan ke database via repository
                            repository.tambah(judulInput.trim(), isiInput.trim())
                            // Reset form input setelah penambahan berhasil
                            judulInput = ""
                            isiInput = ""
                        }
                    },
                    modifier = Modifier.align(Alignment.End),
                    enabled = judulInput.isNotBlank() && isiInput.isNotBlank()
                ) {
                    Text("Simpan Catatan")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Daftar Catatan Tersimpan (${catatanList.size}):",
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(8.dp))

        // 6. Tampilkan daftar catatan secara reaktif menggunakan LazyColumn
        if (catatanList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada catatan. Tambahkan catatan pertamamu di atas!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = catatanList, key = { it.id }) { catatan ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = catatan.judul,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = catatan.isi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { repository.hapus(catatan.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Hapus")
                            }
                        }
                    }
                }
            }
        }
    }
}
