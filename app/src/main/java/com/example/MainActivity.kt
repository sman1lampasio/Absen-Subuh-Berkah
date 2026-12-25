package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.AttendanceViewModel
import com.example.ui.camera.SelfieCaptureScreen
import com.example.ui.screens.BerandaScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PengaturanScreen
import com.example.ui.screens.RiwayatScreen
import com.example.ui.theme.AbsenKuTheme
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyPrimary

object Routes {
    const val BERANDA = "beranda"
    const val RIWAYAT = "riwayat"
    const val PENGATURAN = "pengaturan"
}

private data class NavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopLevelNavItems = listOf(
    NavItem(Routes.BERANDA, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    NavItem(Routes.RIWAYAT, "Riwayat", Icons.Filled.History, Icons.Outlined.History),
    NavItem(Routes.PENGATURAN, "Pengaturan", Icons.Filled.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AbsenKuTheme {
                AbsenKuRoot()
            }
        }
    }
}

@Composable
fun AbsenKuRoot(
    viewModel: AttendanceViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val isLoggingIn by viewModel.isLoggingIn.collectAsStateWithLifecycle()
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val profile by viewModel.employeeProfile.collectAsStateWithLifecycle()
    val geofence by viewModel.officeGeofence.collectAsStateWithLifecycle()
    val backendConfig by viewModel.backendConfig.collectAsStateWithLifecycle()
    val localRecords by viewModel.localRecords.collectAsStateWithLifecycle()
    val gpsState by viewModel.homeGpsState.collectAsStateWithLifecycle()
    val liveClockText by viewModel.liveClockText.collectAsStateWithLifecycle()
    val todayIsoDate by viewModel.todayIsoDate.collectAsStateWithLifecycle()
    val holidayStatus by viewModel.holidayStatus.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isRefreshingHistory by viewModel.isRefreshingHistory.collectAsStateWithLifecycle()
    val isPullingProfile by viewModel.isPullingProfile.collectAsStateWithLifecycle()
    val connectionTestState by viewModel.connectionTestState.collectAsStateWithLifecycle()

    var activeSelfieType by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn != true) {
            activeSelfieType = null
        }
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (isLoggedIn == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyPrimary),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = GoldAccent)
        }
        return
    }

    if (isLoggedIn == false) {
        LoginScreen(
            initialNip = profile.nip,
            backendConfig = backendConfig,
            deviceIdentity = viewModel.deviceIdentity,
            isLoggingIn = isLoggingIn,
            loginError = loginError,
            connectionTestState = connectionTestState,
            onLoginSubmit = { viewModel.loginWithNip(it) },
            onSaveBackendAndTest = { url, secret -> viewModel.saveAndTestBackend(url, secret) },
            onClearError = { viewModel.clearLoginError() }
        )
        return
    }

    if (activeSelfieType != null) {
        SelfieCaptureScreen(
            attendanceType = activeSelfieType!!,
            officeName = geofence.officeName,
            maxRadiusMeters = geofence.radiusMeters,
            locationReading = gpsState.reading,
            distanceMeters = gpsState.distanceMeters,
            insideRadius = gpsState.insideRadius || geofence.allowAnyLocation,
            isDinasLuar = geofence.allowAnyLocation,
            isSubmitting = isSubmitting,
            onRefreshGps = { viewModel.refreshLocation() },
            onConfirmSubmit = { selfiePath, note ->
                val type = activeSelfieType ?: return@SelfieCaptureScreen
                viewModel.submitAttendance(
                    type = type,
                    selfiePath = selfiePath,
                    note = note
                ) { success ->
                    if (success) {
                        activeSelfieType = null
                    }
                }
            },
            onDismiss = { activeSelfieType = null }
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Keep bottom NavigationBar in portrait mode (including desktop emulators like BlueStacks);
            // switch to NavigationRail only on wide tablets (>= 840dp) or landscape split views.
            val useRail = maxWidth >= 840.dp || (maxWidth >= 600.dp && maxWidth > maxHeight)

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        Column {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                TopLevelNavItems.forEach { item ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${item.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            TopLevelNavItems.forEach { item ->
                                val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("rail_${item.route}")
                                )
                            }
                        }
                        VerticalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.BERANDA,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(Routes.BERANDA) {
                            BerandaScreen(
                                profile = profile,
                                geofence = geofence,
                                backendConfig = backendConfig,
                                gpsState = gpsState,
                                liveClockText = liveClockText,
                                todayIsoDate = todayIsoDate,
                                holidayStatus = holidayStatus,
                                records = localRecords,
                                isSyncing = isRefreshingHistory,
                                deviceInfoText = geofence.deviceInfo.ifBlank { viewModel.deviceIdentity.deviceInfo },
                                onRefreshGps = { viewModel.refreshLocation() },
                                onStartSelfieAttendance = { type ->
                                    viewModel.refreshLocation()
                                    activeSelfieType = type
                                },
                                onSyncPending = { viewModel.syncPendingRecords() },
                                onOpenHistory = { navigateToTab(Routes.RIWAYAT) },
                                onOpenSettings = { navigateToTab(Routes.PENGATURAN) },
                                onLogout = { viewModel.logout() }
                            )
                        }
                        composable(Routes.RIWAYAT) {
                            RiwayatScreen(
                                records = localRecords,
                                backendConfig = backendConfig,
                                isRefreshing = isRefreshingHistory,
                                onRefreshFromSheets = { viewModel.refreshHistory() }
                            )
                        }
                        composable(Routes.PENGATURAN) {
                            PengaturanScreen(
                                profile = profile,
                                geofence = geofence,
                                backendConfig = backendConfig,
                                gpsState = gpsState,
                                deviceIdentity = viewModel.deviceIdentity,
                                connectionTestState = connectionTestState,
                                isPullingProfile = isPullingProfile,
                                onSaveBackendAndTest = { url, secret ->
                                    viewModel.saveAndTestBackend(url, secret)
                                },
                                onPullProfileByNip = { viewModel.pullProfileByNip(it) },
                                onSaveGeofence = { g, push -> viewModel.saveOfficeGeofence(g, push) },
                                onPullConfigFromSheets = { viewModel.pullOfficeConfigFromSheets() },
                                onRefreshGps = { viewModel.refreshLocation() },
                                onResetTestState = { viewModel.resetConnectionTestState() },
                                onLogout = { viewModel.logout() }
                            )
                        }
                    }
                }
            }
        }
    }
}
