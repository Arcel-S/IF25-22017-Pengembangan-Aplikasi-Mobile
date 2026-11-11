package com.itera.pam.p9.solusi

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p9.di.GreetingRepository
import com.itera.pam.p9.getPlatformName
import com.itera.pam.p9.hasCameraPermission
import com.itera.pam.p9.vibrate
import org.koin.compose.koinInject

// ==============================================================================
// Hands-on 1: Expect/Actual Getar Perangkat (Hardware Actuator Access)
// ==============================================================================

@Composable
fun Handson1ScreenSolusi() {
    val platform = getPlatformName()
    var vibrateCount by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 1: Getar Perangkat (expect/actual)", style = MaterialTheme.typography.titleMedium)
        Text(
            "Mengakses hardware motor getar per platform menggunakan pola expect/actual Kotlin Multiplatform.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Platform Terdeteksi: $platform", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(4.dp))
                // 1. Penjelasan perilaku per-platform yang berbeda secara fungsional
                Text(
                    text = when {
                        platform.contains("Android", ignoreCase = true) ->
                            "Perilaku Android: Memanggil Vibrator / CombinedVibrator system service via Context."
                        platform.contains("iOS", ignoreCase = true) ->
                            "Perilaku iOS: Memanggil AudioServicesPlaySystemSound(kSystemSoundID_Vibrate) bawaan UIKit/AudioToolbox."
                        else ->
                            "Perilaku Desktop: No-op / mencetak log pesan ke console (karena perangkat PC umumnya tidak memiliki aktuator getar)."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Tombol untuk memicu pemanggilan fungsi expect vibrate()
        Button(
            onClick = {
                // 3. Panggil fungsi expect/actual vibrate
                vibrate()
                vibrateCount++
            }
        ) {
            Text("Panggil vibrate()")
        }

        if (vibrateCount > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tombol getar telah ditekan $vibrateCount kali.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ==============================================================================
// Hands-on 2: Permission Check (Platform-Aware)
// ==============================================================================

@Composable
fun Handson2ScreenSolusi() {
    // 1. Periksa izin kamera saat ini melalui fungsi expect/actual hasCameraPermission()
    var isGranted by remember { mutableStateOf(hasCameraPermission()) }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 2: Pemeriksaan Izin Kamera", style = MaterialTheme.typography.titleMedium)
        Text(
            "Memeriksa izin runtime platform (ContextCompat di Android, stub di Desktop/iOS).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 2. Visualisasi status izin kamera secara jelas dan adaptif
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isGranted)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Status Izin Kamera:",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isGranted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isGranted) "DIIZINKAN (GRANTED)" else "DITOLAK / BELUM DIIZINKAN (DENIED)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (isGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isGranted)
                        "Aplikasi memiliki hak akses ke modul sensor kamera perangkat."
                    else
                        "Aplikasi tidak memiliki izin. Pada Android, pengguna harus memberikan izin runtime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isGranted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { isGranted = hasCameraPermission() }) {
            Text("Periksa Ulang Izin")
        }
    }
}

// ==============================================================================
// Hands-on 3: Dependency Injection dengan Koin
// ==============================================================================

@Composable
fun Handson3ScreenSolusi() {
    // 1. Menyuntikkan (Inject) instance GreetingRepository dari service locator Koin
    //    menggunakan library koin-compose `koinInject<T>()`.
    val repository: GreetingRepository = koinInject()

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Solusi 3: Dependency Injection (Koin)", style = MaterialTheme.typography.titleMedium)
        Text(
            "Inversi dependensi (IoC) menggunakan Koin framework pada Compose Multiplatform.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Pesan dari GreetingRepository:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                // 2. Tampilkan teks sapaan yang disediakan oleh implementasi GreetingRepositoryImpl
                Text(
                    text = repository.greeting(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Komponen UI sama sekali tidak mengetahui kelas konkrit GreetingRepositoryImpl. Dependensi disuntikkan secara dinamis saat runtime oleh Koin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}
