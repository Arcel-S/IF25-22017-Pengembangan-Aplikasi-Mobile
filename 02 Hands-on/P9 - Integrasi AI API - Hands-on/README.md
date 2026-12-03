# Hands-on Pertemuan 10 — Integrasi Sistem Cerdas (AI API)

Proyek Kotlin Multiplatform (KMP) + Compose Multiplatform untuk 3 latihan praktikum Pertemuan 10 (IF25-22017 — Pengembangan Aplikasi Mobile, ITERA), dengan struktur proyek sungguhan (commonMain/androidMain/iosMain/desktopMain) yang sama seperti `P1 - Pengenalan MK dan Setup Environment - Hands-on/`.

**Catatan:** belum ada slide PDF untuk pertemuan ini — hands-on ini dirancang langsung dari RPS (Minggu 10, CPMK0503: "Mahasiswa mengintegrasikan AI API ke aplikasi", Bahan Kajian: OpenAI/Gemini API, Prompt Engineering, AI-powered Features).

## Capaian Pembelajaran

- Memanggil AI API (Google Gemini) dari aplikasi KMP menggunakan Ktor Client
- Menerapkan prompt engineering dasar (system instruction) untuk mengontrol gaya jawaban AI
- Membangun UI chat sederhana yang terhubung ke sebuah `AiRepository`
- Memahami Repository Pattern untuk memisahkan data asli (API) dari data simulasi (mock)

## Cara Menjalankan

1. Buka folder **"P10 - Integrasi AI API - Hands-on"** ini di Android Studio (`File > Open`), tunggu Gradle sync selesai.
2. Jalankan seperti biasa:
   - **Android** — configuration `composeApp`, pilih emulator/device, klik ▶️.
   - **Desktop** — `./gradlew :composeApp:run` (paling cepat untuk coba-coba).
   - **iOS** *(Mac + Xcode)* — folder `iosApp/` tidak disertakan; buat proyek baru via [kmp.jetbrains.com](https://kmp.jetbrains.com) lalu salin isi `composeApp/src/` dari sini.
3. Jika `GEMINI_API_KEY` belum diisi, seluruh latihan **tetap berjalan tanpa API key** karena `Handson2PromptEngineering` dan `Handson3ChatScreen` otomatis jatuh ke `MockAiRepository` (jawaban simulasi setelah delay 1 detik).
4. Jika `GEMINI_API_KEY` diisi, **Latihan 1, 2, dan 3** langsung menghubungi **Gemini API sungguhan (`gemini-3.5-flash-lite`)**:
   - Buka https://aistudio.google.com/apikey, login dengan akun Google, klik "Create API key".
   - Pada **Android**, tambahkan properti `GEMINI_API_KEY` di berkas `local.properties` (sudah di-`.gitignore`, dibaca `BuildConfig.GEMINI_API_KEY` lewat `composeApp/build.gradle.kts`).
   - Pada **Desktop**, set variabel lingkungan `GEMINI_API_KEY` sebelum menjalankan `./gradlew :composeApp:run`.
   - **Jangan pernah commit key asli ke Git** — `RealAiRepository.ask()` mengamankan kunci di `local.properties`/env, meredaksi kunci bila terjadi error HTTP/timeout, dan mengembalikan `Result.failure` aman tanpa crash jika kunci kosong.
5. Menu di `App.kt` menyediakan tombol untuk seluruh **Latihan 1–3** (`Handson1RealAiRepository`, `Handson2PromptEngineering`, `Handson3ChatScreen`) dan **Solusi 1–3**.

## Daftar Latihan

### 1. `Handson1RealAiRepository.kt` — Panggil AI API Dasar
Lengkapi `RealAiRepository.ask()`: bangun request body Gemini (`@Serializable` data classes), kirim `POST` lewat Ktor, parsing response, ambil teks jawabannya, bungkus jadi `Result.success`/`Result.failure`.

- **Konsep:** Ktor `HttpClient`, `ContentNegotiation` + `kotlinx.serialization`, `Result<T>` untuk error handling tanpa exception mentah.

### 2. `Handson2PromptEngineering.kt` — Prompt Engineering
Lengkapi `buildPrompt()` agar menambahkan instruksi sistem (system instruction) di depan pertanyaan pengguna sebelum dikirim ke AI, supaya gaya jawabannya konsisten.

- **Konsep:** prompt engineering dasar, function composition sederhana.

### 3. `Handson3ChatScreen.kt` — AI-Powered Chat UI
Bangun UI chat: input teks, tombol kirim, daftar bubble pesan (`isUser`/`text`) yang scrollable, indikator loading saat menunggu `AiRepository.ask()`.

- **Catatan:** layar ini sengaja hanya menampilkan placeholder sebelum semua TODO dilengkapi.
- **Konsep:** `LazyColumn`, state list immutable, `rememberCoroutineScope()` untuk memanggil suspend function dari callback `onClick`.

## Hasil UI Latihan 1–3 (Android & Desktop JVM)

Seluruh layar latihan (`latihan/Handson1RealAiRepository.kt`, `latihan/Handson2PromptEngineering.kt`, `latihan/Handson3ChatScreen.kt`) telah dilengkapi (`gemini-3.5-flash-lite`, `responseMimeType`, system instruction + contoh uji injection, serta `ChatViewModel` + `StateFlow` dengan penanganan error aman & redaksi kunci API) dan diuji **langsung ke Gemini Live API** di emulator Android (`Pixel_API_36`) maupun Desktop (`:composeApp:run`):

| Latihan 1 — RealAiRepository (Gemini Live) | Latihan 2 — Prompt + Uji Injection (Gemini Live) | Latihan 3 — Chat UI (Gemini Live) |
|---|---|---|
| <img src="docs/latihan1-ui.png" width="250" alt="Hasil Latihan 1 Android" /> | <img src="docs/latihan2-ui.png" width="250" alt="Hasil Latihan 2 Android" /> | <img src="docs/latihan3-ui.png" width="250" alt="Hasil Latihan 3 Android" /> |

| Menu Desktop JVM | Latihan 1 Desktop JVM |
|---|---|
| <img src="docs/desktop-menu.png" width="380" alt="Menu Desktop JVM" /> | <img src="docs/desktop-latihan1.png" width="380" alt="Latihan 1 Desktop JVM" /> |

## Hasil UI Android (Solusi 1–3)

Menu aplikasi pada `App.kt` langsung menampilkan tombol **Solusi 1–3** pada [`HandsonSolusi.kt`](composeApp/src/commonMain/kotlin/com/itera/pam/p10/solusi/HandsonSolusi.kt):

| Solusi 1 — Gemini API | Solusi 2 — Prompt Engineering | Solusi 3 — AI Chat UI |
|---|---|---|
| <img src="docs/solusi1-ui.png" width="250" alt="Hasil UI Solusi 1 - Gemini API" /> | <img src="docs/solusi2-ui.png" width="250" alt="Hasil UI Solusi 2 - Prompt Engineering" /> | <img src="docs/solusi3-ui.png" width="250" alt="Hasil UI Solusi 3 - AI Chat UI" /> |

## Troubleshooting

| Error | Penyebab | Solusi |
|---|---|---|
| Jawaban selalu "Error: ..." di Latihan 1/Solusi 1 | `GEMINI_API_KEY` masih `"YOUR_API_KEY_HERE"` (placeholder) | Isi API key asli dari https://aistudio.google.com/apikey di `ApiConfig.kt` |
| HTTP 400 Bad Request | Request body tidak sesuai format Gemini (mis. salah struktur JSON) | Cocokkan struktur `GeminiRequest`/`GeminiContent`/`GeminiPart` dengan dokumentasi Gemini API |
| HTTP 403 / API key invalid | Key salah ketik, sudah dihapus, atau kena rate limit | Generate key baru di aistudio.google.com, cek kuota gratis harian |
| `candidates` kosong / jawaban null | Prompt terkena safety filter Gemini, atau ada di region yang dibatasi | Ini situasi valid, bukan bug — pastikan `ask()` mengembalikan `Result.failure` dengan pesan yang jelas, bukan crash |
| App crash saat panggil API di Android | Lupa `<uses-permission android:name="android.permission.INTERNET" />` | Sudah ditambahkan di `AndroidManifest.xml` proyek ini — cek lagi jika kamu menyalin kode ke proyek lain |

## Sumber Pustaka

- [Gemini API Documentation](https://ai.google.dev/gemini-api/docs)
- [Ktor Client Documentation](https://ktor.io/docs/client-create-new-application.html)
- [Kotlinx Serialization Guide](https://kotlinlang.org/docs/serialization.html)
