package com.itera.pam.p7.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.util.Properties

actual class DatabaseDriverFactory(
    private val url: String = "jdbc:sqlite:catatan.db",
) {
    actual fun createDriver(): SqlDriver {
        // Menggunakan berkas lokal `catatan.db` dan Schema pada Properties/JdbcSqliteDriver
        // agar data catatan serta preferensi bertahan setelah proses desktop ditutup ulang.
        return JdbcSqliteDriver(url, Properties(), AppDatabase.Schema)
    }
}
