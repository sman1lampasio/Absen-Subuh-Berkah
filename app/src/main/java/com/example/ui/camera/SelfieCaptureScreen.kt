package com.example.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.model.AttendanceType
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.util.ImageUtils
import com.example.util.LocationReading
import java.io.File
import java.util.Locale

@Composable
fun SelfieCaptureScreen(
    attendanceType: String,
    officeName: String,
    maxRadiusMeters: Int,
    locationReading: LocationReading?,
    distanceMeters: Double?,
    insideRadius: Boolean,
    isDinasLuar: Boolean = false,
    isSubmitting: Boolean,
    onRefreshGps: () -> Unit,
    onConfirmSubmit: (selfiePath: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = !isSubmitting) { onDismiss() }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var capturedFilePath by remember { mutableStateOf<String?>(null) }
    var noteText by remember { mutableStateOf("") }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val actionTitle = if (attendanceType == AttendanceType.PULANG) {
        "Verifikasi Check-Out Pulang"
    } else {
        "Verifikasi Check-In Masuk"
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NavyDeep
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (!isSubmitting) onDismiss() },
                    modifier = Modifier.testTag("selfie_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = actionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = officeName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
                IconButton(
                    onClick = onRefreshGps,
                    modifier = Modifier.testTag("selfie_refresh_gps_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Perbarui GPS",
                        tint = GoldAccent
                    )
                }
            }

            // GPS Verification Status Banner
            GpsVerificationBanner(
                locationReading = locationReading,
                distanceMeters = distanceMeters,
                maxRadiusMeters = maxRadiusMeters,
                insideRadius = insideRadius,
                isDinasLuar = isDinasLuar
            )

            // Camera Viewfinder or Captured Selfie Preview
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0A1526))
                    .border(
                        width = 2.dp,
                        color = if (capturedFilePath != null) EmeraldVerified else GoldAccent.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (capturedFilePath != null) {
                    AsyncImage(
                        model = Uri.fromFile(File(capturedFilePath!!)),
                        contentDescription = "Pratinjau foto selfie absensi",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        color = EmeraldVerified,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Selfie Siap",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (!hasCameraPermission) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Izin Kamera Diperlukan",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "B-INTEG menggunakan kamera depan untuk verifikasi foto selfie saat check-in dan check-out.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDeep),
                            modifier = Modifier.testTag("request_camera_permission_button")
                        ) {
                            Text("Izinkan Kamera", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    CameraFrontPreview(
                        lifecycleOwner = lifecycleOwner,
                        imageCapture = imageCapture,
                        onError = { cameraError = it }
                    )

                    // Face alignment guide overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val ovalW = size.width * 0.64f
                        val ovalH = size.height * 0.56f
                        val left = (size.width - ovalW) / 2f
                        val top = (size.height - ovalH) / 2.2f
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.55f),
                            topLeft = Offset(left, top),
                            size = Size(ovalW, ovalH),
                            cornerRadius = CornerRadius(ovalW / 2f, ovalW / 2f),
                            style = Stroke(
                                width = 4f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                            )
                        )
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = cameraError ?: "Posisikan wajah di dalam bingkai",
                            color = if (cameraError != null) AmberWarning else Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Bottom Actions & Note
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (capturedFilePath == null) {
                    val canTakePhoto = hasCameraPermission && !isCapturing && locationReading != null && !locationReading.isMocked && insideRadius
                    Button(
                        onClick = {
                            isCapturing = true
                            cameraError = null
                            val outputFile = ImageUtils.createSelfieFile(
                                context,
                                if (attendanceType == AttendanceType.PULANG) "checkout" else "checkin"
                            )
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
                            imageCapture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                        isCapturing = false
                                        capturedFilePath = outputFile.absolutePath
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        isCapturing = false
                                        cameraError = "Gagal mengambil foto: ${exception.message}"
                                    }
                                }
                            )
                        },
                        enabled = canTakePhoto,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("capture_selfie_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = NavyDeep,
                            disabledContainerColor = Color.White.copy(alpha = 0.18f),
                            disabledContentColor = Color.White.copy(alpha = 0.5f)
                        )
                    ) {
                        if (isCapturing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = NavyDeep
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Mengambil Foto...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = when {
                                    locationReading == null -> "Menunggu Sinyal GPS..."
                                    locationReading.isMocked -> "Fake GPS Terdeteksi"
                                    !insideRadius -> "Di Luar Lokasi (${distanceMeters?.toInt() ?: 0}m / maks ${maxRadiusMeters}m)"
                                    else -> "Ambil Foto Selfie"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Catatan (opsional, mis. Tugas Luar)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("attendance_note_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                            focusedLabelColor = GoldAccent,
                            unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (!isSubmitting) capturedFilePath = null
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("retake_selfie_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Text("Ulangi", fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                val path = capturedFilePath ?: return@Button
                                onConfirmSubmit(path, noteText)
                            },
                            enabled = !isSubmitting && locationReading != null && !locationReading.isMocked && insideRadius,
                            modifier = Modifier
                                .weight(1.7f)
                                .height(52.dp)
                                .testTag("confirm_submit_attendance_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldVerified,
                                contentColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.18f),
                                disabledContentColor = Color.White.copy(alpha = 0.55f)
                            )
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mengirim...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (insideRadius) "Kirim Presensi" else "Di Luar Lokasi",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GpsVerificationBanner(
    locationReading: LocationReading?,
    distanceMeters: Double?,
    maxRadiusMeters: Int,
    insideRadius: Boolean,
    isDinasLuar: Boolean = false
) {
    val bgColor = when {
        locationReading == null -> Color.White.copy(alpha = 0.12f)
        locationReading.isMocked || (!insideRadius && !isDinasLuar) -> CrimsonError.copy(alpha = 0.25f)
        else -> EmeraldVerified.copy(alpha = 0.22f)
    }
    val borderColor = when {
        locationReading == null -> Color.White.copy(alpha = 0.2f)
        locationReading.isMocked || (!insideRadius && !isDinasLuar) -> CrimsonError
        else -> EmeraldVerified
    }
    val statusText = when {
        locationReading == null -> "Mendeteksi lokasi GPS akurat..."
        locationReading.isMocked -> "Lokasi palsu (Fake GPS) terdeteksi! Nonaktifkan agar dapat presensi."
        isDinasLuar ->
            "DINAS LUAR • Bebas Lokasi (${distanceMeters?.toInt() ?: 0} m dari kantor) • Akurasi ±${locationReading.accuracyMeters.toInt()} m"
        distanceMeters != null && insideRadius ->
            "Dalam Radius Kantor (${distanceMeters.toInt()} m / maks $maxRadiusMeters m) • Akurasi ±${locationReading.accuracyMeters.toInt()} m"
        distanceMeters != null ->
            "Di Luar Lokasi Dashboard (${distanceMeters.toInt()} m, maks $maxRadiusMeters m) • Presensi dikunci"
        else -> "Koordinat GPS aktif"
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when {
                    locationReading == null -> Icons.Default.GpsFixed
                    locationReading.isMocked -> Icons.Default.Warning
                    insideRadius -> Icons.Default.GpsFixed
                    else -> Icons.Default.LocationOff
                },
                contentDescription = null,
                tint = borderColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                if (locationReading != null) {
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.6f, %.6f",
                            locationReading.latitude,
                            locationReading.longitude
                        ),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraFrontPreview(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    imageCapture: ImageCapture,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
            } catch (e: Exception) {
                Log.e("SelfieCamera", "Camera bind failed", e)
                onError("Kamera tidak tersedia pada perangkat ini.")
            }
        }
        cameraProviderFuture.addListener(listener, executor)

        onDispose {
            runCatching {
                if (cameraProviderFuture.isDone) {
                    cameraProviderFuture.get().unbindAll()
                }
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}
