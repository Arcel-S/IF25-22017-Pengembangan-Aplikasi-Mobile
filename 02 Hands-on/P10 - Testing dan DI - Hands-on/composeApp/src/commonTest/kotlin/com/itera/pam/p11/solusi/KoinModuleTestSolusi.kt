package com.itera.pam.p11.solusi

import com.itera.pam.p11.Counter
import com.itera.pam.p11.SessionLogger
import com.itera.pam.p11.di.appModule
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest
import org.koin.test.inject
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull

// Hands-on 3 Solusi: Koin DI Module Verification
// Menguji bahwa seluruh dependensi dalam modul Koin berhasil di-resolve tanpa exception.
class KoinModuleTestSolusi : KoinTest {

    // 1. Deklarasikan inject property dari container Koin
    private val counter: Counter by inject()
    private val sessionLogger: SessionLogger by inject()

    @BeforeTest
    fun setup() {
        // 2. Inisialisasi container Koin dengan modul aplikasi
        startKoin {
            modules(appModule)
        }
    }

    @AfterTest
    fun tearDown() {
        // 3. Bersihkan context Koin setelah test selesai agar tidak mengganggu test suite lain
        stopKoin()
    }

    @Test
    fun semuaDependencyDiAppModuleBerhasilDiResolve() {
        // 4. Verifikasi bahwa instance berhasil di-resolve dan bukan null
        assertNotNull(counter)
        assertNotNull(sessionLogger)
    }
}
