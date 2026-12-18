package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BackendConfig
import com.example.data.model.EmployeeProfile
import com.example.data.model.OfficeGeofence
import com.example.data.network.AppsScriptTemplate
import com.example.ui.ConnectionTestState
import com.example.ui.HomeGpsState
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyPrimary
import java.util.Locale

@Composable
fun PengaturanScreen(
    profile: EmployeeProfile,
    geofence: OfficeGeofence,
    backendConfig: BackendConfig,
    gpsState: HomeGpsState,
    connectionTestState: ConnectionTestState,
    onSaveBackendAndTest: (url: String, secret: String) -> Unit,
    onSaveProfile: (EmployeeProfile) -> Unit,
    onSaveGeofence: (OfficeGeofence, pushToSheets: Boolean) -> Unit,
    onPullConfigFromSheets: () -> Unit,
    onRefreshGps: () -> Unit,
    onResetTestState: () -> Unit
) {
    val context = LocalContext.current

    var scriptUrl by remember(backendConfig.appsScriptUrl) { mutableStateOf(backendConfig.appsScriptUrl) }
    var apiSecret by remember(backendConfig.apiSecret) { mutableStateOf(backendConfig.apiSecret) }

    var nip by remember(profile.nip) { mutableStateOf(profile.nip) }
    var nama by remember(profile.nama) { mutableStateOf(profile.nama) }
    var jabatan by remember(profile.jabatan) { mutableStateOf(profile.jabatan) }
    var divisi by remember(profile.divisi) { mutableStateOf(profile.divisi) }
    var shiftStart by remember(profile.shiftStart) { mutableStateOf(profile.shiftStart) }
    var shiftEnd by remember(profile.shiftEnd) { mutableStateOf(profile.shiftEnd) }
    var toleranceStr by remember(profile.lateToleranceMinutes) { mutableStateOf(profile.lateToleranceMinutes.toString()) }
    var workDays by remember(profile.workDays) { mutableStateOf(profile.workDays) }

    var officeName by remember(geofence.officeName) { mutableStateOf(geofence.officeName) }
    var officeLat by remember(geofence.latitude) { mutableStateOf(String.format(Locale.US, "%.6f", geofence.latitude)) }
    var officeLng by remember(geofence.longitude) { mutableStateOf(String.format(Locale.US, "%.6f", geofence.longitude)) }
    var radiusStr by remember(geofence.radiusMeters) { mutableStateOf(geofence.radiusMeters.toString()) }

    var showAppsScriptDialog by remember { mutableStateOf(false) }
    var copiedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onResetTestState()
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Koneksi, Profil & Geofence",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // 1. Google Sheets & Apps Script Backend Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TableChart, contentDescription = null, tint = EmeraldVerified)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Database Google Sheets & Apps Script",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = scriptUrl,
                            onValueChange = { scriptUrl = it },
                            label = { Text("URL Web App Apps Script") },
                            placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("apps_script_url_input")
                        )

                        OutlinedTextField(
                            value = apiSecret,
                            onValueChange = { apiSecret = it },
                            label = { Text("API Secret (Opsional)") },
                            placeholder = { Text("Kosongkan jika tidak memakai API_SECRET") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("api_secret_input")
                        )

                        when (connectionTestState) {
                            ConnectionTestState.Idle -> Unit
                            ConnectionTestState.Testing -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Menguji koneksi ke Apps Script...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is ConnectionTestState.Success -> {
                                Surface(
                                    color = EmeraldVerified.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldVerified)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Terhubung ke \"${connectionTestState.spreadsheetName}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EmeraldVerified,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            is ConnectionTestState.Error -> {
                                Surface(
                                    color = CrimsonError.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = connectionTestState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrimsonError,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { onSaveBackendAndTest(scriptUrl, apiSecret) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_test_backend_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simpan & Tes Koneksi Sheets", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showAppsScriptDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("view_code_gs_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Panduan & Salin Kode Code.gs", fontWeight = FontWeight.SemiBold)
                        }

                        if (backendConfig.isConfigured) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val uri = Uri.parse(backendConfig.appsScriptUrl.trim())
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("open_web_admin_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Web Admin", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onPullConfigFromSheets,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("pull_config_sheets_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tarik Jadwal", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Employee Profile Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = NavyPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Profil Pegawai",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = nip,
                            onValueChange = { nip = it },
                            label = { Text("NIP Pegawai") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_nip_input")
                        )
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            label = { Text("Nama Pegawai") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_nama_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = jabatan,
                                onValueChange = { jabatan = it },
                                label = { Text("Jabatan") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = divisi,
                                onValueChange = { divisi = it },
                                label = { Text("Divisi") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = shiftStart,
                                onValueChange = { shiftStart = it },
                                label = { Text("Jam Masuk (HH:mm)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = shiftEnd,
                                onValueChange = { shiftEnd = it },
                                label = { Text("Jam Pulang (HH:mm)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = toleranceStr,
                                onValueChange = { toleranceStr = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Toleransi (mnt)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = workDays,
                                onValueChange = { workDays = it },
                                label = { Text("Hari Kerja") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.4f)
                            )
                        }
                        Button(
                            onClick = {
                                onSaveProfile(
                                    EmployeeProfile(
                                        nip = nip.ifBlank { "198501012010011001" },
                                        nama = nama.ifBlank { "Pegawai Satpol PP" },
                                        jabatan = jabatan.ifBlank { "Polisi Pamong Praja" },
                                        divisi = divisi.ifBlank { "Satpol PP Prov. Sulteng" },
                                        shiftStart = shiftStart.ifBlank { "08:00" },
                                        shiftEnd = shiftEnd.ifBlank { "16:00" },
                                        lateToleranceMinutes = toleranceStr.toIntOrNull() ?: 15,
                                        workDays = workDays.ifBlank { "Senin - Jumat" }
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_profile_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simpan Profil & Jadwal", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 3. Office Geofence Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = NavyPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Titik Geofence Presensi Kantor",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = officeName,
                            onValueChange = { officeName = it },
                            label = { Text("Nama Lokasi Kantor") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = officeLat,
                                onValueChange = { officeLat = it },
                                label = { Text("Latitude") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = officeLng,
                                onValueChange = { officeLng = it },
                                label = { Text("Longitude") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = radiusStr,
                            onValueChange = { radiusStr = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Radius Toleransi (meter)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedButton(
                            onClick = {
                                val current = gpsState.reading
                                if (current != null) {
                                    officeLat = String.format(Locale.US, "%.6f", current.latitude)
                                    officeLng = String.format(Locale.US, "%.6f", current.longitude)
                                } else {
                                    onRefreshGps()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (gpsState.reading != null) {
                                    "Gunakan Koordinat GPS Saat Ini"
                                } else {
                                    "Deteksi GPS Saat Ini"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val lat = officeLat.toDoubleOrNull() ?: geofence.latitude
                                    val lng = officeLng.toDoubleOrNull() ?: geofence.longitude
                                    val rad = radiusStr.toIntOrNull() ?: geofence.radiusMeters
                                    onSaveGeofence(
                                        OfficeGeofence(officeName, lat, lng, rad),
                                        false
                                    )
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Simpan Lokal", fontWeight = FontWeight.Bold)
                            }
                            if (backendConfig.isConfigured) {
                                Button(
                                    onClick = {
                                        val lat = officeLat.toDoubleOrNull() ?: geofence.latitude
                                        val lng = officeLng.toDoubleOrNull() ?: geofence.longitude
                                        val rad = radiusStr.toIntOrNull() ?: geofence.radiusMeters
                                        onSaveGeofence(
                                            OfficeGeofence(officeName, lat, lng, rad),
                                            true
                                        )
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified)
                                ) {
                                    Text("Simpan ke Sheets", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAppsScriptDialog) {
        AlertDialog(
            onDismissRequest = { showAppsScriptDialog = false },
            title = {
                Text(
                    text = "Setup Backend Google Sheets",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "1. Buat Google Sheets baru di Google Drive.\n" +
                            "2. Buka menu Ekstensi -> Apps Script.\n" +
                            "3. Hapus kode default, lalu tempel kode di bawah ini dan Simpan.\n" +
                            "4. Klik Terapkan (Deploy) -> Deployment baru -> Aplikasi Web.\n" +
                            "5. Eksekusi sebagai: Saya | Yang memiliki akses: Siapa saja (Anyone).\n" +
                            "6. Salin URL Web App (/exec) ke kolom URL di Pengaturan.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (copiedBanner) {
                        Text(
                            text = "Kode Code.gs disalin ke clipboard!",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldVerified,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = Color(0xFF0F172A),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(10.dp)
                                .verticalScroll(rememberScrollState())
                                .horizontalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = AppsScriptTemplate.CODE_GS,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("AbsenKu Code.gs", AppsScriptTemplate.CODE_GS))
                        copiedBanner = true
                    }
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin Code.gs")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAppsScriptDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}
