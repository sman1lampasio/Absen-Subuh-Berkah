package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.BackendConfig
import com.example.data.model.EmployeeProfile
import com.example.data.model.OfficeGeofence
import com.example.ui.HomeGpsState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMedium
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import java.io.File
import java.util.Calendar
import java.util.Locale

@Composable
fun BerandaScreen(
    profile: EmployeeProfile,
    geofence: OfficeGeofence,
    backendConfig: BackendConfig,
    gpsState: HomeGpsState,
    liveClockText: String,
    todayIsoDate: String,
    records: List<AttendanceRecord>,
    isSyncing: Boolean,
    onRefreshGps: () -> Unit,
    onStartSelfieAttendance: (type: String) -> Unit,
    onSyncPending: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        hasLocationPermission = granted
        if (granted) {
            onRefreshGps()
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            onRefreshGps()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val todayCheckIn = remember(records, todayIsoDate) {
        records.firstOrNull { it.date == todayIsoDate && it.type == AttendanceType.MASUK }
    }
    val todayCheckOut = remember(records, todayIsoDate) {
        records.firstOrNull { it.date == todayIsoDate && it.type == AttendanceType.PULANG }
    }
    val latestRecord = remember(records) { records.firstOrNull() }
    val pendingSyncCount = remember(records) {
        records.count { !it.syncedToSheets }
    }
    val currentMonthPrefix = remember(todayIsoDate) { todayIsoDate.take(7) }
    val monthPresentDays = remember(records, currentMonthPrefix) {
        records.filter { it.date.startsWith(currentMonthPrefix) && it.type == AttendanceType.MASUK }
            .map { it.date }
            .distinct()
            .size
    }
    val elapsedWorkDays = remember(todayIsoDate) {
        countElapsedWorkDaysInMonth()
    }
    val disciplinePercent = remember(monthPresentDays, elapsedWorkDays) {
        if (elapsedWorkDays <= 0) 100 else ((monthPresentDays * 100f) / elapsedWorkDays).toInt().coerceIn(0, 100)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxHeight()
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = NavyPrimary,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.85f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SATPOL PP SULTENG",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "B-INTEG",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "#BERANI • BERINTEGRITAS",
                            style = MaterialTheme.typography.labelSmall,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }
                    Surface(
                        color = if (backendConfig.isConfigured) EmeraldContainer else AmberContainer,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (backendConfig.isConfigured) EmeraldVerified.copy(alpha = 0.35f)
                            else AmberWarning.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenSettings)
                            .testTag("sheets_status_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (backendConfig.isConfigured) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                contentDescription = "Status Google Sheets",
                                tint = if (backendConfig.isConfigured) OnEmeraldContainer else OnAmberContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (backendConfig.isConfigured) "Sheets Aktif" else "Setup Sheets",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (backendConfig.isConfigured) OnEmeraldContainer else OnAmberContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Employee Profile Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val latestSelfie = todayCheckIn?.localSelfiePath?.takeIf { File(it).exists() }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(NavyPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (latestSelfie != null) {
                                AsyncImage(
                                    model = Uri.fromFile(File(latestSelfie)),
                                    contentDescription = "Foto profil pegawai",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = profile.nama.take(2).uppercase(Locale.getDefault()),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.nama,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Terverifikasi",
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "NIP. ${profile.nip}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${profile.jabatan.uppercase(Locale.getDefault())} • ${profile.divisi}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Ubah profil",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Hero Navy Attendance Card (Inspired by Reference Screenshot)
            item {
                HeroAttendanceCard(
                    profile = profile,
                    geofence = geofence,
                    gpsState = gpsState,
                    hasLocationPermission = hasLocationPermission,
                    liveClockText = liveClockText,
                    todayCheckIn = todayCheckIn,
                    todayCheckOut = todayCheckOut,
                    disciplinePercent = disciplinePercent,
                    monthPresentDays = monthPresentDays,
                    elapsedWorkDays = elapsedWorkDays,
                    onRequestPermissionOrRefreshGps = {
                        if (hasLocationPermission) {
                            onRefreshGps()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                )
            }

            // Primary Selfie & GPS Check-In / Check-Out CTA
            item {
                val primaryType = if (todayCheckIn == null) AttendanceType.MASUK else AttendanceType.PULANG
                val hasValidGps = gpsState.reading != null && !gpsState.reading.isMocked
                val canAttendNow = hasLocationPermission && hasValidGps && gpsState.insideRadius
                val primaryLabel = when {
                    !hasLocationPermission -> "Aktifkan Izin Lokasi untuk Presensi"
                    gpsState.reading == null -> "Menunggu Sinyal GPS..."
                    gpsState.reading.isMocked -> "Fake GPS Terdeteksi (Dikunci)"
                    !gpsState.insideRadius -> "Di Luar Lokasi (${gpsState.distanceMeters?.toInt() ?: 0}m / maks ${geofence.radiusMeters}m)"
                    todayCheckIn == null -> "Check-In Masuk (Selfie & GPS)"
                    todayCheckOut == null -> "Check-Out Pulang (Selfie & GPS)"
                    else -> "Presensi Ulang (Selfie & GPS)"
                }
                val primaryColor = when {
                    !hasLocationPermission -> NavyPrimary
                    !canAttendNow -> CrimsonError
                    todayCheckIn == null -> NavyPrimary
                    else -> EmeraldVerified
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (!hasLocationPermission) {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            } else if (gpsState.reading == null) {
                                onRefreshGps()
                            } else {
                                onStartSelfieAttendance(primaryType)
                            }
                        },
                        enabled = !hasLocationPermission || gpsState.reading == null || canAttendNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("primary_attendance_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryColor,
                            contentColor = Color.White,
                            disabledContainerColor = CrimsonError.copy(alpha = 0.14f),
                            disabledContentColor = CrimsonError
                        )
                    ) {
                        Icon(
                            imageVector = when {
                                !hasLocationPermission -> Icons.Default.MyLocation
                                !canAttendNow -> Icons.Default.Lock
                                primaryType == AttendanceType.MASUK -> Icons.Default.CameraAlt
                                else -> Icons.Default.Logout
                            },
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = primaryLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (hasLocationPermission && !canAttendNow && gpsState.reading != null) {
                        Text(
                            text = "Presensi hanya dapat dilakukan di dalam radius ${geofence.radiusMeters}m dari lokasi yang ditentukan di Dashboard Admin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonError,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    if (todayCheckIn != null && todayCheckOut == null) {
                        OutlinedButton(
                            onClick = { onStartSelfieAttendance(AttendanceType.MASUK) },
                            enabled = canAttendNow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("secondary_checkin_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Check-In Tambahan / Dinas", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Pending Sync Banner (if any offline records)
            if (pendingSyncCount > 0) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = GoldAccent.copy(alpha = 0.16f)
                        ),
                        border = BorderStroke(1.dp, GoldAccent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = null,
                                tint = NavyPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$pendingSyncCount presensi belum terkirim ke Sheets",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (backendConfig.isConfigured) {
                                        "Ketuk Sinkronkan untuk mengunggah ke Google Sheets."
                                    } else {
                                        "Atur URL Apps Script di Pengaturan agar tersinkron."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = {
                                    if (backendConfig.isConfigured) onSyncPending() else onOpenSettings()
                                },
                                enabled = !isSyncing,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                modifier = Modifier.testTag("sync_pending_button")
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                } else {
                                    Text(
                                        text = if (backendConfig.isConfigured) "Sinkron" else "Setup",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Activity / Device Readiness Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            onClick = if (latestRecord != null) onOpenHistory else onOpenSettings
                        )
                        .testTag("bottom_activity_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = NavyPrimary.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (latestRecord != null) Icons.Default.History else Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            if (latestRecord != null) {
                                Text(
                                    text = "Aktivitas Terakhir • ${latestRecord.type}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                val statusText = when (latestRecord.attendanceStatus) {
                                    AttendanceStatus.TEPAT_WAKTU -> "Tepat Waktu"
                                    AttendanceStatus.TERLAMBAT -> "Terlambat"
                                    else -> latestRecord.attendanceStatus
                                }
                                Text(
                                    text = "${latestRecord.date} ${latestRecord.time.take(5)} • $statusText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = "Presensi Pegawai Satpol PP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (backendConfig.isConfigured) {
                                        "Terhubung ke Google Sheets • Ketuk untuk lihat riwayat"
                                    } else {
                                        "Ketuk untuk atur URL Apps Script & profil pegawai"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun HeroAttendanceCard(
    profile: EmployeeProfile,
    geofence: OfficeGeofence,
    gpsState: HomeGpsState,
    hasLocationPermission: Boolean,
    liveClockText: String,
    todayCheckIn: AttendanceRecord?,
    todayCheckOut: AttendanceRecord?,
    disciplinePercent: Int,
    monthPresentDays: Int,
    elapsedWorkDays: Int,
    onRequestPermissionOrRefreshGps: () -> Unit
) {
    val cardShape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(NavyMedium, NavyPrimary, NavyDeep)
                )
            )
    ) {
        // Subtle geometric diamond lattice background matching reference screenshot
        Canvas(modifier = Modifier.matchParentSize()) {
            val step = 76.dp.toPx()
            val strokeColor = Color.White.copy(alpha = 0.045f)
            var y = -step
            while (y < size.height + step) {
                var x = -step
                while (x < size.width + step) {
                    val path = Path().apply {
                        moveTo(x + step / 2f, y)
                        lineTo(x + step, y + step / 2f)
                        lineTo(x + step / 2f, y + step)
                        lineTo(x, y + step / 2f)
                        close()
                    }
                    drawPath(path = path, color = strokeColor, style = Stroke(width = 1.5f))
                    x += step
                }
                y += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Status Pill & Live Clock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldVerified)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "NORMAL",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = liveClockText,
                    fontFamily = JetBrainsMonoFamily,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            // Shift info (read-only from Dashboard Admin)
            Column {
                Text(
                    text = "${profile.shiftStart} – ${profile.shiftEnd}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "#BERANI • BERINTEGRITAS",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            // Geofence Status Inner Box
            Surface(
                color = Color.White.copy(alpha = 0.11f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onRequestPermissionOrRefreshGps)
                    .testTag("geofence_status_card")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = geofence.officeName.uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Titik geofence presensi (Radius ${geofence.radiusMeters}m)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        GpsStatusInlineText(
                            gpsState = gpsState,
                            hasLocationPermission = hasLocationPermission
                        )
                    }
                    IconButton(
                        onClick = onRequestPermissionOrRefreshGps,
                        modifier = Modifier.testTag("refresh_gps_icon_button")
                    ) {
                        if (gpsState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = GoldAccent
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Perbarui GPS",
                                tint = GoldAccent
                            )
                        }
                    }
                }
            }

            // Center Circular Attendance Ring (Gold Accent)
            val animatedSweep by animateFloatAsState(
                targetValue = (disciplinePercent.coerceIn(0, 100) / 100f) * 360f,
                animationSpec = tween(durationMillis = 600),
                label = "attendanceRingSweep"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 8.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                        drawArc(
                            color = Color.White.copy(alpha = 0.16f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        if (animatedSweep > 0f) {
                            drawArc(
                                color = GoldAccent,
                                startAngle = -90f,
                                sweepAngle = animatedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        } else {
                            drawCircle(
                                color = GoldAccent.copy(alpha = 0.9f),
                                radius = strokeWidth / 2f,
                                center = Offset(size.width / 2f, strokeWidth / 2f)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "KEHADIRAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$disciplinePercent%",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "HARI KERJA",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            // Daily completeness line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (todayCheckIn != null && todayCheckOut != null) {
                        Icons.Default.Lock
                    } else {
                        Icons.Default.AccessTime
                    },
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        todayCheckIn != null && todayCheckOut != null -> "Presensi hari ini sudah lengkap"
                        todayCheckIn != null -> "Sudah check-in • Menunggu check-out pulang"
                        else -> "Belum check-in hari ini"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium
                )
            }

            // 3-Column Check-In / Check-Out / GPS Strip
            Surface(
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HeroTimeSlot(
                        title = "Masuk Kerja",
                        time = todayCheckIn?.time?.take(5) ?: "--:--",
                        badgeText = when {
                            todayCheckIn == null -> "Buka ${profile.shiftStart}"
                            todayCheckIn.attendanceStatus == "TERLAMBAT" -> "Terlambat"
                            else -> "Terverifikasi"
                        },
                        verified = todayCheckIn != null,
                        warning = todayCheckIn?.attendanceStatus == "TERLAMBAT",
                        modifier = Modifier.weight(1f)
                    )
                    HeroTimeSlot(
                        title = "Pulang Kerja",
                        time = todayCheckOut?.time?.take(5) ?: "--:--",
                        badgeText = if (todayCheckOut != null) "Terverifikasi" else "Buka ${profile.shiftEnd}",
                        verified = todayCheckOut != null,
                        warning = false,
                        modifier = Modifier.weight(1f)
                    )
                    HeroTimeSlot(
                        title = "Verifikasi GPS",
                        time = gpsState.distanceMeters?.let { "${it.toInt()}m" } ?: "--",
                        badgeText = when {
                            gpsState.reading == null -> "Menunggu"
                            gpsState.reading.isMocked -> "Fake GPS"
                            gpsState.insideRadius -> "Dalam Radius"
                            else -> "Luar Radius"
                        },
                        verified = gpsState.reading != null && gpsState.insideRadius && !gpsState.reading.isMocked,
                        warning = gpsState.reading != null && (!gpsState.insideRadius || gpsState.reading.isMocked),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

            // Footer discipline line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tingkat Disiplin Bulan Ini",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = "$disciplinePercent% ($monthPresentDays/$elapsedWorkDays Hari Kerja)",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun GpsStatusInlineText(
    gpsState: HomeGpsState,
    hasLocationPermission: Boolean
) {
    val (dotColor, label) = when {
        !hasLocationPermission -> AmberWarning to "Izin GPS diperlukan • Ketuk untuk aktifkan"
        gpsState.isLoading -> GoldAccent to "Memindai satelit GPS..."
        gpsState.errorMessage != null -> AmberWarning to gpsState.errorMessage
        gpsState.reading == null -> GoldAccent to "Ketuk untuk perbarui koordinat GPS"
        gpsState.reading.isMocked -> CrimsonError to "Lokasi Palsu (Fake GPS) terdeteksi"
        gpsState.insideRadius ->
            EmeraldVerified to "Dalam Radius (${gpsState.distanceMeters?.toInt() ?: 0}m) • GPS Terverifikasi"
        else ->
            CrimsonError to "Luar Lokasi (${gpsState.distanceMeters?.toInt() ?: 0}m) • Presensi Dikunci"
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (dotColor == EmeraldVerified) Color(0xFF6EE7B7) else GoldAccent,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HeroTimeSlot(
    title: String,
    time: String,
    badgeText: String,
    verified: Boolean,
    warning: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    when {
                        warning -> AmberWarning
                        verified -> EmeraldVerified
                        else -> Color.White.copy(alpha = 0.16f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    warning -> Icons.Default.Warning
                    verified -> Icons.Default.CheckCircle
                    else -> Icons.Default.Schedule
                },
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f),
            maxLines = 1
        )
        Text(
            text = time,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color.White
        )
        Surface(
            color = when {
                warning -> AmberWarning.copy(alpha = 0.28f)
                verified -> EmeraldVerified.copy(alpha = 0.28f)
                else -> Color.White.copy(alpha = 0.14f)
            },
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun countElapsedWorkDaysInMonth(): Int {
    val cal = Calendar.getInstance()
    val todayDay = cal.get(Calendar.DAY_OF_MONTH)
    var workDays = 0
    for (day in 1..todayDay) {
        cal.set(Calendar.DAY_OF_MONTH, day)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY) {
            workDays++
        }
    }
    return workDays.coerceAtLeast(1)
}
