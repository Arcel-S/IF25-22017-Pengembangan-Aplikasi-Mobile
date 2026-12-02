package com.itera.pam.p6.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p6.pesanUntuk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Hands-on 2: Repository Pattern & Loading State + Tantangan P6
// Mengubah UiState menjadi sealed interface dan menerjemahkan error lewat pesanUntuk().

/** Repository tipis yang mengisolasi pengambilan data pengguna dari klien Ktor. */
class UserRepository {
    suspend fun getUsers(): List<RemoteUser> = fetchUsers()
}

/** Tiga keadaan eksklusif layar daftar pengguna menggunakan sealed interface. */
sealed interface UiState {
    data object Loading : UiState
    data class Success(val users: List<RemoteUser>) : UiState
    data class Error(val message: String) : UiState
}

/** State holder non-ViewModel yang mengelola alur Loading -> Success/Error berbasis StateFlow. */
class UserListStateHolder(
    private val repository: UserRepository = UserRepository()
) {
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state.asStateFlow()

    suspend fun load() {
        _state.value = UiState.Loading
        _state.value = try {
            val users = repository.getUsers()
            UiState.Success(users)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(pesanUntuk(e))
        }
    }
}

/** Layar ringkas Hands-on 2 untuk memantau transisi UiState pada UserListStateHolder. */
@Composable
fun Handson2Screen() {
    val holder = remember { UserListStateHolder() }
    val state by holder.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        holder.load()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Hands-on 2: Repository & UiState (sealed interface)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))
        when (val s = state) {
            UiState.Loading -> Text("Keadaan saat ini: Loading...")
            is UiState.Success -> {
                Text("Keadaan saat ini: Success (${s.users.size} user)")
                Spacer(modifier = Modifier.height(8.dp))
                s.users.take(5).forEach { user ->
                    Text("• ${user.name} <${user.email}>")
                }
            }
            is UiState.Error -> {
                Text("Keadaan saat ini: Error — ${s.message}", color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { scope.launch { holder.load() } }) {
                    Text("Muat Ulang")
                }
            }
        }
    }
}
