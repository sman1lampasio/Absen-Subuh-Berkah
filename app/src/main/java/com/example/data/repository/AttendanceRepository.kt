package com.example.data.repository

import com.example.data.local.PreferencesStore
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.BackendConfig
import com.example.data.model.CheckInRequest
import com.example.data.model.DashboardResponse
import com.example.data.model.EmployeeProfile
import com.example.data.model.HolidayDto
import com.example.data.model.OfficeGeofence
import com.example.data.model.PingResponse
import com.example.data.model.SaveOfficeConfigRequest
import com.example.data.network.AppsScriptClient
import com.example.util.DeviceIdentity
import com.example.util.HolidayHelper
import com.example.util.ImageUtils
import com.example.util.TimeFormatUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

class DeviceMismatchException(message: String) : IllegalStateException(message)

data class SubmitResult(
    val record: AttendanceRecord?,
    val syncedToSheets: Boolean,
    val message: String,
    val accepted: Boolean = true,
    val deviceMismatch: Boolean = false
)

class AttendanceRepository(
    private val preferencesStore: PreferencesStore,
    private val appsScriptClient: AppsScriptClient = AppsScriptClient(),
    private val deviceIdentityProvider: () -> DeviceIdentity = { DeviceIdentity("", "") }
) {
    val isLoggedIn: Flow<Boolean> = preferencesStore.isLoggedIn
    val employeeProfile: Flow<EmployeeProfile> = preferencesStore.employeeProfile
    val officeGeofence: Flow<OfficeGeofence> = preferencesStore.officeGeofence
    val backendConfig: Flow<BackendConfig> = preferencesStore.backendConfig
    val localRecords: Flow<List<AttendanceRecord>> = preferencesStore.localRecords
    val holidays: Flow<List<HolidayDto>> = preferencesStore.holidays
    val holidaysSynced: Flow<Boolean> = preferencesStore.holidaysSynced

    suspend fun logout() {
        preferencesStore.logoutEmployee()
    }

    suspend fun loginWithNip(nip: String): Result<com.example.data.model.OfficeConfigDto> {
        val cleanNip = nip.trim()
        if (cleanNip.isEmpty()) {
            return Result.failure(IllegalArgumentException("Masukkan NIP pegawai terlebih dahulu."))
        }
        val config = preferencesStore.backendConfig.first()
        if (!config.isConfigured) {
            return Result.failure(
                IllegalStateException("URL Apps Script belum diatur. Buka Pengaturan Server di bawah untuk memasukkan URL Web App.")
            )
        }
        val identity = deviceIdentityProvider()
        return appsScriptClient.loginEmployee(
            webAppUrl = config.appsScriptUrl,
            apiSecret = config.apiSecret,
            nip = cleanNip,
            deviceId = identity.deviceId,
            deviceInfo = identity.deviceInfo
        ).mapCatching { resp ->
            if (resp.deviceMismatch) {
                throw DeviceMismatchException(
                    resp.message ?: "NIP ini sudah terdaftar pada perangkat lain (${resp.boundDeviceInfo.ifBlank { "HP lain" }}). Minta admin reset perangkat di Dashboard."
                )
            }
            val dto = resp.officeConfig
            if (!resp.ok || dto == null) {
                throw IllegalStateException(resp.message ?: "Gagal login menggunakan NIP.")
            }
            val enrichedDto = dto.copy(
                deviceBound = true,
                deviceInfo = dto.deviceInfo.ifBlank { identity.deviceInfo }
            )
            applyOfficeConfigDto(enrichedDto, cleanNip)
            preferencesStore.setLoggedIn(true)
            runCatching { refreshEmployeeHistory() }
            enrichedDto
        }
    }

    suspend fun saveEmployeeProfile(profile: EmployeeProfile) {
        preferencesStore.saveEmployeeProfile(profile)
    }

    suspend fun saveOfficeGeofence(geofence: OfficeGeofence) {
        preferencesStore.saveOfficeGeofence(geofence)
    }

    suspend fun saveBackendConfig(config: BackendConfig) {
        preferencesStore.saveBackendConfig(config)
    }

    suspend fun testConnection(url: String, secret: String): Result<PingResponse> {
        return appsScriptClient.ping(url, secret)
    }

    suspend fun pushOfficeConfigToSheets(
        geofence: OfficeGeofence,
        profile: EmployeeProfile
    ): Result<PingResponse> {
        val config = preferencesStore.backendConfig.first()
        if (!config.isConfigured) {
            return Result.failure(IllegalStateException("URL Apps Script belum diatur."))
        }
        return appsScriptClient.saveOfficeConfig(
            webAppUrl = config.appsScriptUrl,
            requestBody = SaveOfficeConfigRequest(
                apiKey = config.apiSecret,
                officeName = geofence.officeName,
                latitude = geofence.latitude,
                longitude = geofence.longitude,
                radiusMeters = geofence.radiusMeters,
                workStart = TimeFormatUtils.normalizeHhmm(profile.shiftStart, "08:00"),
                workEnd = TimeFormatUtils.normalizeHhmm(profile.shiftEnd, "16:00"),
                lateToleranceMinutes = profile.lateToleranceMinutes,
                workDays = profile.workDays
            )
        )
    }

    suspend fun pullOfficeConfigFromSheets(
        overrideNip: String? = null
    ): Result<com.example.data.model.OfficeConfigDto> {
        val config = preferencesStore.backendConfig.first()
        if (!config.isConfigured) {
            return Result.failure(IllegalStateException("URL Apps Script belum diatur."))
        }
        val currentProfile = preferencesStore.employeeProfile.first()
        val targetNip = overrideNip?.trim()?.takeIf { it.isNotBlank() } ?: currentProfile.nip.trim()
        val identity = deviceIdentityProvider()
        return appsScriptClient.fetchOfficeConfig(
            webAppUrl = config.appsScriptUrl,
            apiSecret = config.apiSecret,
            nip = targetNip,
            deviceId = identity.deviceId,
            deviceInfo = identity.deviceInfo
        )
            .mapCatching { resp ->
                if (resp.deviceMismatch) {
                    throw DeviceMismatchException(
                        resp.message ?: "NIP ini sudah terdaftar pada perangkat lain. Hubungi admin untuk reset perangkat."
                    )
                }
                var dto = resp.officeConfig
                if (!resp.ok || dto == null) {
                    throw IllegalStateException(resp.message ?: "Gagal memuat pengaturan dari Sheets.")
                }
                if (!dto.employeeFound && targetNip.isNotBlank()) {
                    val empResp = appsScriptClient.fetchEmployees(config.appsScriptUrl, config.apiSecret).getOrNull()
                    val matched = empResp?.employees?.firstOrNull { it.nip.trim() == targetNip }
                    if (matched != null) {
                        dto = dto.copy(
                            employeeFound = true,
                            employeeNip = matched.nip.trim(),
                            employeeNama = matched.nama.trim(),
                            employeeJabatan = matched.jabatan.trim(),
                            employeeDivisi = matched.divisi.trim(),
                            officeName = if (matched.hasCustomLocation && matched.officeName.isNotBlank()) matched.officeName else dto.officeName,
                            latitude = if (matched.hasCustomLocation && matched.latitude != null) matched.latitude else dto.latitude,
                            longitude = if (matched.hasCustomLocation && matched.longitude != null) matched.longitude else dto.longitude,
                            radiusMeters = matched.radiusMeters ?: dto.radiusMeters,
                            workStart = matched.shiftStart.ifBlank { dto.workStart },
                            workEnd = matched.shiftEnd.ifBlank { dto.workEnd },
                            lateToleranceMinutes = matched.lateToleranceMinutes ?: dto.lateToleranceMinutes,
                            workDays = matched.workDays.ifBlank { dto.workDays }
                        )
                    }
                }
                applyOfficeConfigDto(dto, targetNip)
                dto
            }
    }

    suspend fun applyOfficeConfigDto(
        dto: com.example.data.model.OfficeConfigDto,
        fallbackNip: String = ""
    ) {
        val currentProfile = preferencesStore.employeeProfile.first()
        val cleanOfficeName = dto.officeName.trim().let {
            if (it.isEmpty() || it.equals("Kantor Pusat", ignoreCase = true)) {
                "Kantor Satpol PP Prov. Sulteng"
            } else {
                it.replace(Regex("Kantor\\s+Pusat", RegexOption.IGNORE_CASE), "Kantor Satpol PP Prov. Sulteng")
            }
        }
        preferencesStore.saveOfficeGeofence(
            OfficeGeofence(
                officeName = cleanOfficeName,
                latitude = dto.latitude,
                longitude = dto.longitude,
                radiusMeters = dto.radiusMeters.roundToInt().coerceIn(20, 5000),
                assignmentType = dto.assignmentType.ifBlank { "NORMAL" },
                assignmentNote = dto.assignmentNote,
                assignmentStart = dto.assignmentStart,
                assignmentEnd = dto.assignmentEnd,
                allowAnyLocation = dto.allowAnyLocation,
                isOnLeave = dto.isOnLeave,
                deviceBound = dto.deviceBound,
                deviceInfo = dto.deviceInfo,
                deviceBoundAt = dto.deviceBoundAt,
                weekendHolidayEnabled = dto.weekendHolidayEnabled
            )
        )
        preferencesStore.saveHolidays(
            holidays = dto.holidays,
            weekendHolidayEnabled = dto.weekendHolidayEnabled
        )
        val resolvedNip = dto.employeeNip.trim().ifBlank { fallbackNip.trim().ifBlank { currentProfile.nip } }
        val resolvedNama = if (dto.employeeFound && dto.employeeNama.isNotBlank()) dto.employeeNama.trim() else currentProfile.nama
        val resolvedJabatan = if (dto.employeeFound && dto.employeeJabatan.isNotBlank()) dto.employeeJabatan.trim() else currentProfile.jabatan
        val resolvedDivisi = if (dto.employeeFound && dto.employeeDivisi.isNotBlank()) dto.employeeDivisi.trim() else currentProfile.divisi
        preferencesStore.saveEmployeeProfile(
            currentProfile.copy(
                nip = resolvedNip,
                nama = resolvedNama,
                jabatan = resolvedJabatan,
                divisi = resolvedDivisi,
                shiftStart = TimeFormatUtils.normalizeHhmm(dto.workStart, "08:00"),
                shiftEnd = TimeFormatUtils.normalizeHhmm(dto.workEnd, "16:00"),
                lateToleranceMinutes = dto.lateToleranceMinutes,
                workDays = dto.workDays
            )
        )
    }

    suspend fun submitAttendance(
        type: String,
        latitude: Double,
        longitude: Double,
        distanceMeters: Double,
        insideRadius: Boolean,
        selfieFilePath: String,
        note: String
    ): SubmitResult {
        val profile = preferencesStore.employeeProfile.first()
        val geofence = preferencesStore.officeGeofence.first()
        val backend = preferencesStore.backendConfig.first()

        val nowCheck = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val holStatus = HolidayHelper.resolveHolidayStatus(
            dateIso = nowCheck,
            syncedHolidays = preferencesStore.holidays.first(),
            hasSyncedHolidays = preferencesStore.holidaysSynced.first(),
            weekendHolidayEnabled = geofence.weekendHolidayEnabled
        )
        if (holStatus.isHoliday) {
            return SubmitResult(
                record = null,
                syncedToSheets = false,
                accepted = false,
                message = "Selamat Berlibur! Hari ini ${holStatus.holidayName}. Presensi tidak diperlukan."
            )
        }

        if (geofence.isOnLeave) {
            val period = if (geofence.assignmentStart.isNotBlank() && geofence.assignmentEnd.isNotBlank()) {
                " (${geofence.assignmentStart} s/d ${geofence.assignmentEnd})"
            } else ""
            return SubmitResult(
                record = null,
                syncedToSheets = false,
                accepted = false,
                message = "Anda sedang berstatus CUTI$period. Presensi tidak diperlukan hari ini."
            )
        }

        // Re-verify geofence distance strictly against dashboard configuration (unless Dinas Luar)
        val computedDistance = com.example.util.LocationHelper.calculateDistanceMeters(
            latitude, longitude, geofence.latitude, geofence.longitude
        )
        val isDinasLuar = geofence.allowAnyLocation
        val verifiedInside = computedDistance <= geofence.radiusMeters.toDouble()
        if (!isDinasLuar && !verifiedInside) {
            return SubmitResult(
                record = null,
                syncedToSheets = false,
                accepted = false,
                message = "Presensi ditolak! Anda berada di luar lokasi dashboard (${computedDistance.roundToInt()} m, maks ${geofence.radiusMeters} m)."
            )
        }

        val now = Date()
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
        val timeStr = SimpleDateFormat("HH:mm:ss", Locale.US).format(now)
        val targetNip = profile.nip.trim()
        val existingToday = preferencesStore.localRecords.first().firstOrNull { r ->
            r.date == dateStr &&
                r.type.equals(type, ignoreCase = true) &&
                (targetNip.isBlank() || r.nip.isBlank() || r.nip.trim() == targetNip)
        }
        if (existingToday != null) {
            val lbl = if (type.equals(AttendanceType.PULANG, ignoreCase = true)) "Check-Out Pulang" else "Check-In Masuk"
            return SubmitResult(
                record = null,
                syncedToSheets = false,
                accepted = false,
                message = "Anda sudah melakukan presensi $lbl hari ini (${existingToday.time.take(5)}). Presensi hanya dapat dilakukan 1 kali per hari."
            )
        }
        val hhmm = timeStr.substring(0, 5)
        val computedStatus = when {
            type == AttendanceType.PULANG -> AttendanceStatus.PULANG
            isDinasLuar -> AttendanceStatus.DINAS_LUAR
            isWithinTolerance(hhmm, profile.shiftStart, profile.lateToleranceMinutes) ->
                AttendanceStatus.TEPAT_WAKTU
            else -> AttendanceStatus.TERLAMBAT
        }

        val cleanNote = note.trim()
        val finalNote = if (isDinasLuar && !cleanNote.startsWith("[Dinas Luar]", ignoreCase = true)) {
            if (cleanNote.isNotEmpty()) "[Dinas Luar] $cleanNote" else "[Dinas Luar]"
        } else {
            cleanNote
        }

        val recordId = UUID.randomUUID().toString()
        val roundedDistance = (computedDistance * 10.0).roundToInt() / 10.0

        val baseRecord = AttendanceRecord(
            id = recordId,
            date = dateStr,
            nip = profile.nip,
            nama = profile.nama,
            jabatan = profile.jabatan,
            divisi = profile.divisi,
            type = type,
            time = timeStr,
            latitude = latitude,
            longitude = longitude,
            distanceMeters = roundedDistance,
            insideRadius = verifiedInside || isDinasLuar,
            attendanceStatus = computedStatus,
            selfieUrl = "",
            localSelfiePath = selfieFilePath,
            note = finalNote,
            syncedToSheets = false,
            createdAtIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(now)
        )

        if (!backend.isConfigured) {
            preferencesStore.upsertLocalRecord(baseRecord)
            return SubmitResult(
                record = baseRecord,
                syncedToSheets = false,
                message = "Tersimpan di perangkat. Hubungkan URL Apps Script di Pengaturan untuk sinkronisasi Google Sheets."
            )
        }

        val selfieBase64 = if (selfieFilePath.isNotBlank()) {
            ImageUtils.encodeFileToCompactBase64(selfieFilePath)
        } else {
            ""
        }

        val identity = deviceIdentityProvider()
        val action = if (type == AttendanceType.PULANG) "checkout" else "checkin"
        val request = CheckInRequest(
            action = action,
            apiKey = backend.apiSecret,
            id = recordId,
            nip = profile.nip,
            nama = profile.nama,
            jabatan = profile.jabatan,
            divisi = profile.divisi,
            date = dateStr,
            time = timeStr,
            latitude = latitude,
            longitude = longitude,
            distanceMeters = roundedDistance,
            insideRadius = verifiedInside || isDinasLuar,
            attendanceStatus = computedStatus,
            selfieBase64 = selfieBase64,
            note = finalNote,
            deviceId = identity.deviceId,
            deviceInfo = identity.deviceInfo
        )

        val remoteResult = appsScriptClient.submitAttendance(backend.appsScriptUrl, request)
        return remoteResult.fold(
            onSuccess = { resp ->
                if (resp.deviceMismatch) {
                    SubmitResult(
                        record = null,
                        syncedToSheets = false,
                        accepted = false,
                        deviceMismatch = true,
                        message = resp.message ?: "NIP ini sudah terdaftar pada perangkat lain. Hubungi admin untuk reset perangkat."
                    )
                } else if (resp.ok) {
                    val syncedRecord = baseRecord.copy(
                        selfieUrl = resp.record?.selfieUrl.orEmpty(),
                        syncedToSheets = true
                    )
                    preferencesStore.upsertLocalRecord(syncedRecord)
                    SubmitResult(
                        record = syncedRecord,
                        syncedToSheets = true,
                        message = resp.message ?: "Presensi & foto selfie tersinkron ke Google Sheets.",
                        accepted = true
                    )
                } else {
                    SubmitResult(
                        record = null,
                        syncedToSheets = false,
                        message = resp.message ?: "Presensi ditolak oleh server.",
                        accepted = false
                    )
                }
            },
            onFailure = { err ->
                preferencesStore.upsertLocalRecord(baseRecord)
                SubmitResult(
                    record = baseRecord,
                    syncedToSheets = false,
                    message = "Disimpan lokal (offline). ${err.localizedMessage ?: "Gagal terhubung ke Apps Script"}",
                    accepted = true
                )
            }
        )
    }

    suspend fun syncPendingRecords(): Pair<Int, String?> {
        val backend = preferencesStore.backendConfig.first()
        if (!backend.isConfigured) {
            return 0 to "URL Apps Script belum dikonfigurasi."
        }
        val pending = preferencesStore.localRecords.first().filter { !it.syncedToSheets }
        if (pending.isEmpty()) {
            return 0 to null
        }

        val identity = deviceIdentityProvider()
        var syncedCount = 0
        var lastError: String? = null
        for (record in pending) {
            val selfieBase64 = if (record.localSelfiePath.isNotBlank()) {
                ImageUtils.encodeFileToCompactBase64(record.localSelfiePath)
            } else {
                ""
            }
            val action = if (record.type == AttendanceType.PULANG) "checkout" else "checkin"
            val req = CheckInRequest(
                action = action,
                apiKey = backend.apiSecret,
                id = record.id,
                nip = record.nip,
                nama = record.nama,
                jabatan = record.jabatan,
                divisi = record.divisi,
                date = record.date,
                time = record.time,
                latitude = record.latitude,
                longitude = record.longitude,
                distanceMeters = record.distanceMeters,
                insideRadius = record.insideRadius,
                attendanceStatus = record.attendanceStatus,
                selfieBase64 = selfieBase64,
                note = record.note,
                deviceId = identity.deviceId,
                deviceInfo = identity.deviceInfo
            )
            val result = appsScriptClient.submitAttendance(backend.appsScriptUrl, req)
            result.onSuccess { resp ->
                if (resp.deviceMismatch) {
                    throw DeviceMismatchException(
                        resp.message ?: "NIP ini sudah terdaftar pada perangkat lain."
                    )
                }
                if (resp.ok) {
                    syncedCount++
                    preferencesStore.upsertLocalRecord(
                        record.copy(
                            selfieUrl = resp.record?.selfieUrl.orEmpty(),
                            syncedToSheets = true
                        )
                    )
                } else {
                    lastError = resp.message
                }
            }.onFailure { err ->
                lastError = err.localizedMessage
            }
        }
        return syncedCount to lastError
    }

    suspend fun refreshEmployeeHistory(): Result<List<AttendanceRecord>> {
        val backend = preferencesStore.backendConfig.first()
        val profile = preferencesStore.employeeProfile.first()
        if (!backend.isConfigured) {
            return Result.failure(IllegalStateException("URL Apps Script belum dikonfigurasi."))
        }
        val identity = deviceIdentityProvider()
        return appsScriptClient.fetchHistory(
            webAppUrl = backend.appsScriptUrl,
            apiSecret = backend.apiSecret,
            nip = profile.nip,
            deviceId = identity.deviceId,
            deviceInfo = identity.deviceInfo
        )
            .mapCatching { resp ->
                if (resp.deviceMismatch) {
                    throw DeviceMismatchException(
                        resp.message ?: "NIP ini sudah terdaftar pada perangkat lain. Hubungi admin untuk reset perangkat."
                    )
                }
                if (!resp.ok) throw IllegalStateException(resp.message ?: "Gagal memuat riwayat.")
                preferencesStore.mergeRemoteRecords(resp.records)
                resp.records
            }
    }

    suspend fun fetchAdminDashboard(date: String): Result<DashboardResponse> {
        val backend = preferencesStore.backendConfig.first()
        if (!backend.isConfigured) {
            return Result.failure(IllegalStateException("URL Apps Script belum dikonfigurasi."))
        }
        return appsScriptClient.fetchDashboard(backend.appsScriptUrl, backend.apiSecret, date)
            .mapCatching { resp ->
                if (!resp.ok) throw IllegalStateException(resp.message ?: "Gagal memuat dashboard.")
                resp
            }
    }

    private fun isWithinTolerance(
        checkHhmm: String,
        workStartHhmm: String,
        toleranceMinutes: Int
    ): Boolean {
        val checkMins = toMinutesOfDay(checkHhmm)
        val startMins = toMinutesOfDay(workStartHhmm) + toleranceMinutes.coerceAtLeast(0)
        return checkMins <= startMins
    }

    private fun toMinutesOfDay(hhmm: String): Int {
        val clean = TimeFormatUtils.normalizeHhmm(hhmm, "00:00")
        val parts = clean.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }
}
