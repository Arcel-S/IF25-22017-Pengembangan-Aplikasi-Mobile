package com.itera.pam.p6.solusi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p6.latihan.RemoteUser
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

// ==============================================================================
// Hands-on 1: Ktor Client Dasar & GET Request
// ==============================================================================

// 1. Inisialisasi HttpClient Ktor Multiplatform:
//    - Menginstal plugin ContentNegotiation untuk serialisasi data otomatis.
//    - Mengonfigurasi Json serializer dengan `ignoreUnknownKeys = true` agar field JSON tambahan
//      dari server yang tidak dideklarasikan pada model data class tidak menyebabkan crash runtime.
val clientSolusi: HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            prettyPrint = true
            isLenient = true
        })
    }
}

// 2. Fungsi suspensi untuk mengambil data pengguna secara asynchronous:
//    - Menembak HTTP GET ke endpoint publik REST API jsonplaceholder.
//    - Memanggil `.body<List<RemoteUser>>()` yang secara otomatis mengonversi JSON array
//      menjadi daftar objek Kotlin `RemoteUser`.
suspend fun fetchUsersSolusi(): List<RemoteUser> {
    return clientSolusi.get("https://jsonplaceholder.typicode.com/users").body()
}

// ==============================================================================
// Hands-on 2: Repository Pattern & State Holder (UiState) — Non-UI
// ==============================================================================

// 1. Abstraksi Data Layer (Repository Pattern):
//    Mengisolasi sumber data jaringan dari UI dan mendelegasikan pemanggilan ke fetchUsersSolusi().
class UserRepositorySolusi {
    suspend fun getUsers(): List<RemoteUser> = fetchUsersSolusi()
}

// 2. Representasi State UI yang Lengkap (Sealed Interface):
//    Menjamin bahwa UI hanya berada di salah satu dari 3 status terdefinisi:
//    - Loading : Sedang mengambil data dari jaringan
//    - Success : Data berhasil didapatkan dan dibungkus dalam model domain
//    - Error   : Gagal mendapatkan data, menyertakan pesan kesalahan manusiawi
sealed class UiStateSolusi {
    data object Loading : UiStateSolusi()
    data class Success(val users: List<RemoteUser>) : UiStateSolusi()
    data class Error(val message: String) : UiStateSolusi()
}

// 3. State Holder untuk Mengelola Alur Data Komponen UI:
//    Memanfaatkan StateFlow yang thread-safe dan reaktif untuk mengabarkan perubahan state ke Compose.
class UserListStateHolderSolusi(
    private val repository: UserRepositorySolusi = UserRepositorySolusi()
) {
    private val _state = MutableStateFlow<UiStateSolusi>(UiStateSolusi.Loading)
    val state: StateFlow<UiStateSolusi> = _state.asStateFlow()

    suspend fun load() {
        // 4. Reset state ke Loading sebelum memulai operasi I/O
        _state.value = UiStateSolusi.Loading
        try {
            // 5. Eksekusi data fetch dan mutasi state ke Success jika tidak ada hambatan
            val data = repository.getUsers()
            _state.value = UiStateSolusi.Success(data)
        } catch (e: Exception) {
            // 6. Tangkap segala jenis kendala jaringan/parsing dan pancarkan UiState.Error
            _state.value = UiStateSolusi.Error(e.message ?: "Terjadi kesalahan saat memuat data")
        }
    }
}

// ==============================================================================
// Hands-on 3: Tampilkan Data di Compose dengan Loading/Error/Success UI
// ==============================================================================

@Composable
fun Handson3ScreenSolusi() {
    // 1. Ingat instance StateHolder di memori Compose agar tidak terbuat ulang saat recomposition
    val holder = remember { UserListStateHolderSolusi() }

    // 2. Langganan StateFlow menjadi Compose State menggunakan collectAsState()
    val state by holder.state.collectAsState()

    // 3. Scope coroutine lokal untuk menangani event interaktif pengguna (seperti klik tombol retry)
    val scope = rememberCoroutineScope()

    // 4. Memicu pemuatan data pertama kali saat layar pertama kali terpasang ke UI tree
    LaunchedEffect(Unit) {
        holder.load()
    }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 3: Loading & Error UI Komprehensif", style = MaterialTheme.typography.titleMedium)
        Text(
            "Daftar pengguna interaktif dengan penanganan loading state, error retry, dan LazyColumn.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 5. Percabangan deklaratif berdasarkan UiState terkini
        when (val currentState = state) {
            is UiStateSolusi.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Sedang mengambil data dari server...")
                    }
                }
            }

            is UiStateSolusi.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Gagal Memuat Data",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { scope.launch { holder.load() } }
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            is UiStateSolusi.Success -> {
                Text(
                    text = "Total Pengguna: ${currentState.users.size}",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))

                // 6. Tampilkan daftar item secara efisien menggunakan LazyColumn (dibatasi tinggi agar aman di dalam verticalScroll App)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = currentState.users, key = { it.id }) { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
