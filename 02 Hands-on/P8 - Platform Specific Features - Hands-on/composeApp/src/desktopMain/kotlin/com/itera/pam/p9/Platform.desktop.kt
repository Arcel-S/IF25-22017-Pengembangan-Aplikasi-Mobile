package com.itera.pam.p9

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

actual fun getPlatformName(): String = "Desktop JVM ${System.getProperty("java.version")}"

actual fun vibrate() {
    println("Desktop tidak mendukung getar (vibrate) — no-op.")
}

actual fun hasCameraPermission(): Boolean = true // stub: model permission Desktop di luar cakupan hands-on ini

@Composable
actual fun TombolFotoPlatform(onIzinBerubah: () -> Unit) {
    var berkasTerpilih by remember { mutableStateOf<String?>(null) }
    Button(onClick = {
        val dialog = FileDialog(null as Frame?, "Pilih foto bukti", FileDialog.LOAD)
        dialog.isVisible = true
        val file = dialog.file?.let { File(dialog.directory, it) }
        berkasTerpilih = file?.let { "Dipilih: ${it.name} (${it.length()} B)" }
    }) {
        Text("Ambil foto bukti")
    }
    berkasTerpilih?.let { Text(it) }
}
