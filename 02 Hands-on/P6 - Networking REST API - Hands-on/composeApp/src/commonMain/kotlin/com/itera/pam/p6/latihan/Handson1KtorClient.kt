package com.itera.pam.p6.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p6.pesanUntuk
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Hands-on 1: Ktor Client Dasar & GET Request
// Endpoint yang dipakai di seluruh hands-on Pertemuan 6:
// https://jsonplaceholder.typicode.com/users (fake REST API gratis untuk belajar,
// mengembalikan array JSON berisi data user).

@Serializable
data class RemoteUser(
    val id: Int,
    val name: String,
    val email: String
)

const val USERS_URL = "https://jsonplaceholder.typicode.com/users"

/** Membuat satu instance HttpClient Ktor dengan JSON parser toleran field baru, timeout 10 detik, dan expectSuccess. */
val client: HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 10_000
    }
    expectSuccess = true
}

/** Mengambil daftar pengguna dari API latihan melalui HTTP GET. */
suspend fun fetchUsers(): List<RemoteUser> = client.get(USERS_URL).body()

/** Layar uji Hands-on 1: memanggil fetchUsers() lewat LaunchedEffect lalu mencetak dan menampilkan hasilnya. */
@Composable
fun Handson1Screen() {
    var users by remember { mutableStateOf<List<RemoteUser>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var sedangMemuat by remember { mutableStateOf(true) }
    var pemicuMuat by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pemicuMuat) {
        sedangMemuat = true
        error = null
        try {
            val hasil = fetchUsers()
            hasil.forEach { println("[Handson1] [${it.id}] ${it.name} <${it.email}>") }
            users = hasil
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("[Handson1] Error: ${e.message}")
            error = pesanUntuk(e)
        } finally {
            sedangMemuat = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Hands-on 1: Ktor Client Dasar & GET Request", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))
        when {
            sedangMemuat -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error.orEmpty())
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { scope.launch { pemicuMuat++ } }) {
                        Text("Coba Lagi")
                    }
                }
            }
            else -> {
                val daftar = users.orEmpty()
                Text("Berhasil mengambil ${daftar.size} user", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(daftar, key = { it.id }) { user ->
                        Text("${user.name} (${user.email})")
                    }
                }
            }
        }
    }
}
