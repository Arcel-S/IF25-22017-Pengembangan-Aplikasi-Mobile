package com.itera.pam.p6

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException

/**
 * Menerjemahkan exception jaringan Ktor menjadi pesan kesalahan berbahasa Indonesia yang mudah dipahami pengguna.
 */
fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Server terlalu lama menjawab. Coba lagi."
    is ClientRequestException -> if (e.response.status.value == 404) {
        "Data tidak ditemukan."
    } else {
        "Permintaan ditolak server (${e.response.status.value})."
    }
    is ServerResponseException -> "Server sedang bermasalah (${e.response.status.value}). Coba lagi nanti."
    else -> "Tidak bisa terhubung. Periksa internet."
}
