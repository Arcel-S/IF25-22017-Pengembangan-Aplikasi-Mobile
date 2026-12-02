import java.util.concurrent.LinkedBlockingQueue
import kotlin.concurrent.thread

// Hands-on 3: Producer-Consumer dengan BlockingQueue
// Pola producer-consumer aman antar thread menggunakan LinkedBlockingQueue dan sentinel PESAN_SELESAI.

const val PESAN_SELESAI = "SELESAI"

fun main() {
    val queue = LinkedBlockingQueue<String>()

    val producer = thread {
        try {
            for (i in 1..5) {
                val pesan = "Pesan #$i"
                queue.put(pesan)
                println("[Producer] mengirim: $pesan")
                Thread.sleep(200)
            }
        } finally {
            queue.put(PESAN_SELESAI)
        }
    }

    val consumer = thread {
        while (true) {
            val pesan = queue.take()
            if (pesan == PESAN_SELESAI) break
            println("[Consumer] menerima: $pesan")
        }
    }

    producer.join()
    consumer.join()
    println("Selesai!")
}
