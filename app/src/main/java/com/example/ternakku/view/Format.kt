package com.example.ternakku.view

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")

fun formatRupiah(harga: Int): String =
    NumberFormat.getCurrencyInstance(localeIndonesia).apply {
        maximumFractionDigits = 0
    }.format(harga)

// "2024-05-01" -> "01 Mei 2024"
fun formatTanggal(tanggal: String?): String? = try {
    tanggal?.takeIf { it.isNotBlank() }?.let {
        LocalDate.parse(it.take(10))
            .format(DateTimeFormatter.ofPattern("dd MMMM yyyy", localeIndonesia))
    }
} catch (e: Exception) {
    tanggal
}

// Konversi untuk DatePicker Material3 (millis UTC) <-> "yyyy-MM-dd"
fun millisToTanggal(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

fun tanggalToMillis(tanggal: String): Long? = try {
    LocalDate.parse(tanggal).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
} catch (e: Exception) {
    null
}
