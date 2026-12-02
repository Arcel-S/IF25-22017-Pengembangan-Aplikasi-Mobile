package com.itera.pam.p7.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.itera.pam.p7.db.AppDatabase
import com.itera.pam.p7.db.Catatan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

// Hands-on 2: SQLDelight — Insert & Query Repository
class CatatanRepository(private val database: AppDatabase) {

    fun getAll(): Flow<List<Catatan>> =
        database.catatanQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)

    fun tambah(judul: String, isi: String) {
        database.catatanQueries.insertCatatan(judul, isi)
    }

    fun hapus(id: Long) {
        database.catatanQueries.deleteById(id)
    }
}

@Composable
fun Handson2Screen(database: AppDatabase) {
    val repository = remember(database) { CatatanRepository(database) }
    val catatanList by repository.getAll().collectAsState(initial = emptyList())

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hands-on 2: SQLDelight Repository", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("CatatanRepository aktif (Flow<List<Catatan>>, tambah, hapus).")
        Spacer(Modifier.height(4.dp))
        Text("Jumlah catatan di database saat ini: ${catatanList.size}")
    }
}
