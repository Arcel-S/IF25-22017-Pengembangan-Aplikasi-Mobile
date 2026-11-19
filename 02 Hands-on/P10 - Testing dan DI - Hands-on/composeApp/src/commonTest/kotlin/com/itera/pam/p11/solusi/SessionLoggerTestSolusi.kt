package com.itera.pam.p11.solusi

import com.itera.pam.p11.ClockProvider
import com.itera.pam.p11.SessionLogger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource
import kotlin.time.TimeSource

// Hands-on 2 Solusi: Test Double — Fake ClockProvider
// Menggantikan jam waktu nyata dengan jam simulasi virtual (TestTimeSource)
// yang dapat dimajukan secara terkontrol agar pengujian berdurasi deterministik dan tidak flaky.
class FakeClockProviderSolusi(
    val source: TestTimeSource = TestTimeSource()
) : ClockProvider, TimeSource by source

class SessionLoggerTestSolusi {

    @Test
    fun endSessionMengembalikanDurasiYangDimajukanPadaFakeClock() {
        // 1. Arrange: Siapkan FakeClockProvider menggunakan TestTimeSource
        val fakeClock = FakeClockProviderSolusi()
        val logger = SessionLogger(fakeClock)

        // 2. Act: Mulai sesi pencatatan waktu
        logger.startSession()

        // 3. Majukan waktu palsu secara manual sebesar 5 detik (instan, 0ms CPU time)
        fakeClock.source += 5.seconds

        // 4. Akhiri sesi dan ambil durasi yang terhitung
        val durasiTercatat = logger.endSession()

        // 5. Assert: Durasi harus persis sama dengan waktu yang dimajukan (5 detik)
        assertEquals(5.seconds, durasiTercatat)
    }
}
