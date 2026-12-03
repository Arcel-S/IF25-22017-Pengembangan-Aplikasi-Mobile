package com.itera.pam.p10.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p10.AiRepository
import com.itera.pam.p10.GEMINI_API_KEY
import com.itera.pam.p10.GEMINI_BASE_URL
import com.itera.pam.p10.GEMINI_MODEL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Hands-on 1: Panggil AI API Dasar (Gemini)

@Serializable
data class GeminiPart(val text: String)

@Serializable
data class GeminiContent(val parts: List<GeminiPart>)

@Serializable
data class GeminiGenerationConfig(
    val responseMimeType: String = "text/plain"
)

@Serializable
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig()
)

@Serializable
data class GeminiCandidate(val content: GeminiContent? = null)

@Serializable
data class GeminiResponse(val candidates: List<GeminiCandidate>? = null)

/** Implementasi [AiRepository] untuk memanggil endpoint Gemini `generateContent` via Ktor. */
class RealAiRepository(
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
        }
    },
    private val apiKey: String = GEMINI_API_KEY,
    private val baseUrl: String = GEMINI_BASE_URL,
    private val model: String = GEMINI_MODEL,
) : AiRepository {

    override suspend fun ask(prompt: String): Result<String> {
        if (apiKey.isBlank() || apiKey == "YOUR_API_KEY_HERE") {
            return Result.failure(
                IllegalStateException(
                    "GEMINI_API_KEY belum diisi di local.properties (Android) atau env GEMINI_API_KEY (Desktop)."
                )
            )
        }

        return try {
            val requestBody = GeminiRequest(
                contents = listOf(GeminiContent(listOf(GeminiPart(prompt)))),
                generationConfig = GeminiGenerationConfig(responseMimeType = "text/plain")
            )
            val url = "$baseUrl/$model:generateContent"
            val response = client.post(url) {
                parameter("key", apiKey)
                contentType(ContentType.Application.Json)
                setBody(requestBody)
            }
            if (!response.status.isSuccess()) {
                return Result.failure(
                    Exception("HTTP ${response.status.value}: ${response.status.description}")
                )
            }
            val geminiResponse = response.body<GeminiResponse>()
            val text = geminiResponse.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: return Result.failure(
                    Exception("Tidak ada jawaban dari Gemini (mungkin kena safety filter)")
                )
            Result.success(text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val safeMessage = e.message?.replace(apiKey, "[REDACTED]") ?: "Gagal menghubungi Gemini"
            Result.failure(Exception(safeMessage))
        }
    }
}

@Composable
fun Handson1Screen() {
    var input by remember { mutableStateOf("Apa itu Kotlin Multiplatform? Jawab singkat.") }
    var result by remember { mutableStateOf("(belum ada jawaban)") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val repository = remember { RealAiRepository() }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 1: Panggil Gemini API", style = MaterialTheme.typography.titleMedium)
        Text(
            "Model aktif: $GEMINI_MODEL. Kunci dibaca aman lewat BuildConfig / env lokal (bukan hardcoded).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Pertanyaan") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    result = repository.ask(input).fold(
                        onSuccess = { it },
                        onFailure = { "Error: ${it.message}" }
                    )
                    isLoading = false
                }
            },
            enabled = !isLoading && input.isNotBlank()
        ) {
            Text(if (isLoading) "Menghubungi..." else "Tanya AI (Real)")
        }
        if (isLoading) {
            CircularProgressIndicator()
        }
        Spacer(Modifier.height(4.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text(result, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
