package com.itera.pam.p9.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p9.getPlatformName
import com.itera.pam.p9.vibrate

// Hands-on 1: expect/actual Lanjutan — Getar Perangkat
@Composable
fun Handson1Screen() {
    var count by remember { mutableStateOf(0) }
    val platform = getPlatformName()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hands-on 1: Getar Perangkat (expect/actual)")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Platform aktif: $platform")
        Text("Android & iOS bergetar sungguhan melalui SDK perangkat; Desktop hanya mencetak log ke console.")
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            vibrate()
            count++
        }) {
            Text("Getar!")
        }
        if (count > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("vibrate() dipanggil $count kali.")
        }
    }
}
