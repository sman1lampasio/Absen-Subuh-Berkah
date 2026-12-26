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

    val DEFAULT_HOLIDAYS_2027: List<HolidayDto> = listOf(
        HolidayDto("HOL-2027-01-01", "2027-01-01", "Tahun Baru 2027 Masehi", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-01-05", "2027-01-05", "Isra Mikraj Nabi Muhammad SAW 1448 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-02-05", "2027-02-05", "Cuti Bersama Tahun Baru Imlek 2578 Kongzili", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2027-02-06", "2027-02-06", "Tahun Baru Imlek 2578 Kongzili", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-03-08", "2027-03-08", "Hari Suci Nyepi (Tahun Baru Saka 1949)", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-03-09", "2027-03-09", "Cuti Bersama Hari Raya Idul Fitri 1448 H", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2027-03-10", "2027-03-10", "Hari Raya Idul Fitri 1448 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-03-11", "2027-03-11", "Hari Raya Idul Fitri 1448 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-03-12", "2027-03-12", "Cuti Bersama Hari Raya Idul Fitri 1448 H", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2027-03-15", "2027-03-15", "Cuti Bersama Hari Raya Idul Fitri 1448 H", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2027-03-25", "2027-03-25", "Cuti Bersama Wafat Yesus Kristus", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2027-03-26", "2027-03-26", "Wafat Yesus Kristus", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-03-28", "2027-03-28", "Kebangkitan Yesus Kristus (Paskah)", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-05-01", "2027-05-01", "Hari Buruh Internasional", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-05-06", "2027-05-06", "Kenaikan Yesus Kristus", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-05-17", "2027-05-17", "Hari Raya Idul Adha 1448 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-05-18", "2027-05-18", "Cuti Bersama Hari Raya Idul Adha 1448 H", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2027-05-19", "2027-05-19", "Cuti Bersama Hari Raya Waisak 2571 BE", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2027-05-20", "2027-05-20", "Hari Raya Waisak 2571 BE", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-06-01", "2027-06-01", "Hari Lahir Pancasila", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-06-06", "2027-06-06", "Tahun Baru Islam 1 Muharam 1449 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-08-15", "2027-08-15", "Maulid Nabi Muhammad SAW 1449 Hijriah", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-08-17", "2027-08-17", "Hari Proklamasi Kemerdekaan RI", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-12-24", "2027-12-24", "Cuti Bersama Hari Raya Natal", "CUTI_BERSAMA", "AKTIF"),
        HolidayDto("HOL-2027-12-25", "2027-12-25", "Hari Raya Natal", "NASIONAL", "AKTIF"),
        HolidayDto("HOL-2027-12-26", "2027-12-26", "Isra Mikraj Nabi Muhammad SAW 1449 Hijriah", "NASIONAL", "AKTIF")
    )

    fun resolveHolidayStatus(
        dateIso: String,
        syncedHolidays: List<HolidayDto>,
        hasSyncedHolidays: Boolean,
        weekendHolidayEnabled: Boolean = true
    ): HolidayStatus {
        val target = dateIso.trim().take(10)
        val source = if (hasSyncedHolidays) syncedHolidays else DEFAULT_HOLIDAYS_2027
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
