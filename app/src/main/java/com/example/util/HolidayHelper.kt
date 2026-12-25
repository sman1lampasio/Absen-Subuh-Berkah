package com.example.util

import com.example.data.model.HolidayDto
import java.util.Calendar
import java.util.TimeZone

data class HolidayStatus(
    val isHoliday: Boolean = false,
    val holidayName: String = "",
    val holidayType: String = "",
    val isWeekendHoliday: Boolean = false
) {
    val greeting: String
        get() = if (isHoliday) "Selamat Berlibur" else ""
}

object HolidayHelper {

    val DEFAULT_HOLIDAYS_2026: List<HolidayDto> = listOf(
        HolidayDto("HOL-2026-01-01", "2026-01-01", "Tahun Baru 2026 Masehi", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-01-16", "2026-01-16", "Isra Mikraj Nabi Muhammad SAW", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-02-16", "2026-02-16", "Cuti Bersama Tahun Baru Imlek 2577 Kongzili", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2026-02-17", "2026-02-17", "Tahun Baru Imlek 2577 Kongzili", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-03-18", "2026-03-18", "Cuti Bersama Hari Suci Nyepi", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2026-03-19", "2026-03-19", "Hari Suci Nyepi (Tahun Baru Saka 1948)", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-03-20", "2026-03-20", "Cuti Bersama Hari Raya Idul Fitri 1447 H", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2026-03-21", "2026-03-21", "Hari Raya Idul Fitri 1447 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-03-22", "2026-03-22", "Hari Raya Idul Fitri 1447 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-03-23", "2026-03-23", "Cuti Bersama Hari Raya Idul Fitri 1447 H", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2026-03-24", "2026-03-24", "Cuti Bersama Hari Raya Idul Fitri 1447 H", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2026-04-03", "2026-04-03", "Wafat Yesus Kristus", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-04-05", "2026-04-05", "Kebangkitan Yesus Kristus (Paskah)", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-05-01", "2026-05-01", "Hari Buruh Internasional", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-05-14", "2026-05-14", "Kenaikan Yesus Kristus", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-05-15", "2026-05-15", "Cuti Bersama Kenaikan Yesus Kristus", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2026-05-27", "2026-05-27", "Hari Raya Idul Adha 1447 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-05-28", "2026-05-28", "Cuti Bersama Hari Raya Idul Adha 1447 H", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2026-05-31", "2026-05-31", "Hari Raya Waisak 2570 BE", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-06-01", "2026-06-01", "Hari Lahir Pancasila", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-06-16", "2026-06-16", "Tahun Baru Islam 1 Muharam 1448 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-08-17", "2026-08-17", "Hari Proklamasi Kemerdekaan RI", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-08-25", "2026-08-25", "Maulid Nabi Muhammad SAW", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2026-12-24", "2026-12-24", "Cuti Bersama Hari Raya Natal", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2026-12-25", "2026-12-25", "Hari Raya Natal", "NASIONAL", "AKTIF")
    )

    fun resolveHolidayStatus(
        dateIso: String,
        syncedHolidays: List<HolidayDto>,
        hasSyncedHolidays: Boolean,
        weekendHolidayEnabled: Boolean = true
    ): HolidayStatus {
        val target = dateIso.trim().take(10)
        val source = if (hasSyncedHolidays) syncedHolidays else DEFAULT_HOLIDAYS_2026
        val matched = source.firstOrNull {
            it.status.equals("AKTIF", ignoreCase = true) && it.tanggal.trim().take(10) == target
        }
        if (matched != null) {
            return HolidayStatus(
                isHoliday = true,
                holidayName = matched.nama.ifBlank { "Hari Libur" },
                holidayType = matched.jenis.ifBlank { "NASIONAL" },
                isWeekendHoliday = false
            )
        }
        if (weekendHolidayEnabled) {
            val dow = isoDayOfWeek(target)
            if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                val label = if (dow == Calendar.SATURDAY) "Sabtu" else "Minggu"
                return HolidayStatus(
                    isHoliday = true,
                    holidayName = "Hari Libur Akhir Pekan ($label)",
                    holidayType = "AKHIR_PEKAN",
                    isWeekendHoliday = true
                )
            }
        }
        return HolidayStatus(isHoliday = false)
    }

    private fun isoDayOfWeek(dateIso: String): Int {
        val parts = dateIso.split("-")
        if (parts.size != 3) return -1
        val year = parts[0].toIntOrNull() ?: return -1
        val month = parts[1].toIntOrNull() ?: return -1
        val day = parts[2].toIntOrNull() ?: return -1
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(year, month - 1, day)
        return cal.get(Calendar.DAY_OF_WEEK)
    }
}
