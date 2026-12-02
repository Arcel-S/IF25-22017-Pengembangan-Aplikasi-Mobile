package com.itera.pam.p9.ui

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.itera.pam.p9.hasCameraPermission

/**
 * Tombol pengambil foto bukti dengan alur izin runtime Android:
 * diizinkan -> kamera terbuka, ditolak sekali -> penjelasan, ditolak permanen -> tombol Buka Pengaturan.
 */
@Composable
fun TombolFoto(
    onFoto: (Bitmap?) -> Unit,
    onIzinBerubah: () -> Unit = {},
) {
    val context = LocalContext.current
    var ditolak by remember { mutableStateOf(false) }
    var ditolakPermanen by remember { mutableStateOf(false) }
    var infoFoto by remember { mutableStateOf<String?>(null) }

    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        infoFoto = bitmap?.let { "Foto bukti berhasil diambil (${it.width}x${it.height} px)" }
        onFoto(bitmap)
    }
    val izin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { boleh ->
        onIzinBerubah()
        if (boleh) {
            ditolak = false
            ditolakPermanen = false
            kamera.launch(null)
        } else {
            ditolak = true
            val activity = context.findActivity()
            val bisaTanyaLagi = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: false
            ditolakPermanen = !bisaTanyaLagi && !hasCameraPermission()
        }
    }

    Column {
        Button(onClick = { izin.launch(Manifest.permission.CAMERA) }) {
            Text("Ambil foto bukti")
        }
        if (ditolak) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (ditolakPermanen) {
                    "Izin kamera dimatikan. Foto membantu petugas melihat kerusakan; tanpa foto, form tetap berjalan."
                } else {
                    "Izin kamera ditolak. Foto membantu petugas melihat kerusakan; tanpa foto, laporan tetap terkirim."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            if (ditolakPermanen) {
                TextButton(onClick = { bukaPengaturan(context) }) {
                    Text("Buka Pengaturan")
                }
            }
        }
        infoFoto?.let { teks ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(teks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}
