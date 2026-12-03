package com.itera.pam.p10.latihan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itera.pam.p10.AiRepository
import com.itera.pam.p10.GEMINI_API_KEY
import com.itera.pam.p10.MockAiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessage(val isUser: Boolean, val text: String)

data class ChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(isUser = false, text = "Halo! Tanyakan apa saja soal Kotlin Multiplatform.")
    ),
    val isLoading: Boolean = false,
)

/** Mengelola state chat via StateFlow dan memanggil [AiRepository] tanpa crash saat gagal. */
class ChatViewModel(
    private val repository: AiRepository = MockAiRepository(),
) : ViewModel() {
    private val _ui = MutableStateFlow(ChatUiState())
    val ui = _ui.asStateFlow()

    fun kirim(pertanyaan: String) {
        val teks = pertanyaan.trim()
        if (teks.isBlank() || _ui.value.isLoading) return
        _ui.update {
            it.copy(
                messages = it.messages + ChatMessage(isUser = true, text = teks),
                isLoading = true,
            )
        }
        viewModelScope.launch {
            val balasan = repository.ask(teks).fold(
                onSuccess = { it },
                onFailure = { "Gagal memuat jawaban: ${it.message ?: "kesalahan tidak diketahui"}" }
            )
            _ui.update {
                it.copy(
                    messages = it.messages + ChatMessage(isUser = false, text = balasan),
                    isLoading = false,
                )
            }
        }
    }
}

@Composable
fun Handson3Screen() {
    var input by remember { mutableStateOf("") }
    var simulasiError by remember { mutableStateOf(false) }
    val viewModel = remember {
        ChatViewModel(
            repository = object : AiRepository {
                private val backing: AiRepository =
                    if (GEMINI_API_KEY.isNotBlank()) RealAiRepository() else MockAiRepository()
                override suspend fun ask(prompt: String): Result<String> =
                    if (simulasiError) {
                        Result.failure(IllegalStateException("Simulasi koneksi AI terputus"))
                    } else {
                        backing.ask(prompt)
                    }
            }
        )
    }
    val state by viewModel.ui.collectAsState()
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 3: AI-Powered Chat UI", style = MaterialTheme.typography.titleMedium)
        FilterChip(
            selected = simulasiError,
            onClick = { simulasiError = !simulasiError },
            label = {
                Text(
                    when {
                        simulasiError -> "Mode Simulasi Error: AKTIF"
                        GEMINI_API_KEY.isNotBlank() -> "Mode Normal (Gemini Live)"
                        else -> "Mode Normal (MockAiRepository)"
                    }
                )
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().height(340.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.messages) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (msg.isUser) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        if (state.isLoading) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator()
                Text("AI sedang menyiapkan jawaban...", style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Tulis pertanyaan...") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(
                onClick = {
                    val pertanyaan = input
                    input = ""
                    focusManager.clearFocus()
                    viewModel.kirim(pertanyaan)
                },
                enabled = input.isNotBlank() && !state.isLoading
            ) {
                Text("Kirim")
            }
        }
    }
}
