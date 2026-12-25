package com.example.util

/**
 * Normalizes shift time strings coming from Google Sheets / Apps Script.
 * Google Sheets often converts time cells (e.g. "08:00") into JS Date strings like:
 * "Sat Dec 30 1899 04:30:00 GMT+0655 (Waktu Standar Singapura)".
 */
object TimeFormatUtils {
    private val HHMM_REGEX = Regex("""\b(\d{1,2})[:.](\d{2})(?::\d{2})?\b""")

    fun normalizeHhmm(raw: String?, fallback: String = "08:00"): String {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return fallback
        val match = HHMM_REGEX.find(text) ?: return fallback
        val hour = match.groupValues[1].toIntOrNull() ?: return fallback
        val minute = match.groupValues[2].toIntOrNull() ?: return fallback
        if (hour !in 0..23 || minute !in 0..59) return fallback
        return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    }
}
