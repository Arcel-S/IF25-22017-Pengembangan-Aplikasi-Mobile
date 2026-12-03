package com.itera.pam.p10.solusi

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.itera.pam.p10.AiRepository
import com.itera.pam.p10.GEMINI_API_KEY
import com.itera.pam.p10.GEMINI_BASE_URL
import com.itera.pam.p10.GEMINI_MODEL
import com.itera.pam.p10.MockAiRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// ==============================================================================
// Hands-on 1: Panggil AI API Dasar (Google Gemini via REST)
// ==============================================================================

// 1. Model Serialisasi JSON untuk Gemini REST API payload:
@Serializable
data class GeminiPartSolusi(val text: String)

@Serializable
data class GeminiContentSolusi(val parts: List<GeminiPartSolusi>)

@Serializable
data class GeminiRequestSolusi(val contents: List<GeminiContentSolusi>)

@Serializable
data class GeminiCandidateSolusi(val content: GeminiContentSolusi? = null)

@Serializable
data class GeminiResponseSolusi(val candidates: List<GeminiCandidateSolusi>? = null)

// 2. Implementasi RealAiRepository berbasis HttpClient Ktor:
class RealAiRepositorySolusi(
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }
) : AiRepository {

    override suspend fun ask(prompt: String): Result<String> {
        // 3. Validasi awal jika API Key masih berupa placeholder default
        if (GEMINI_API_KEY == "YOUR_API_KEY_HERE" || GEMINI_API_KEY.isBlank()) {
            return Result.failure(
                IllegalStateException("GEMINI_API_KEY belum diisi di ApiConfig.kt. Silakan masukkan key dari Google AI Studio atau gunakan MockAiRepository.")
            )
        }

        return try {
            // 4. Susun struktur request body sesuai format Gemini API v1beta
            val requestBody = GeminiRequestSolusi(
                contents = listOf(GeminiContentSolusi(listOf(GeminiPartSolusi(prompt))))
            )

            // 5. Kirim HTTP POST request ke endpoint Gemini
            val url = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent?key=$GEMINI_API_KEY"
            val response = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(requestBody)
            }

            // 6. Decode JSON response body
            val geminiResponse = response.body<GeminiResponseSolusi>()

            // 7. Ambil teks jawaban dari candidate pertama
            val responseText = geminiResponse.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text

            if (responseText != null) {
                Result.success(responseText)
            } else {
                Result.failure(Exception("Tidak ada teks jawaban dari Gemini (mungkin terblokir safety filter)."))
            }
        } catch (e: Exception) {
            val safeMessage = e.message?.replace(GEMINI_API_KEY, "[REDACTED]") ?: "Gagal menghubungi Gemini"
            Result.failure(Exception(safeMessage))
        }
    }
}

@Composable
fun Handson1ScreenSolusi() {
    var input by remember { mutableStateOf("Apa keunggulan utama Kotlin Multiplatform? Jawab singkat.") }
    var resultText by remember { mutableStateOf("(belum ada permintaan)") }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val realRepo = remember { RealAiRepositorySolusi() }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 1: Integrasi Google Gemini API", style = MaterialTheme.typography.titleMedium)
        Text(
            "Mengirim prompt teks dan memproses respons JSON Gemini API melalui HttpClient Ktor.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Prompt / Pertanyaan") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    resultText = "Menghubungi Gemini API..."
                    resultText = realRepo.ask(input).fold(
                        onSuccess = { "[Gemini API]\n$it" },
                        onFailure = { "[Gagal Gemini API]\n${it.message}" }
                    )
                    isLoading = false
                }
            },
            enabled = !isLoading
        ) {
            Text("Tanya Real API")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(8.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Jawaban AI:", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(resultText, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// ==============================================================================
// Hands-on 2: Prompt Engineering — System Instruction
// ==============================================================================

// 1. Teknik Prompt Engineering:
//    Menyisipkan instruksi sistem (persona, batasan panjang, dan gaya bahasa)
//    di depan input mentah pengguna untuk memastikan output konsisten dan terarah.
fun buildPromptSolusi(userInput: String): String {
    val systemInstruction = "Kamu adalah asisten teknis cerdas untuk mahasiswa Teknik Informatika ITERA. " +
        "Jawab dengan ramah, akurat, ringkas, maksimal 2-3 kalimat, dalam Bahasa Indonesia."

    return "$systemInstruction\n\nPertanyaan Pengguna:\n$userInput"
}

@Composable
fun Handson2ScreenSolusi() {
    var input by remember { mutableStateOf("Jelaskan apa itu coroutine di Kotlin!") }
    var promptPreview by remember { mutableStateOf("") }
    var answerText by remember { mutableStateOf("") }
    var isExecuting by remember { mutableStateOf(false) }

    val mockRepo = remember { MockAiRepository() }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 2: Prompt Engineering (System Instruction)", style = MaterialTheme.typography.titleMedium)
        Text(
            "Mengarahkan perilaku dan format jawaban LLM menggunakan system instruction terstruktur.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Input Pengguna") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                // 2. Gabungkan prompt dengan system instruction
                promptPreview = buildPromptSolusi(input)
                scope.launch {
                    isExecuting = true
                    answerText = mockRepo.ask(promptPreview).getOrElse { "Error: ${it.message}" }
                    isExecuting = false
                }
            },
            enabled = !isExecuting
        ) {
            Text(if (isExecuting) "Memproses..." else "Kirim dengan System Instruction")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (promptPreview.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Final Prompt yang Dikirim ke LLM:", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(promptPreview, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (answerText.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Jawaban AI (Sesuai Gaya Sistem):", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(answerText, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

// ==============================================================================
// Hands-on 3: AI-Powered Chat UI
// ==============================================================================

data class ChatMessageSolusi(
    val isUser: Boolean,
    val text: String
)

@Composable
fun Handson3ScreenSolusi() {
    // 1. State daftar pesan dalam percakapan interaktif
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessageSolusi(isUser = false, text = "Halo! Saya asisten AI Anda. Ada yang bisa saya bantu terkait Kotlin Multiplatform?")
            )
        )
    }

    // 2. State teks input dan indikator loading
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val repository = remember { MockAiRepository() }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 3: AI-Powered Chat UI", style = MaterialTheme.typography.titleMedium)
        Text(
            "Antarmuka obrolan interaktif dengan penataan bubble chat, indikator status, dan penanganan asynchronous.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        // 3. Daftar pesan dalam LazyColumn (dibatasi tinggi agar aman di dalam verticalScroll App)
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(360.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { message ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (message.isUser) 12.dp else 2.dp,
                                    bottomEnd = if (message.isUser) 2.dp else 12.dp
                                )
                            )
                            .background(
                                if (message.isUser)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = message.text,
                            color = if (message.isUser)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // 4. Indikator saat menunggu jawaban AI
        if (isLoading) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                Text("AI sedang mengetik jawaban...", style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 5. Input textfield dan tombol kirim
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Tulis pesan...") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(
                onClick = {
                    val promptToSend = inputText.trim()
                    if (promptToSend.isNotBlank()) {
                        // Tambahkan pesan user ke UI
                        messages = messages + ChatMessageSolusi(isUser = true, text = promptToSend)
                        inputText = ""
                        isLoading = true

                        // Panggil API secara asynchronous
                        scope.launch {
                            val aiResponse = repository.ask(promptToSend).fold(
                                onSuccess = { it },
                                onFailure = { "Maaf, terjadi kesalahan: ${it.message}" }
                            )
                            messages = messages + ChatMessageSolusi(isUser = false, text = aiResponse)
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.padding(start = 8.dp),
                enabled = inputText.isNotBlank() && !isLoading
            ) {
                Text("Kirim")
            }
        }
    }
}
