package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EmployeeProfile(
    val nip: String = "198501012010011001",
    val nama: String = "Pegawai Satpol PP",
    val jabatan: String = "Polisi Pamong Praja Pelaksana",
    val divisi: String = "Satpol PP Prov. Sulteng",
    val shiftStart: String = "08:00",
    val shiftEnd: String = "16:00",
    val lateToleranceMinutes: Int = 15,
    val workDays: String = "Senin - Jumat"
)

@JsonClass(generateAdapter = true)
data class OfficeGeofence(
    val officeName: String = "Kantor Satpol PP Prov. Sulteng",
    val latitude: Double = -0.897553,
    val longitude: Double = 119.878073,
    val radiusMeters: Int = 100,
    val assignmentType: String = "NORMAL",
    val assignmentNote: String = "",
    val assignmentStart: String = "",
    val assignmentEnd: String = "",
    val allowAnyLocation: Boolean = false,
    val isOnLeave: Boolean = false,
    val deviceBound: Boolean = false,
    val deviceInfo: String = "",
    val deviceBoundAt: String = "",
    val weekendHolidayEnabled: Boolean = true
)

@JsonClass(generateAdapter = true)
data class BackendConfig(
    val appsScriptUrl: String = "",
    val apiSecret: String = ""
) {
    val isConfigured: Boolean
        get() = appsScriptUrl.trim().startsWith("https://")
}

object AttendanceType {
    const val MASUK = "MASUK"
    const val PULANG = "PULANG"
}

object AttendanceStatus {
    const val TEPAT_WAKTU = "TEPAT_WAKTU"
    const val TERLAMBAT = "TERLAMBAT"
    const val DINAS_LUAR = "DINAS_LUAR"
    const val PULANG = "PULANG"
    const val BELUM_HADIR = "BELUM_HADIR"
}

@JsonClass(generateAdapter = true)
data class AttendanceRecord(
    val id: String,
    val date: String,
    val nip: String,
    val nama: String,
    val jabatan: String,
    val divisi: String,
    val type: String,
    val time: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double,
    val insideRadius: Boolean,
    val attendanceStatus: String,
    val selfieUrl: String = "",
    val localSelfiePath: String = "",
    val note: String = "",
    val syncedToSheets: Boolean = true,
    val createdAtIso: String = ""
)

@JsonClass(generateAdapter = true)
data class DashboardSummary(
    val totalEmployees: Int = 0,
    val presentCount: Int = 0,
    val onTimeCount: Int = 0,
    val lateCount: Int = 0,
    val checkedOutCount: Int = 0,
    val absentCount: Int = 0,
    val outsideRadiusCount: Int = 0
)

@JsonClass(generateAdapter = true)
data class EmployeeDailyStatus(
    val nip: String,
    val nama: String,
    val jabatan: String = "",
    val divisi: String = "",
    val checkInTime: String? = null,
    val checkOutTime: String? = null,
    val status: String = AttendanceStatus.BELUM_HADIR,
    val distanceMeters: Double = 0.0,
    val insideRadius: Boolean = true,
    val selfieUrl: String = ""
)

@JsonClass(generateAdapter = true)
data class OfficeConfigDto(
    val officeName: String = "Kantor Satpol PP Prov. Sulteng",
    val latitude: Double = -0.897553,
    val longitude: Double = 119.878073,
    val radiusMeters: Double = 100.0,
    val workStart: String = "08:00",
    val workEnd: String = "16:00",
    val lateToleranceMinutes: Int = 15,
    val workDays: String = "Senin - Jumat",
    val isCustomLocation: Boolean = false,
    val isCustomShift: Boolean = false,
    val employeeFound: Boolean = false,
    val employeeNip: String = "",
    val employeeNama: String = "",
    val employeeJabatan: String = "",
    val employeeDivisi: String = "",
    val assignmentType: String = "NORMAL",
    val assignmentNote: String = "",
    val assignmentStart: String = "",
    val assignmentEnd: String = "",
    val allowAnyLocation: Boolean = false,
    val isOnLeave: Boolean = false,
    val deviceBound: Boolean = false,
    val deviceInfo: String = "",
    val deviceBoundAt: String = "",
    val isHoliday: Boolean = false,
    val holidayName: String = "",
    val holidayType: String = "",
    val isWeekendHoliday: Boolean = false,
    val weekendHolidayEnabled: Boolean = true,
    val holidays: List<HolidayDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class HolidayDto(
    val id: String = "",
    val tanggal: String = "",
    val nama: String = "",
    val jenis: String = "NASIONAL",
    val status: String = "AKTIF"
)

@JsonClass(generateAdapter = true)
data class EmployeeDto(
    val nip: String = "",
    val nama: String = "",
    val jabatan: String = "",
    val divisi: String = "",
    val officeName: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radiusMeters: Double? = null,
    val shiftStart: String = "",
    val shiftEnd: String = "",
    val lateToleranceMinutes: Int? = null,
    val workDays: String = "",
    val hasCustomLocation: Boolean = false,
    val hasCustomShift: Boolean = false
)

@JsonClass(generateAdapter = true)
data class EmployeesResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val employees: List<EmployeeDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ConfigResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val deviceMismatch: Boolean = false,
    val boundDeviceInfo: String = "",
    val officeConfig: OfficeConfigDto? = null
)

@JsonClass(generateAdapter = true)
data class DashboardResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val date: String = "",
    val summary: DashboardSummary? = null,
    val records: List<AttendanceRecord> = emptyList(),
    val employees: List<EmployeeDailyStatus> = emptyList(),
    val officeConfig: OfficeConfigDto? = null
)

@JsonClass(generateAdapter = true)
data class HistoryResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val deviceMismatch: Boolean = false,
    val boundDeviceInfo: String = "",
    val records: List<AttendanceRecord> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CheckInRequest(
    val action: String,
    val apiKey: String = "",
    val id: String,
    val nip: String,
    val nama: String,
    val jabatan: String,
    val divisi: String,
    val date: String,
    val time: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double,
    val insideRadius: Boolean,
    val attendanceStatus: String,
    val selfieBase64: String = "",
    val note: String = "",
    val deviceId: String = "",
    val deviceInfo: String = ""
)

@JsonClass(generateAdapter = true)
data class CheckInResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val duplicate: Boolean = false,
    val isHoliday: Boolean = false,
    val deviceMismatch: Boolean = false,
    val boundDeviceInfo: String = "",
    val record: AttendanceRecord? = null
)

@JsonClass(generateAdapter = true)
data class PingResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val spreadsheetName: String? = null,
    val serverTime: String? = null
)

@JsonClass(generateAdapter = true)
data class SaveOfficeConfigRequest(
    val action: String = "save_config",
    val apiKey: String = "",
    val officeName: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int,
    val workStart: String,
    val workEnd: String,
    val lateToleranceMinutes: Int = 15,
    val workDays: String = "Senin - Jumat"
)
