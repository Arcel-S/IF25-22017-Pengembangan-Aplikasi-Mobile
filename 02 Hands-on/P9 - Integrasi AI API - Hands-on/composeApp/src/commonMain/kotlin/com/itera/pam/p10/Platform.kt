package com.itera.pam.p10

expect fun getPlatformName(): String

/** Mengambil kunci Gemini API dari konfigurasi lokal platform (tidak ditulis ke kode sumber). */
expect fun getGeminiApiKey(): String
