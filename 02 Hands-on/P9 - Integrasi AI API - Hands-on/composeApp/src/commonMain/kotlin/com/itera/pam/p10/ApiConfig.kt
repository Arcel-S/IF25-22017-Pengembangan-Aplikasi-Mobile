package com.itera.pam.p10

// Kunci API TIDAK boleh ditulis langsung di kode sumber atau di-commit ke Git.
// Pada Android nilai ini dibaca dari local.properties (BuildConfig.GEMINI_API_KEY),
// sedangkan pada Desktop dibaca dari variabel lingkungan GEMINI_API_KEY.
val GEMINI_API_KEY: String
    get() = getGeminiApiKey()

const val GEMINI_MODEL = "gemini-3.5-flash-lite"
const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
