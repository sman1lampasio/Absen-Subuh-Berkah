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
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.BackendConfig
import com.example.data.model.EmployeeProfile
import com.example.data.model.OfficeGeofence
import com.example.ui.HomeGpsState
import com.example.util.HolidayStatus
import com.example.util.TimeFormatUtils
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMedium
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnGoldContainer
import java.io.File
import java.text.SimpleDateFormat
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
    holidayStatus: HolidayStatus = HolidayStatus(),
    records: List<AttendanceRecord>,
    isSyncing: Boolean,
    deviceInfoText: String = "",
    onRefreshGps: () -> Unit,
    onStartSelfieAttendance: (type: String) -> Unit,
    onSyncPending: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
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
    val elapsedDays = remember(todayIsoDate) { countElapsedWeekdaysInMonth() }
    val presencePercent = remember(monthPresentDays, elapsedDays) {
        if (elapsedDays <= 0) 100 else ((monthPresentDays * 100f) / elapsedDays).toInt().coerceIn(0, 100)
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
            // 1. Top Brand Bar
            item {
                BrandTopBar(
                    isSheetsConfigured = backendConfig.isConfigured,
                    onOpenSettings = onOpenSettings,
                    onRequestLogout = { showLogoutDialog = true }
                )
            }

            // 2. Employee Profile Card (clean, familiar position at top)
            item {
                EmployeeProfileCard(
                    profile = profile,
                    selfiePath = todayCheckIn?.localSelfiePath,
                    deviceInfoText = deviceInfoText,
                    onOpenSettings = onOpenSettings
                )
            }

            // 3. Refined Deep Royal Navy Hero Attendance Card (familiar balance + distinct arc gauge)
            item {
                RefinedHeroAttendanceCard(
                    profile = profile,
                    geofence = geofence,
                    gpsState = gpsState,
                    hasLocationPermission = hasLocationPermission,
                    liveClockText = liveClockText,
                    todayIsoDate = todayIsoDate,
                    holidayStatus = holidayStatus,
                    todayCheckIn = todayCheckIn,
                    todayCheckOut = todayCheckOut,
                    presencePercent = presencePercent,
                    monthPresentDays = monthPresentDays,
                    elapsedDays = elapsedDays,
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

            // 4. Primary Selfie & GPS Attendance Button
            item {
                PrimaryAttendanceControls(
                    geofence = geofence,
                    holidayStatus = holidayStatus,
                    gpsState = gpsState,
                    hasLocationPermission = hasLocationPermission,
                    hasCheckIn = todayCheckIn != null,
                    hasCheckOut = todayCheckOut != null,
                    onRequestPermission = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onRefreshGps = onRefreshGps,
                    onStartSelfieAttendance = onStartSelfieAttendance
                )
            }

            // 5. Pending Sync Banner (conditional)
            if (pendingSyncCount > 0) {
                item {
                    PendingSyncBanner(
                        pendingCount = pendingSyncCount,
                        isConfigured = backendConfig.isConfigured,
                        isSyncing = isSyncing,
                        onSyncOrSetup = {
                            if (backendConfig.isConfigured) onSyncPending() else onOpenSettings()
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Akun?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Sesi login NIP ${profile.nip} akan ditutup dan kembali ke halaman login. Perangkat ini tetap terikat dengan NIP Anda sampai direset oleh Admin di Dashboard."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun BrandTopBar(
    isSheetsConfigured: Boolean,
    onOpenSettings: () -> Unit,
    onRequestLogout: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(13.dp),
            border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.9f)),
            modifier = Modifier.size(44.dp)
        ) {
            Box(
                modifier = Modifier.padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_satpolpp_logo),
                    contentDescription = "Lambang Satpol PP",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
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
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.ExtraBold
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
            color = if (isSheetsConfigured) EmeraldContainer else AmberContainer,
            shape = RoundedCornerShape(50),
            border = BorderStroke(
                1.dp,
                if (isSheetsConfigured) EmeraldVerified.copy(alpha = 0.35f)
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
                    imageVector = if (isSheetsConfigured) Icons.Default.CloudDone else Icons.Default.CloudOff,
                    contentDescription = "Status Google Sheets",
                    tint = if (isSheetsConfigured) OnEmeraldContainer else OnAmberContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isSheetsConfigured) "Sheets" else "Setup",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSheetsConfigured) OnEmeraldContainer else OnAmberContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
            onClick = onRequestLogout,
            modifier = Modifier.testTag("logout_button")
        ) {
            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = "Keluar akun",
                tint = CrimsonError
            )
        }
    }
}

@Composable
private fun EmployeeProfileCard(
    profile: EmployeeProfile,
    selfiePath: String?,
    deviceInfoText: String,
    onOpenSettings: () -> Unit
) {
    val validSelfie = selfiePath?.takeIf { File(it).exists() }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(NavyContainer),
                contentAlignment = Alignment.Center
            ) {
                if (validSelfie != null) {
                    AsyncImage(
                        model = Uri.fromFile(File(validSelfie)),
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
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = "NIP. ${profile.nip}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${profile.jabatan.uppercase(Locale.getDefault())} • ${profile.divisi}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (deviceInfoText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Smartphone,
                            contentDescription = "Perangkat terdaftar",
                            tint = NavyPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = deviceInfoText,
                            style = MaterialTheme.typography.labelSmall,
                            color = NavyPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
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

@Composable
private fun RefinedHeroAttendanceCard(
    profile: EmployeeProfile,
    geofence: OfficeGeofence,
    gpsState: HomeGpsState,
    hasLocationPermission: Boolean,
    liveClockText: String,
    todayIsoDate: String,
    holidayStatus: HolidayStatus,
    todayCheckIn: AttendanceRecord?,
    todayCheckOut: AttendanceRecord?,
    presencePercent: Int,
    monthPresentDays: Int,
    elapsedDays: Int,
    onRequestPermissionOrRefreshGps: () -> Unit
) {
    val cardShape = RoundedCornerShape(22.dp)
    val dateLabel = remember(todayIsoDate) { formatShortDateId(todayIsoDate) }
    val (statusDot, statusText) = when {
        holidayStatus.isHoliday -> GoldAccent to "SELAMAT BERLIBUR"
        geofence.isOnLeave -> AmberWarning to "CUTI"
        geofence.allowAnyLocation -> EmeraldVerified to "DINAS LUAR"
        todayCheckIn != null && todayCheckOut != null -> EmeraldVerified to "SELESAI"
        todayCheckIn != null -> GoldAccent to "BERTUGAS"
        else -> Color(0xFF34D399) to "SIAP DINAS"
    }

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
        // Subtle clean ambient glow accent (refined, no busy diamond grid)
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldAccent.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.10f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.88f, size.height * 0.10f),
                radius = size.width * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3B82F6).copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.82f),
                    radius = size.width * 0.6f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.82f),
                radius = size.width * 0.6f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Status Pill & Live Clock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusDot)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = statusText,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Text(
                    text = liveClockText,
                    fontFamily = JetBrainsMonoFamily,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                )
            }

            // Shift Hours + Motto + Date Pill
            val shiftStartClean = remember(profile.shiftStart) { TimeFormatUtils.normalizeHhmm(profile.shiftStart, "08:00") }
            val shiftEndClean = remember(profile.shiftEnd) { TimeFormatUtils.normalizeHhmm(profile.shiftEnd, "16:00") }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = GoldAccent.copy(alpha = 0.92f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$shiftStartClean – $shiftEndClean",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "WITA",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.68f),
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "#BERANI • BERINTEGRITAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.11f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.92f),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Geofence Status Inner Box
            Surface(
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onRequestPermissionOrRefreshGps)
                    .testTag("geofence_status_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(11.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val assignmentPeriod = listOf(geofence.assignmentStart, geofence.assignmentEnd)
                            .filter { it.isNotBlank() }
                            .joinToString(" s/d ")
                        Text(
                            text = when {
                                holidayStatus.isHoliday -> "SELAMAT BERLIBUR"
                                geofence.isOnLeave -> "SEDANG CUTI"
                                geofence.allowAnyLocation -> "DINAS LUAR • BEBAS LOKASI"
                                else -> geofence.officeName.uppercase(Locale.getDefault())
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                holidayStatus.isHoliday -> holidayStatus.holidayName.ifBlank { "Hari Libur" } + " • Presensi tidak diperlukan"
                                geofence.isOnLeave -> listOf(assignmentPeriod, geofence.assignmentNote)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • ")
                                    .ifBlank { "Izin cuti aktif • Presensi tidak diperlukan" }
                                geofence.allowAnyLocation -> listOf(
                                    assignmentPeriod.takeIf { it.isNotBlank() },
                                    geofence.assignmentNote.takeIf { it.isNotBlank() } ?: "Presensi diizinkan di lokasi manapun"
                                ).filterNotNull().joinToString(" • ")
                                else -> "Radius presensi ${geofence.radiusMeters}m dari lokasi kantor"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            fontWeight = FontWeight.Normal,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        GpsStatusInlineText(
                            geofence = geofence,
                            holidayStatus = holidayStatus,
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

            // Center Open Arc Gauge (240° dial — refined & balanced, subtly distinct from closed ring)
            val animatedSweep by animateFloatAsState(
                targetValue = (presencePercent.coerceIn(0, 100) / 100f) * 240f,
                animationSpec = tween(durationMillis = 600),
                label = "attendanceArcSweep"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 152.dp, height = 122.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 9.dp.toPx()
                        val diameter = size.minDimension - strokeWidth + 14.dp.toPx()
                        val clampedDiameter = diameter.coerceAtMost(size.width - strokeWidth)
                        val left = (size.width - clampedDiameter) / 2f
                        val top = (size.height - clampedDiameter) / 2f + 8.dp.toPx()
                        // Base 240° track
                        drawArc(
                            color = Color.White.copy(alpha = 0.16f),
                            startAngle = 150f,
                            sweepAngle = 240f,
                            useCenter = false,
                            topLeft = Offset(left, top),
                            size = Size(clampedDiameter, clampedDiameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        // Active progress arc
                        if (animatedSweep > 0f) {
                            drawArc(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF34D399), GoldAccent)
                                ),
                                startAngle = 150f,
                                sweepAngle = animatedSweep,
                                useCenter = false,
                                topLeft = Offset(left, top),
                                size = Size(clampedDiameter, clampedDiameter),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        } else {
                            // Subtle start marker dot
                            val startAngleRad = Math.toRadians(150.0)
                            val radius = clampedDiameter / 2f
                            val cx = left + radius
                            val cy = top + radius
                            drawCircle(
                                color = GoldAccent,
                                radius = strokeWidth / 2f,
                                center = Offset(
                                    cx + (radius * kotlin.math.cos(startAngleRad)).toFloat(),
                                    cy + (radius * kotlin.math.sin(startAngleRad)).toFloat()
                                )
                            )
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text(
                            text = "KEHADIRAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$presencePercent%",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 32.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "BULAN INI",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.80f),
                            fontSize = 10.sp,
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
                        Icons.Default.CheckCircle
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
                        holidayStatus.isHoliday -> "Selamat Berlibur • ${holidayStatus.holidayName}"
                        todayCheckIn != null && todayCheckOut != null -> "Presensi hari ini sudah lengkap"
                        todayCheckIn != null -> "Sudah check-in • Menunggu check-out pulang"
                        else -> "Belum check-in hari ini"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (holidayStatus.isHoliday) GoldAccent else Color.White.copy(alpha = 0.9f),
                    fontWeight = if (holidayStatus.isHoliday) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3-Column Check-In / Check-Out / GPS Strip
            Surface(
                color = Color.White.copy(alpha = 0.09f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HeroTimeSlot(
                        title = "Masuk Kerja",
                        time = todayCheckIn?.time?.take(5) ?: "--:--",
                        badgeText = when {
                            todayCheckIn == null -> "Buka ${TimeFormatUtils.normalizeHhmm(profile.shiftStart, "08:00")}"
                            todayCheckIn.attendanceStatus == AttendanceStatus.TERLAMBAT -> "Terlambat"
                            todayCheckIn.attendanceStatus == AttendanceStatus.DINAS_LUAR -> "Dinas Luar"
                            else -> "Terverifikasi"
                        },
                        verified = todayCheckIn != null,
                        warning = todayCheckIn?.attendanceStatus == AttendanceStatus.TERLAMBAT,
                        modifier = Modifier.weight(1f)
                    )
                    HeroTimeSlot(
                        title = "Pulang Kerja",
                        time = todayCheckOut?.time?.take(5) ?: "--:--",
                        badgeText = if (todayCheckOut != null) "Terverifikasi" else "Buka ${TimeFormatUtils.normalizeHhmm(profile.shiftEnd, "16:00")}",
                        verified = todayCheckOut != null,
                        warning = false,
                        modifier = Modifier.weight(1f)
                    )
                    HeroTimeSlot(
                        title = "Jarak GPS",
                        time = gpsState.distanceMeters?.let { "${it.toInt()}m" } ?: "--",
                        badgeText = when {
                            holidayStatus.isHoliday -> "Libur"
                            geofence.isOnLeave -> "Cuti"
                            gpsState.reading == null -> "Menunggu"
                            gpsState.reading.isMocked -> "Fake GPS"
                            geofence.allowAnyLocation -> "Bebas Lokasi"
                            gpsState.insideRadius -> "Dalam Area"
                            else -> "Luar Area"
                        },
                        verified = !holidayStatus.isHoliday && !geofence.isOnLeave && gpsState.reading != null && (gpsState.insideRadius || geofence.allowAnyLocation) && !gpsState.reading.isMocked,
                        warning = !holidayStatus.isHoliday && !geofence.isOnLeave && gpsState.reading != null && ((!gpsState.insideRadius && !geofence.allowAnyLocation) || gpsState.reading.isMocked),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rekap Kehadiran Bulan Ini",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = "$presencePercent% ($monthPresentDays/$elapsedDays hari)",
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
    geofence: OfficeGeofence,
    holidayStatus: HolidayStatus,
    gpsState: HomeGpsState,
    hasLocationPermission: Boolean
) {
    val (dotColor, label) = when {
        holidayStatus.isHoliday -> GoldAccent to "Selamat Berlibur • ${holidayStatus.holidayName}"
        geofence.isOnLeave -> AmberWarning to "Status CUTI aktif • Presensi tidak diperlukan"
        !hasLocationPermission -> AmberWarning to "Izin GPS diperlukan • Ketuk untuk aktifkan"
        gpsState.isLoading -> GoldAccent to "Memindai satelit GPS..."
        gpsState.errorMessage != null -> AmberWarning to gpsState.errorMessage
        gpsState.reading == null -> GoldAccent to "Ketuk untuk perbarui koordinat GPS"
        gpsState.reading.isMocked -> CrimsonError to "Fake GPS terdeteksi • Presensi dikunci"
        geofence.allowAnyLocation ->
            EmeraldVerified to "Dinas Luar • Bebas Lokasi (${gpsState.distanceMeters?.toInt() ?: 0}m dari kantor)"
        gpsState.insideRadius ->
            EmeraldVerified to "Dalam Radius (${gpsState.distanceMeters?.toInt() ?: 0}m) • Terverifikasi"
        else ->
            CrimsonError to "Luar Lokasi (${gpsState.distanceMeters?.toInt() ?: 0}m) • Dikunci"
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = when (dotColor) {
                EmeraldVerified -> Color(0xFF6EE7B7)
                CrimsonError -> Color(0xFFFCA5A5)
                else -> GoldAccent
            },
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
        modifier = modifier.padding(horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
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
                modifier = Modifier.size(15.dp)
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
            fontSize = 14.sp,
            color = Color.White
        )
        Surface(
            color = when {
                warning -> AmberWarning.copy(alpha = 0.30f)
                verified -> EmeraldVerified.copy(alpha = 0.30f)
                else -> Color.White.copy(alpha = 0.14f)
            },
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PrimaryAttendanceControls(
    geofence: OfficeGeofence,
    holidayStatus: HolidayStatus,
    gpsState: HomeGpsState,
    hasLocationPermission: Boolean,
    hasCheckIn: Boolean,
    hasCheckOut: Boolean,
    onRequestPermission: () -> Unit,
    onRefreshGps: () -> Unit,
    onStartSelfieAttendance: (type: String) -> Unit
) {
    val primaryType = if (!hasCheckIn) AttendanceType.MASUK else AttendanceType.PULANG
    val isHoliday = holidayStatus.isHoliday
    val isCuti = geofence.isOnLeave
    val isDayCompleted = hasCheckIn && hasCheckOut
    val isDinasLuar = geofence.allowAnyLocation
    val hasValidGps = gpsState.reading != null && !gpsState.reading.isMocked
    val canAttendNow = !isHoliday && !isCuti && !isDayCompleted && hasLocationPermission && hasValidGps && (gpsState.insideRadius || isDinasLuar)

    val primaryLabel = when {
        isHoliday -> "Selamat Berlibur (Tidak Perlu Absen)"
        isCuti -> "Sedang Cuti (Tidak Perlu Absen)"
        isDayCompleted -> "Presensi Hari Ini Selesai"
        !hasLocationPermission -> "Aktifkan Izin Lokasi untuk Presensi"
        gpsState.reading == null -> "Menunggu Sinyal GPS..."
        gpsState.reading.isMocked -> "Fake GPS Terdeteksi (Dikunci)"
        !isDinasLuar && !gpsState.insideRadius -> "Di Luar Lokasi (${gpsState.distanceMeters?.toInt() ?: 0}m / maks ${geofence.radiusMeters}m)"
        !hasCheckIn && isDinasLuar -> "Check-In Masuk (Dinas Luar)"
        !hasCheckOut && isDinasLuar -> "Check-Out Pulang (Dinas Luar)"
        !hasCheckIn -> "Check-In Masuk (Selfie & GPS)"
        else -> "Check-Out Pulang (Selfie & GPS)"
    }
    val primaryColor = when {
        isHoliday -> GoldAccent
        isCuti -> AmberWarning
        isDayCompleted -> EmeraldVerified
        !hasLocationPermission -> NavyPrimary
        !canAttendNow -> CrimsonError
        !hasCheckIn -> NavyPrimary
        else -> EmeraldVerified
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                when {
                    isHoliday || isCuti || isDayCompleted -> Unit
                    !hasLocationPermission -> onRequestPermission()
                    gpsState.reading == null -> onRefreshGps()
                    else -> onStartSelfieAttendance(primaryType)
                }
            },
            enabled = !isHoliday && !isCuti && !isDayCompleted && (!hasLocationPermission || gpsState.reading == null || canAttendNow),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("primary_attendance_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor,
                contentColor = Color.White,
                disabledContainerColor = when {
                    isHoliday -> GoldContainer
                    isCuti -> AmberContainer
                    isDayCompleted -> EmeraldContainer
                    else -> CrimsonContainer
                },
                disabledContentColor = when {
                    isHoliday -> OnGoldContainer
                    isCuti -> OnAmberContainer
                    isDayCompleted -> OnEmeraldContainer
                    else -> OnCrimsonContainer
                }
            )
        ) {
            Icon(
                imageVector = when {
                    isHoliday -> Icons.Default.Verified
                    isCuti -> Icons.Default.Schedule
                    isDayCompleted -> Icons.Default.CheckCircle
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

        if (isHoliday) {
            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("holiday_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Selamat Berlibur",
                        tint = OnGoldContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Selamat Berlibur!",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnGoldContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${holidayStatus.holidayName.ifBlank { "Hari Libur" }}. Presensi tidak diperlukan hari ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGoldContainer.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        } else if (isCuti) {
            val period = listOf(geofence.assignmentStart, geofence.assignmentEnd)
                .filter { it.isNotBlank() }
                .joinToString(" s/d ")
            Surface(
                color = AmberContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = OnAmberContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Anda tercatat sedang CUTI" + (if (period.isNotBlank()) " ($period)" else "") +
                            (if (geofence.assignmentNote.isNotBlank()) " • ${geofence.assignmentNote}" else "") +
                            ". Presensi dinonaktifkan sementara.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnAmberContainer
                    )
                }
            }
        } else if (isDayCompleted) {
            Surface(
                color = EmeraldContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = OnEmeraldContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Presensi Masuk dan Pulang hari ini sudah tercatat (maks. 1 kali per hari).",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnEmeraldContainer
                    )
                }
            }
        } else if (hasLocationPermission && !canAttendNow && gpsState.reading != null) {
            Surface(
                color = CrimsonContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = OnCrimsonContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Presensi hanya dapat dilakukan di dalam radius ${geofence.radiusMeters}m dari lokasi yang ditentukan di Dashboard Admin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnCrimsonContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun PendingSyncBanner(
    pendingCount: Int,
    isConfigured: Boolean,
    isSyncing: Boolean,
    onSyncOrSetup: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GoldContainer),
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
                tint = OnGoldContainer
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$pendingCount presensi belum terkirim ke Sheets",
                    style = MaterialTheme.typography.titleSmall,
                    color = OnGoldContainer,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isConfigured) "Ketuk Sinkronkan untuk mengunggah ke Google Sheets."
                    else "Atur URL Apps Script di Pengaturan agar tersinkron.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnGoldContainer.copy(alpha = 0.85f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onSyncOrSetup,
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
                        text = if (isConfigured) "Sinkron" else "Setup",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun formatShortDateId(isoDate: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = parser.parse(isoDate) ?: return isoDate
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        formatter.format(parsed)
    } catch (_: Exception) {
        isoDate
    }
}

private fun countElapsedWeekdaysInMonth(): Int {
    val cal = Calendar.getInstance()
    val todayDay = cal.get(Calendar.DAY_OF_MONTH)
    var days = 0
    for (day in 1..todayDay) {
        cal.set(Calendar.DAY_OF_MONTH, day)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY) {
            days++
        }
    }
    return days.coerceAtLeast(1)
}
