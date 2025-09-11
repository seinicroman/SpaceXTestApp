package com.example.spacextestapp.utils

import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val formatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())

fun formatUtc(isoUtc: String): String = runCatching {
    formatter.format(Instant.parse(isoUtc))
}.getOrElse { isoUtc }

fun formatLaunchDate(raw: String, pattern: String = "dd.MM.yyyy HH:mm"): String {
    if (raw.isBlank()) return ""

    val formatter = DateTimeFormatter.ofPattern(pattern).withLocale(Locale.getDefault())

    return try {
        val instant = Instant.parse(raw)
        val zdt = instant.atZone(ZoneId.systemDefault())
        zdt.format(formatter)
    } catch (e1: Exception) {
        try {
            val odt = OffsetDateTime.parse(raw)
            odt.toInstant().atZone(ZoneId.systemDefault()).format(formatter)
        } catch (e2: Exception) {
            try {
                val ldt = LocalDateTime.parse(raw)
                ldt.atZone(ZoneId.systemDefault()).format(formatter)
            } catch (e3: Exception) {
                raw
            }
        }
    }
}