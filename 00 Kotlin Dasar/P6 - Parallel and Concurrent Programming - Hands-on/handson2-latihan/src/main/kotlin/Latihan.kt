import java.util.concurrent.Callable
import java.util.concurrent.Executors

// Hands-on 2: ExecutorService & Future
// Menjalankan 4 kalkulasi secara paralel menggunakan fixed thread pool.

fun hitungKuadrat(n: Int): Int {
    Thread.sleep(1000) // Simulasi kerja berat
    return n * n
}

fun main() {
    val angka = listOf(1, 2, 3, 4)
    val startTime = System.currentTimeMillis()

    val executor = Executors.newFixedThreadPool(4)
    try {
        val futures = angka.map { n -> executor.submit(Callable { hitungKuadrat(n) }) }
        val hasil = futures.map { it.get() }
        println("Hasil: $hasil")
    } finally {
        executor.shutdown()
    }

    val endTime = System.currentTimeMillis()
    println("Waktu: ${endTime - startTime}ms")
}
