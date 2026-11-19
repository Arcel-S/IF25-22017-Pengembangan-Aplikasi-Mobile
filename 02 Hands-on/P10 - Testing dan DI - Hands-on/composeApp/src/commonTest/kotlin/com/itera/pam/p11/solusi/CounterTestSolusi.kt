package com.itera.pam.p11.solusi

import com.itera.pam.p11.Counter
import kotlin.test.Test
import kotlin.test.assertEquals

// Hands-on 1 Solusi: Unit Test Dasar — Counter (Arrange-Act-Assert)
// Menerapkan pengujian unit deterministik pada state counter menggunakan pola AAA.
class CounterTestSolusi {

    @Test
    fun incrementMenambahNilaiCounter() {
        // 1. Arrange: Inisialisasi unit yang akan diuji
        val counter = Counter()

        // 2. Act: Lakukan tindakan mutasi nilai counter
        counter.increment()
        counter.increment()

        // 3. Assert: Verifikasi bahwa nilai akhir sesuai ekspektasi (2)
        assertEquals(2, counter.value.value)
    }

    @Test
    fun decrementTidakBolehMembuatNilaiDiBawahNol() {
        // 1. Arrange: Siapkan counter baru dengan nilai awal 0
        val counter = Counter()

        // 2. Act: Coba kurangi nilai di bawah batas minimum (0)
        counter.decrement()

        // 3. Assert: Nilai counter harus tetap 0 (tidak tembus menjadi -1)
        assertEquals(0, counter.value.value)
    }

    @Test
    fun resetMengembalikanNilaiKeNol() {
        // 1. Arrange: Naikkan counter ke angka tertentu
        val counter = Counter()
        counter.increment()
        counter.increment()
        counter.increment()

        // 2. Act: Panggil operasi reset
        counter.reset()

        // 3. Assert: Pastikan nilai state kembali ke 0
        assertEquals(0, counter.value.value)
    }
}
