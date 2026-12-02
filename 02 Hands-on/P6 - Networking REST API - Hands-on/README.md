# Hands-on Pertemuan 6 — Networking (Ktor Client & JSON)

Proyek Kotlin Multiplatform (KMP) + Compose Multiplatform untuk 3 latihan praktikum Pertemuan 6 (IF25-22017 — Pengembangan Aplikasi Mobile, ITERA).

Materi mengikuti `P6 Networking REST API dengan Ktor.pdf` & `Modul 06 - Networking REST API dengan Ktor.pdf`: HTTP/REST, Ktor Client, `kotlinx.serialization`, `expectSuccess` + `HttpTimeout`, Repository Pattern, serta 3 keadaan layar dengan `sealed interface`.

## Capaian Pembelajaran

- Menggunakan Ktor Client untuk melakukan HTTP GET request dari kode Kotlin Multiplatform (`expectSuccess = true`, `HttpTimeout`)
- Men-decode response JSON menjadi data class dengan `kotlinx.serialization` (`ignoreUnknownKeys = true`)
- Menerapkan Repository Pattern (`UserRepository`) untuk memisahkan sumber data dari UI
- Merepresentasikan status pengambilan data (`Loading`/`Success`/`Error`) dengan **`sealed interface UiState`** (tantangan P6) dan pesan ramah pengguna lewat **`pesanUntuk(e)`**
- Menampilkan data dari REST API di Compose dengan indikator memuat, daftar user, dan pesan error + tombol **Coba Lagi**

## Cara Menjalankan

1. Buka folder **"P6 - Networking REST API - Hands-on"** di Android Studio (`File > Open`).
2. Pilih run configuration **Android** (`composeApp`, izin `INTERNET` sudah terpasang di `AndroidManifest.xml`) atau **Desktop**.
3. Di menu `App.kt`, tersedia pilihan **Latihan 1–3** dan **Solusi 1–3** (seluruh `TODO` di `latihan/` dan tantangan P6 sudah diselesaikan).

Seluruh latihan memanggil endpoint `https://jsonplaceholder.typicode.com/users`.

## Ringkasan Penyelesaian & Tantangan

1. [`Pesan.kt`](composeApp/src/commonMain/kotlin/com/itera/pam/p6/Pesan.kt) — helper bersama `pesanUntuk(e: Throwable)` untuk menerjemahkan `HttpRequestTimeoutException`, `ClientRequestException`, `ServerResponseException`, dan error jaringan/host.
2. [`Handson1KtorClient.kt`](composeApp/src/commonMain/kotlin/com/itera/pam/p6/latihan/Handson1KtorClient.kt) — `HttpClient` dengan `ContentNegotiation` (`ignoreUnknownKeys = true`), `HttpTimeout`, dan `expectSuccess = true`, plus `fetchUsers()`.
3. [`Handson2Repository.kt`](composeApp/src/commonMain/kotlin/com/itera/pam/p6/latihan/Handson2Repository.kt) — `UserRepository`, tantangan **`sealed interface UiState`**, serta `UserListStateHolder.load()` dengan rethrow `CancellationException` dan `pesanUntuk(e)`.
4. [`Handson3UserListUi.kt`](composeApp/src/commonMain/kotlin/com/itera/pam/p6/latihan/Handson3UserListUi.kt) — `LaunchedEffect(Unit)`, `collectAsState()`, `rememberCoroutineScope()`, `CircularProgressIndicator`, `LazyColumn`, dan pesan error + tombol **Coba Lagi**.
5. [`HandsonSolusi.kt`](composeApp/src/commonMain/kotlin/com/itera/pam/p6/solusi/HandsonSolusi.kt) & [`App.kt`](composeApp/src/commonMain/kotlin/com/itera/pam/p6/App.kt) — diselaraskan dengan `sealed interface UiStateSolusi`, `pesanUntuk`, serta memulihkan tombol menu Latihan 1–3 & Solusi 1–3.

## Hasil Eksekusi Terminal & Uji Android (Mode Pesawat + Coba Lagi)

### Solusi 1 & 2 (Terminal)

![Hasil Terminal Solusi 1](docs/solusi1-terminal.png)

![Hasil Terminal Solusi 2](docs/solusi2-terminal.png)

### Latihan 3 — Error Mode Pesawat & Pulih dengan Coba Lagi (Emulator Android)

| Keadaan Error (Mode Pesawat Aktif) | Keadaan Berhasil Setelah Coba Lagi |
|---|---|
| <img src="docs/latihan3-error.png" width="260" alt="Latihan 3 Error Mode Pesawat" /> | <img src="docs/latihan3-ok.png" width="260" alt="Latihan 3 Berhasil Setelah Coba Lagi" /> |

### Solusi 3 (Android)

<img src="docs/solusi3-ui.png" width="280" alt="Hasil UI Solusi 3 - Daftar User Ktor" />

## Troubleshooting

| Error | Penyebab | Solusi |
|---|---|---|
| `SecurityException: Permission denied (missing INTERNET permission)` | Lupa `<uses-permission android:name="android.permission.INTERNET" />` di `AndroidManifest.xml` | Tambahkan permission sebelum `<application>` |
| `IllegalStateException: no client engine found` | Lupa menambahkan engine Ktor spesifik platform (`ktor-client-okhttp`/`android`, `darwin`, `cio`) | Pastikan setiap source set punya engine di `composeApp/build.gradle.kts` |
| `JsonConvertException` / `SerializationException` (`Encountered an unknown key 'username'`) | API mengembalikan kunci tambahan saat `ignoreUnknownKeys = false` | Pasang `Json { ignoreUnknownKeys = true }` |
| UI tidak pernah keluar dari Loading | Lupa memanggil `holder.load()` di `LaunchedEffect(Unit)` atau exception tertelan | Panggil `holder.load()` dan tangkap semua `Exception` (kecuali `CancellationException` dilempar ulang) |

## Sumber Pustaka

- [Ktor Client Documentation](https://ktor.io/docs/client-create-new-application.html)
- [kotlinx.serialization Documentation](https://github.com/Kotlin/kotlinx.serialization)
- [Kotlin Multiplatform Documentation](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
