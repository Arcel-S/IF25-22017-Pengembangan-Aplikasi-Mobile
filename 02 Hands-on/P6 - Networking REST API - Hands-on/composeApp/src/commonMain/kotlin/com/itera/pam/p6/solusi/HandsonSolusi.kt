package com.itera.pam.p6.solusi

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p6.latihan.RemoteUser
import com.itera.pam.p6.latihan.USERS_URL
import com.itera.pam.p6.pesanUntuk
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

// ==============================================================================
// Hands-on 1: Ktor Client Dasar & GET Request
// ==============================================================================

val clientSolusi: HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            prettyPrint = true
            isLenient = true
        })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 10_000
    }
    expectSuccess = true
}

/** Mengambil daftar pengguna secara asynchronous melalui Ktor client solusi. */
suspend fun fetchUsersSolusi(): List<RemoteUser> =
    clientSolusi.get(USERS_URL).body()

@Composable
fun Handson1ScreenSolusi() {
    var hasilTeks by remember { mutableStateOf("Memuat data dari $USERS_URL ...") }

    LaunchedEffect(Unit) {
        hasilTeks = try {
            val users = fetchUsersSolusi()
            "Berhasil memuat ${users.size} user:\n" + users.joinToString("\n") { "[${it.id}] ${it.name} <${it.email}>" }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            pesanUntuk(e)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Solusi 1: Ktor Client Dasar & GET Request", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Text(hasilTeks, style = MaterialTheme.typography.bodyMedium)
    }
}

// ==============================================================================
// Hands-on 2: Repository Pattern & State Holder (sealed interface UiState)
// ==============================================================================

class UserRepositorySolusi {
    suspend fun getUsers(): List<RemoteUser> = fetchUsersSolusi()
}

/** Representasi tiga keadaan UI menggunakan sealed interface. */
sealed interface UiStateSolusi {
    data object Loading : UiStateSolusi
    data class Success(val users: List<RemoteUser>) : UiStateSolusi
    data class Error(val message: String) : UiStateSolusi
}

class UserListStateHolderSolusi(
    private val repository: UserRepositorySolusi = UserRepositorySolusi()
) {
    private val _state = MutableStateFlow<UiStateSolusi>(UiStateSolusi.Loading)
    val state: StateFlow<UiStateSolusi> = _state.asStateFlow()

    suspend fun load() {
        _state.value = UiStateSolusi.Loading
        _state.value = try {
            UiStateSolusi.Success(repository.getUsers())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiStateSolusi.Error(pesanUntuk(e))
        }
    }
}

@Composable
fun Handson2ScreenSolusi() {
    val holder = remember { UserListStateHolderSolusi() }
    val state by holder.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { holder.load() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Solusi 2: Repository & State Holder", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))
        when (val s = state) {
            UiStateSolusi.Loading -> Text("State: Loading")
            is UiStateSolusi.Success -> Text("State: Success (${s.users.size} user)")
            is UiStateSolusi.Error -> {
                Text("State: Error — ${s.message}", color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { scope.launch { holder.load() } }) { Text("Coba Lagi") }
            }
        }
    }
}

// ==============================================================================
// Hands-on 3: Tampilkan Data di Compose dengan Loading/Error/Success UI
// ==============================================================================

@Composable
fun Handson3ScreenSolusi() {
    val holder = remember { UserListStateHolderSolusi() }
    val state by holder.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        holder.load()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Solusi 3: Loading & Error UI Komprehensif", style = MaterialTheme.typography.titleMedium)
        Text(
            "Daftar pengguna interaktif dengan penanganan loading state, error retry, dan LazyColumn.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))

        when (val currentState = state) {
            UiStateSolusi.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Sedang mengambil data dari server...")
                }
            }

            is UiStateSolusi.Error -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Gagal Memuat Data",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { scope.launch { holder.load() } }) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            is UiStateSolusi.Success -> Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Total Pengguna: ${currentState.users.size}",
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(items = currentState.users, key = { it.id }) { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(user.name, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
