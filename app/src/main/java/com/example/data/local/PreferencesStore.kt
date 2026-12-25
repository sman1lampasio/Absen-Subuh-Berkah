package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AttendanceRecord
import com.example.data.model.BackendConfig
import com.example.data.model.EmployeeProfile
import com.example.data.model.HolidayDto
import com.example.data.model.OfficeGeofence
import com.example.util.TimeFormatUtils
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "absenku_prefs")

class PreferencesStore(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val recordListType = Types.newParameterizedType(List::class.java, AttendanceRecord::class.java)
    private val recordListAdapter = moshi.adapter<List<AttendanceRecord>>(recordListType)

    private val holidayListType = Types.newParameterizedType(List::class.java, HolidayDto::class.java)
    private val holidayListAdapter = moshi.adapter<List<HolidayDto>>(holidayListType)

    private object Keys {
        val EMP_NIP = stringPreferencesKey("emp_nip")
        val EMP_NAMA = stringPreferencesKey("emp_nama")
        val EMP_JABATAN = stringPreferencesKey("emp_jabatan")
        val EMP_DIVISI = stringPreferencesKey("emp_divisi")
        val EMP_SHIFT_START = stringPreferencesKey("emp_shift_start")
        val EMP_SHIFT_END = stringPreferencesKey("emp_shift_end")
        val EMP_LATE_TOLERANCE = intPreferencesKey("emp_late_tolerance")
        val EMP_WORK_DAYS = stringPreferencesKey("emp_work_days")

        val OFFICE_NAME = stringPreferencesKey("office_name")
        val OFFICE_LAT = doublePreferencesKey("office_lat")
        val OFFICE_LNG = doublePreferencesKey("office_lng")
        val OFFICE_RADIUS = intPreferencesKey("office_radius")
        val ASSIGNMENT_TYPE = stringPreferencesKey("assignment_type")
        val ASSIGNMENT_NOTE = stringPreferencesKey("assignment_note")
        val ASSIGNMENT_START = stringPreferencesKey("assignment_start")
        val ASSIGNMENT_END = stringPreferencesKey("assignment_end")
        val ALLOW_ANY_LOCATION = booleanPreferencesKey("allow_any_location")
        val IS_ON_LEAVE = booleanPreferencesKey("is_on_leave")

        val APPS_SCRIPT_URL = stringPreferencesKey("apps_script_url")
        val API_SECRET = stringPreferencesKey("api_secret")

        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val DEVICE_BOUND = booleanPreferencesKey("device_bound")
        val DEVICE_INFO = stringPreferencesKey("device_info")
        val DEVICE_BOUND_AT = stringPreferencesKey("device_bound_at")

        val WEEKEND_HOLIDAY_ENABLED = booleanPreferencesKey("weekend_holiday_enabled")
        val HOLIDAYS_SYNCED = booleanPreferencesKey("holidays_synced")
        val HOLIDAYS_JSON = stringPreferencesKey("holidays_json")

        val LOCAL_RECORDS_JSON = stringPreferencesKey("local_records_json")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.IS_LOGGED_IN] ?: false
    }

    val employeeProfile: Flow<EmployeeProfile> = context.dataStore.data.map { prefs ->
        EmployeeProfile(
            nip = prefs[Keys.EMP_NIP] ?: "198501012010011001",
            nama = prefs[Keys.EMP_NAMA] ?: "Pegawai Satpol PP",
            jabatan = prefs[Keys.EMP_JABATAN] ?: "Polisi Pamong Praja Pelaksana",
            divisi = prefs[Keys.EMP_DIVISI] ?: "Satpol PP Prov. Sulteng",
            shiftStart = TimeFormatUtils.normalizeHhmm(prefs[Keys.EMP_SHIFT_START], "08:00"),
            shiftEnd = TimeFormatUtils.normalizeHhmm(prefs[Keys.EMP_SHIFT_END], "16:00"),
            lateToleranceMinutes = prefs[Keys.EMP_LATE_TOLERANCE] ?: 15,
            workDays = prefs[Keys.EMP_WORK_DAYS] ?: "Senin - Jumat"
        )
    }

    val officeGeofence: Flow<OfficeGeofence> = context.dataStore.data.map { prefs ->
        OfficeGeofence(
            officeName = normalizeOfficeName(prefs[Keys.OFFICE_NAME]),
            latitude = prefs[Keys.OFFICE_LAT] ?: -0.897553,
            longitude = prefs[Keys.OFFICE_LNG] ?: 119.878073,
            radiusMeters = prefs[Keys.OFFICE_RADIUS] ?: 100,
            assignmentType = prefs[Keys.ASSIGNMENT_TYPE] ?: "NORMAL",
            assignmentNote = prefs[Keys.ASSIGNMENT_NOTE] ?: "",
            assignmentStart = prefs[Keys.ASSIGNMENT_START] ?: "",
            assignmentEnd = prefs[Keys.ASSIGNMENT_END] ?: "",
            allowAnyLocation = prefs[Keys.ALLOW_ANY_LOCATION] ?: false,
            isOnLeave = prefs[Keys.IS_ON_LEAVE] ?: false,
            deviceBound = prefs[Keys.DEVICE_BOUND] ?: false,
            deviceInfo = prefs[Keys.DEVICE_INFO] ?: "",
            deviceBoundAt = prefs[Keys.DEVICE_BOUND_AT] ?: "",
            weekendHolidayEnabled = prefs[Keys.WEEKEND_HOLIDAY_ENABLED] ?: true
        )
    }

    val holidaysSynced: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.HOLIDAYS_SYNCED] ?: false
    }

    val holidays: Flow<List<HolidayDto>> = context.dataStore.data.map { prefs ->
        val json = prefs[Keys.HOLIDAYS_JSON]
        if (json.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching { holidayListAdapter.fromJson(json) }.getOrNull().orEmpty()
        }
    }

    val backendConfig: Flow<BackendConfig> = context.dataStore.data.map { prefs ->
        BackendConfig(
            appsScriptUrl = prefs[Keys.APPS_SCRIPT_URL] ?: "",
            apiSecret = prefs[Keys.API_SECRET] ?: ""
        )
    }

    val localRecords: Flow<List<AttendanceRecord>> = context.dataStore.data.map { prefs ->
        val json = prefs[Keys.LOCAL_RECORDS_JSON]
        if (json.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching { recordListAdapter.fromJson(json) }.getOrNull().orEmpty()
        }
    }

    suspend fun saveEmployeeProfile(profile: EmployeeProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EMP_NIP] = profile.nip.trim()
            prefs[Keys.EMP_NAMA] = profile.nama.trim()
            prefs[Keys.EMP_JABATAN] = profile.jabatan.trim()
            prefs[Keys.EMP_DIVISI] = profile.divisi.trim()
            prefs[Keys.EMP_SHIFT_START] = TimeFormatUtils.normalizeHhmm(profile.shiftStart, "08:00")
            prefs[Keys.EMP_SHIFT_END] = TimeFormatUtils.normalizeHhmm(profile.shiftEnd, "16:00")
            prefs[Keys.EMP_LATE_TOLERANCE] = profile.lateToleranceMinutes.coerceIn(0, 120)
            prefs[Keys.EMP_WORK_DAYS] = profile.workDays.trim().ifBlank { "Senin - Jumat" }
        }
    }

    suspend fun saveOfficeGeofence(geofence: OfficeGeofence) {
        context.dataStore.edit { prefs ->
            prefs[Keys.OFFICE_NAME] = normalizeOfficeName(geofence.officeName)
            prefs[Keys.OFFICE_LAT] = geofence.latitude
            prefs[Keys.OFFICE_LNG] = geofence.longitude
            prefs[Keys.OFFICE_RADIUS] = geofence.radiusMeters.coerceIn(20, 5000)
            prefs[Keys.ASSIGNMENT_TYPE] = geofence.assignmentType.ifBlank { "NORMAL" }
            prefs[Keys.ASSIGNMENT_NOTE] = geofence.assignmentNote.trim()
            prefs[Keys.ASSIGNMENT_START] = geofence.assignmentStart.trim()
            prefs[Keys.ASSIGNMENT_END] = geofence.assignmentEnd.trim()
            prefs[Keys.ALLOW_ANY_LOCATION] = geofence.allowAnyLocation
            prefs[Keys.IS_ON_LEAVE] = geofence.isOnLeave
            prefs[Keys.DEVICE_BOUND] = geofence.deviceBound
            prefs[Keys.DEVICE_INFO] = geofence.deviceInfo.trim()
            prefs[Keys.DEVICE_BOUND_AT] = geofence.deviceBoundAt.trim()
            prefs[Keys.WEEKEND_HOLIDAY_ENABLED] = geofence.weekendHolidayEnabled
        }
    }

    suspend fun saveHolidays(holidays: List<HolidayDto>, weekendHolidayEnabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WEEKEND_HOLIDAY_ENABLED] = weekendHolidayEnabled
            prefs[Keys.HOLIDAYS_SYNCED] = true
            prefs[Keys.HOLIDAYS_JSON] = holidayListAdapter.toJson(holidays)
        }
    }

    suspend fun saveBackendConfig(config: BackendConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APPS_SCRIPT_URL] = config.appsScriptUrl.trim()
            prefs[Keys.API_SECRET] = config.apiSecret.trim()
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = loggedIn
        }
    }

    suspend fun logoutEmployee() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun upsertLocalRecord(record: AttendanceRecord) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.LOCAL_RECORDS_JSON]
                ?.let { runCatching { recordListAdapter.fromJson(it) }.getOrNull() }
                .orEmpty()
                .toMutableList()
            val idx = current.indexOfFirst { it.id == record.id }
            if (idx >= 0) {
                current[idx] = record
            } else {
                current.add(0, record)
            }
            prefs[Keys.LOCAL_RECORDS_JSON] = recordListAdapter.toJson(current.take(200))
        }
    }

    suspend fun mergeRemoteRecords(remoteRecords: List<AttendanceRecord>) {
        if (remoteRecords.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.LOCAL_RECORDS_JSON]
                ?.let { runCatching { recordListAdapter.fromJson(it) }.getOrNull() }
                .orEmpty()
            val pendingLocal = current.filter { !it.syncedToSheets }
            val merged = (pendingLocal + remoteRecords.map { it.copy(syncedToSheets = true) })
                .distinctBy { it.id }
                .sortedByDescending { "${it.date} ${it.time}" }
            prefs[Keys.LOCAL_RECORDS_JSON] = recordListAdapter.toJson(merged.take(200))
        }
    }

    private fun normalizeOfficeName(raw: String?): String {
        val cleaned = raw?.trim().orEmpty()
        return if (cleaned.isEmpty() || cleaned.equals("Kantor Pusat", ignoreCase = true)) {
            "Kantor Satpol PP Prov. Sulteng"
        } else {
            cleaned.replace(Regex("Kantor\\s+Pusat", RegexOption.IGNORE_CASE), "Kantor Satpol PP Prov. Sulteng")
        }
    }
}
