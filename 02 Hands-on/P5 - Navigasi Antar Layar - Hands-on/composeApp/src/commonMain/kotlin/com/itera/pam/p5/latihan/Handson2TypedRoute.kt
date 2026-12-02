package com.itera.pam.p5.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

// Tantangan Hands-on 2: Passing Data dengan Rute Bertipe & toRoute()
// Versi type-safe dari Handson2PassingData menggunakan @Serializable dan entry.toRoute().

@Serializable
private object RuteDaftarItem

@Serializable
private data class RuteDetailItem(val itemId: Int)

private data class ItemTyped(val id: Int, val nama: String)

private val daftarItemTyped = listOf(
    ItemTyped(1, "Buku Kotlin"),
    ItemTyped(2, "Laptop"),
    ItemTyped(3, "Headphone"),
)

@Composable
fun Handson2TypedScreen() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RuteDaftarItem) {
        composable<RuteDaftarItem> {
            HomeListTypedScreen(
                onPilih = { itemId -> navController.navigate(RuteDetailItem(itemId)) },
            )
        }
        composable<RuteDetailItem> { backStackEntry ->
            val rute = backStackEntry.toRoute<RuteDetailItem>()
            DetailItemTypedScreen(
                itemId = rute.itemId,
                onKembali = { navController.popBackStack() },
            )
        }
    }
}

@Composable
private fun HomeListTypedScreen(onPilih: (Int) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Daftar Item (Rute Bertipe)")
        daftarItemTyped.forEach { item ->
            Button(onClick = { onPilih(item.id) }) {
                Text(item.nama)
            }
        }
    }
}

@Composable
private fun DetailItemTypedScreen(itemId: Int, onKembali: () -> Unit) {
    val item = daftarItemTyped.find { it.id == itemId }
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Detail Item (Rute Bertipe)")
        Text("ID: $itemId")
        Text("Nama: ${item?.nama ?: "(tidak ditemukan)"}")
        Button(onClick = onKembali) {
            Text("< Kembali")
        }
    }
}
