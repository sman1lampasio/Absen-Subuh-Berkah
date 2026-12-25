package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesStore
import com.example.data.model.AttendanceRecord
import com.example.data.model.BackendConfig
import com.example.data.model.EmployeeProfile
import com.example.data.model.OfficeGeofence
import com.example.data.repository.AttendanceRepository
import com.example.data.repository.DeviceMismatchException
import com.example.util.DeviceIdentity
import com.example.util.DeviceInfoHelper
import com.example.util.HolidayHelper
import com.example.util.HolidayStatus
import com.example.util.LocationHelper
import com.example.util.LocationReading
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed interface ConnectionTestState {
    data object Idle : ConnectionTestState
    data object Testing : ConnectionTestState
    data class Success(val spreadsheetName: String, val message: String) : ConnectionTestState
    data class Error(val message: String) : ConnectionTestState
}

data class HomeGpsState(
    val reading: LocationReading? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val distanceMeters: Double? = null,
    val insideRadius: Boolean = false
)

class AttendanceViewModel(application: Application) : AndroidViewModel(application) {

    val deviceIdentity: DeviceIdentity = DeviceInfoHelper.getDeviceIdentity(application)

    private val repository = AttendanceRepository(
        preferencesStore = PreferencesStore(application),
        deviceIdentityProvider = { deviceIdentity }
    )

    val isLoggedIn: StateFlow<Boolean?> = repository.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val employeeProfile: StateFlow<EmployeeProfile> = repository.employeeProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EmployeeProfile())

    val officeGeofence: StateFlow<OfficeGeofence> = repository.officeGeofence
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OfficeGeofence())

    val backendConfig: StateFlow<BackendConfig> = repository.backendConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BackendConfig())

    val localRecords: StateFlow<List<AttendanceRecord>> = repository.localRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _rawLocation = MutableStateFlow<LocationReading?>(null)
    private val _isLoadingLocation = MutableStateFlow(false)
    private val _locationError = MutableStateFlow<String?>(null)

    val homeGpsState: StateFlow<HomeGpsState> = combine(
        _rawLocation,
        _isLoadingLocation,
        _locationError,
        officeGeofence
    ) { reading, loading, err, geofence ->
        val dist = reading?.let {
            LocationHelper.calculateDistanceMeters(
                it.latitude, it.longitude,
                geofence.latitude, geofence.longitude
            )
        }
        val inside = dist != null && dist <= geofence.radiusMeters
        HomeGpsState(
            reading = reading,
            isLoading = loading,
            errorMessage = err,
            distanceMeters = dist,
            insideRadius = inside
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeGpsState())

    private val _liveClockText = MutableStateFlow("")
    val liveClockText: StateFlow<String> = _liveClockText.asStateFlow()

    private val _todayIsoDate = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    )
    val todayIsoDate: StateFlow<String> = _todayIsoDate.asStateFlow()

    val holidayStatus: StateFlow<HolidayStatus> = combine(
        _todayIsoDate,
        repository.holidays,
        repository.holidaysSynced,
        officeGeofence
    ) { today, hols, synced, geo ->
        HolidayHelper.resolveHolidayStatus(
            dateIso = today,
            syncedHolidays = hols,
            hasSyncedHolidays = synced,
            weekendHolidayEnabled = geo.weekendHolidayEnabled
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HolidayHelper.resolveHolidayStatus(
            dateIso = _todayIsoDate.value,
            syncedHolidays = emptyList(),
            hasSyncedHolidays = false,
            weekendHolidayEnabled = true
        )
    )

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isRefreshingHistory = MutableStateFlow(false)
    val isRefreshingHistory: StateFlow<Boolean> = _isRefreshingHistory.asStateFlow()

    private val _isPullingProfile = MutableStateFlow(false)
    val isPullingProfile: StateFlow<Boolean> = _isPullingProfile.asStateFlow()

    private val _connectionTestState = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)
    val connectionTestState: StateFlow<ConnectionTestState> = _connectionTestState.asStateFlow()

    private val _isLoggingIn = MutableStateFlow(false)
    val isLoggingIn: StateFlow<Boolean> = _isLoggingIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    init {
        startClockTicker()
        autoSyncOfficeConfigOnStart()
    }

    private fun autoSyncOfficeConfigOnStart() {
        viewModelScope.launch {
            val loggedIn = repository.isLoggedIn.first()
            val cfg = repository.backendConfig.first()
            if (loggedIn && cfg.isConfigured) {
                val res = repository.pullOfficeConfigFromSheets()
                res.onFailure { err ->
                    if (err is DeviceMismatchException) {
                        logout(err.message ?: "NIP Anda telah dipindahkan ke perangkat lain.")
                    }
                }
            }
        }
    }

    fun loginWithNip(nipInput: String) {
        val cleanNip = nipInput.trim()
        if (cleanNip.isEmpty()) {
            _loginError.value = "Masukkan NIP pegawai terlebih dahulu."
            return
        }
        viewModelScope.launch {
            _isLoggingIn.value = true
            _loginError.value = null
            val res = repository.loginWithNip(cleanNip)
            _isLoggingIn.value = false
            res.onSuccess { dto ->
                val displayName = dto.employeeNama.ifBlank { cleanNip }
                _feedbackMessage.value = "Selamat datang, $displayName. Perangkat terdaftar: ${deviceIdentity.deviceInfo}."
            }.onFailure { err ->
                _loginError.value = err.localizedMessage ?: "Gagal login menggunakan NIP."
            }
        }
    }

    fun logout(errorBanner: String? = null) {
        viewModelScope.launch {
            repository.logout()
            _loginError.value = errorBanner
            if (errorBanner == null) {
                _feedbackMessage.value = null
            }
        }
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)
            val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            while (isActive) {
                val now = Date()
                val tzShort = resolveIndonesianTzLabel()
                _liveClockText.value = "${timeFormatter.format(now)} $tzShort"
                _todayIsoDate.value = dateFormatter.format(now)
                delay(1000L)
            }
        }
    }

    private fun resolveIndonesianTzLabel(): String {
        val offsetHours = TimeZone.getDefault().rawOffset / (1000 * 60 * 60)
        return when (offsetHours) {
            7 -> "WIB"
            8 -> "WITA"
            9 -> "WIT"
            else -> TimeZone.getDefault().getDisplayName(false, TimeZone.SHORT)
        }
    }

    fun refreshLocation() {
        if (_isLoadingLocation.value) return
        viewModelScope.launch {
            _isLoadingLocation.value = true
            _locationError.value = null
            val result = LocationHelper.fetchCurrentLocation(getApplication())
            result.onSuccess { reading ->
                _rawLocation.value = reading
            }.onFailure { err ->
                _locationError.value = err.localizedMessage ?: "Gagal mengambil lokasi GPS."
            }
            _isLoadingLocation.value = false
        }
    }

    fun submitAttendance(
        type: String,
        selfiePath: String,
        note: String,
        onComplete: (Boolean) -> Unit
    ) {
        val gps = homeGpsState.value
        val reading = gps.reading
        if (reading == null) {
            _feedbackMessage.value = "Lokasi GPS belum tersedia. Silakan perbarui lokasi."
            onComplete(false)
            return
        }
        if (reading.isMocked) {
            _feedbackMessage.value = "Fake GPS terdeteksi. Presensi diblokir."
            onComplete(false)
            return
        }
        val hol = holidayStatus.value
        if (hol.isHoliday) {
            _feedbackMessage.value = "Selamat Berlibur! Hari ini ${hol.holidayName}. Presensi tidak diperlukan."
            onComplete(false)
            return
        }
        val geofence = officeGeofence.value
        if (geofence.isOnLeave) {
            _feedbackMessage.value = "Anda sedang berstatus CUTI. Presensi tidak diperlukan hari ini."
            onComplete(false)
            return
        }
        val maxRadius = geofence.radiusMeters
        if (!geofence.allowAnyLocation && !gps.insideRadius) {
            val d = gps.distanceMeters?.toInt() ?: 0
            _feedbackMessage.value = "Presensi hanya bisa dilakukan di lokasi dashboard ($d m dari titik kantor, maks $maxRadius m)."
            onComplete(false)
            return
        }
        val today = todayIsoDate.value
        val activeNip = employeeProfile.value.nip.trim()
        val existing = localRecords.value.firstOrNull { r ->
            r.date == today &&
                r.type.equals(type, ignoreCase = true) &&
                (activeNip.isBlank() || r.nip.isBlank() || r.nip.trim() == activeNip)
        }
        if (existing != null) {
            val lbl = if (type.equals(com.example.data.model.AttendanceType.PULANG, ignoreCase = true)) "Check-Out Pulang" else "Check-In Masuk"
            _feedbackMessage.value = "Anda sudah melakukan presensi $lbl hari ini (${existing.time.take(5)}). Hanya 1 kali per hari."
            onComplete(false)
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.submitAttendance(
                type = type,
                latitude = reading.latitude,
                longitude = reading.longitude,
                distanceMeters = gps.distanceMeters ?: 0.0,
                insideRadius = gps.insideRadius || geofence.allowAnyLocation,
                selfieFilePath = selfiePath,
                note = note
            )
            _isSubmitting.value = false
            if (result.deviceMismatch) {
                logout(result.message)
                onComplete(false)
                return@launch
            }
            _feedbackMessage.value = result.message
            onComplete(result.accepted)
        }
    }

    fun syncPendingRecords() {
        viewModelScope.launch {
            _isRefreshingHistory.value = true
            try {
                val (count, err) = repository.syncPendingRecords()
                _feedbackMessage.value = when {
                    err != null && count == 0 -> "Sinkronisasi gagal: $err"
                    count > 0 -> "$count data presensi berhasil disinkronkan ke Google Sheets."
                    else -> "Semua data presensi sudah tersinkron."
                }
            } catch (e: DeviceMismatchException) {
                logout(e.message ?: "NIP Anda telah dipindahkan ke perangkat lain.")
            } finally {
                _isRefreshingHistory.value = false
            }
        }
    }

    fun refreshHistory() {
        viewModelScope.launch {
            _isRefreshingHistory.value = true
            try {
                repository.syncPendingRecords()
                val res = repository.refreshEmployeeHistory()
                res.onFailure { err ->
                    if (err is DeviceMismatchException) {
                        logout(err.message ?: "NIP Anda telah dipindahkan ke perangkat lain.")
                    } else {
                        _feedbackMessage.value = err.localizedMessage ?: "Gagal memuat riwayat dari Sheets."
                    }
                }
            } catch (e: DeviceMismatchException) {
                logout(e.message ?: "NIP Anda telah dipindahkan ke perangkat lain.")
            } finally {
                _isRefreshingHistory.value = false
            }
        }
    }

    fun pullOfficeConfigFromSheets() {
        viewModelScope.launch {
            val res = repository.pullOfficeConfigFromSheets()
            res.onFailure { err ->
                if (err is DeviceMismatchException) {
                    logout(err.message ?: "NIP Anda telah dipindahkan ke perangkat lain.")
                    return@launch
                }
            }
            _feedbackMessage.value = res.fold(
                onSuccess = { dto ->
                    val ws = com.example.util.TimeFormatUtils.normalizeHhmm(dto.workStart, "08:00")
                    val we = com.example.util.TimeFormatUtils.normalizeHhmm(dto.workEnd, "16:00")
                    val extra = when {
                        dto.isOnLeave -> " • Status: Sedang Cuti"
                        dto.allowAnyLocation -> " • Status: Dinas Luar (Bebas Lokasi)"
                        else -> ""
                    }
                    "Jadwal & lokasi disinkronkan (${dto.officeName}, $ws–$we)$extra."
                },
                onFailure = { err ->
                    err.localizedMessage ?: "Gagal menarik pengaturan dari Sheets."
                }
            )
        }
    }

    fun pullProfileByNip(nipInput: String) {
        val cleanNip = nipInput.trim()
        if (cleanNip.isEmpty()) {
            _feedbackMessage.value = "Masukkan NIP pegawai terlebih dahulu."
            return
        }
        viewModelScope.launch {
            _isPullingProfile.value = true
            val currentProfile = employeeProfile.value
            if (!backendConfig.value.isConfigured) {
                repository.saveEmployeeProfile(currentProfile.copy(nip = cleanNip))
                _isPullingProfile.value = false
                _feedbackMessage.value = "NIP disimpan. Atur URL Apps Script terlebih dahulu untuk menarik data pegawai."
                return@launch
            }
            val res = repository.pullOfficeConfigFromSheets(cleanNip)
            _isPullingProfile.value = false
            res.onFailure { err ->
                if (err is DeviceMismatchException) {
                    logout(err.message ?: "NIP Anda telah dipindahkan ke perangkat lain.")
                    return@launch
                }
            }
            _feedbackMessage.value = res.fold(
                onSuccess = { dto ->
                    val ws = com.example.util.TimeFormatUtils.normalizeHhmm(dto.workStart, "08:00")
                    val we = com.example.util.TimeFormatUtils.normalizeHhmm(dto.workEnd, "16:00")
                    val extra = when {
                        dto.isOnLeave -> " • Status: Sedang Cuti"
                        dto.allowAnyLocation -> " • Status: Dinas Luar (Bebas Lokasi)"
                        else -> ""
                    }
                    if (dto.employeeFound && dto.employeeNama.isNotBlank()) {
                        "Data ditarik: ${dto.employeeNama} (${dto.officeName}, $ws–$we)$extra."
                    } else {
                        "NIP $cleanNip disimpan. Data belum ada di Dashboard, memakai jadwal umum ($ws–$we)$extra."
                    }
                },
                onFailure = { err ->
                    err.localizedMessage ?: "Gagal menarik data pegawai dari Sheets."
                }
            )
        }
    }

    fun saveEmployeeProfile(profile: EmployeeProfile) {
        viewModelScope.launch {
            repository.saveEmployeeProfile(profile)
            if (backendConfig.value.isConfigured) {
                val res = repository.pullOfficeConfigFromSheets(profile.nip)
                _feedbackMessage.value = res.fold(
                    onSuccess = { dto ->
                        val ws = com.example.util.TimeFormatUtils.normalizeHhmm(dto.workStart, "08:00")
                        val we = com.example.util.TimeFormatUtils.normalizeHhmm(dto.workEnd, "16:00")
                        val extra = when {
                            dto.isOnLeave -> " • Status: Sedang Cuti"
                            dto.allowAnyLocation -> " • Status: Dinas Luar (Bebas Lokasi)"
                            else -> ""
                        }
                        "Profil tersimpan. Lokasi tugas: ${dto.officeName} ($ws–$we)$extra."
                    },
                    onFailure = {
                        "Profil pegawai tersimpan."
                    }
                )
            } else {
                _feedbackMessage.value = "Profil pegawai tersimpan."
            }
        }
    }

    fun saveOfficeGeofence(geofence: OfficeGeofence, pushToSheets: Boolean = false) {
        viewModelScope.launch {
            repository.saveOfficeGeofence(geofence)
            if (pushToSheets && backendConfig.value.isConfigured) {
                val res = repository.pushOfficeConfigToSheets(geofence, employeeProfile.value)
                _feedbackMessage.value = res.fold(
                    onSuccess = { it.message ?: "Geofence & jadwal tersimpan di Sheets." },
                    onFailure = { "Tersimpan lokal. Gagal kirim ke Sheets: ${it.localizedMessage}" }
                )
            } else {
                _feedbackMessage.value = "Titik geofence kantor tersimpan."
            }
        }
    }

    fun saveAndTestBackend(url: String, secret: String) {
        viewModelScope.launch {
            val cleanUrl = url.trim()
            val cleanSecret = secret.trim()
            repository.saveBackendConfig(BackendConfig(cleanUrl, cleanSecret))
            if (!cleanUrl.startsWith("https://")) {
                _connectionTestState.value = ConnectionTestState.Error(
                    "URL harus diawali https:// (URL Web App Apps Script)."
                )
                return@launch
            }
            _connectionTestState.value = ConnectionTestState.Testing
            val res = repository.testConnection(cleanUrl, cleanSecret)
            _connectionTestState.value = res.fold(
                onSuccess = { ping ->
                    if (ping.ok) {
                        ConnectionTestState.Success(
                            spreadsheetName = ping.spreadsheetName ?: "Google Sheets",
                            message = ping.message ?: "Terhubung"
                        )
                    } else {
                        ConnectionTestState.Error(ping.message ?: "Respons server tidak valid.")
                    }
                },
                onFailure = { err ->
                    ConnectionTestState.Error(err.localizedMessage ?: "Gagal menghubungi Apps Script.")
                }
            )
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun resetConnectionTestState() {
        _connectionTestState.value = ConnectionTestState.Idle
    }
}
