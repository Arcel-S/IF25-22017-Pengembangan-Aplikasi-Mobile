package com.itera.pam.p11

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Pertemuan 11 berfokus pada unit testing dan DI (non-UI) sehingga seluruh
// solusinya berada di composeApp/src/commonTest/kotlin/com/itera/pam/p11/solusi/.
@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text("Hands-on Pertemuan 11", style = MaterialTheme.typography.titleLarge)
                Text("Testing dan Dependency Injection", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Seluruh solusi pertemuan ini berupa unit test non-UI di:")
                Text("composeApp/src/commonTest/kotlin/com/itera/pam/p11/solusi/")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Jalankan via terminal: ./gradlew :composeApp:desktopTest")
            }
        }
    }
}
