package com.example.gosummit

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.example.gosummit.core.navigation.GoSummitNavHost
import com.example.gosummit.core.navigation.HeroTransitionCoordinator
import com.example.gosummit.core.navigation.LocalHeroTransition
import com.example.gosummit.core.notification.DeviceNotificationHelper
import com.example.gosummit.core.notification.DeviceNotificationSyncManager
import com.example.gosummit.core.notification.NotificationNavAction
import com.example.gosummit.core.widget.SummitTicketWidgetProvider
import com.example.gosummit.core.widget.TicketWidgetSyncManager
import com.example.gosummit.core.widget.WidgetNavAction
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.feature.splash.ui.SplashScreen
import com.example.gosummit.ui.theme.GoSummitTheme
import com.example.gosummit.ui.theme.LocalThemeModeController
import com.example.gosummit.ui.theme.ThemeManager
import com.example.gosummit.ui.theme.ThemeModeController
import com.example.gosummit.ui.theme.resolveIsDarkTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    private val pendingNotificationAction = mutableStateOf<NotificationNavAction?>(null)
    private val pendingWidgetAction = mutableStateOf<WidgetNavAction?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        DeviceNotificationHelper.createChannels(this)
        pendingNotificationAction.value = DeviceNotificationHelper.extractNavAction(intent)
        DeviceNotificationHelper.clearNavExtras(intent)
        pendingWidgetAction.value = SummitTicketWidgetProvider.extractNavAction(intent)
        SummitTicketWidgetProvider.clearNavExtras(intent)

        var isSplashReady = false
        // Safety timeout: dismiss system splash screen after 1500ms max to prevent any freeze
        Handler(Looper.getMainLooper()).postDelayed({
            isSplashReady = true
        }, 1500)

        splashScreen.setKeepOnScreenCondition {
            !isSplashReady
        }

        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        ThemeManager.init(this)

        setContent {
            val themeMode by ThemeManager.themeModeFlow.collectAsState()
            val isDarkTheme = resolveIsDarkTheme(themeMode, isSystemInDarkTheme())
            val themeController = remember(themeMode) {
                ThemeModeController(
                    currentMode = themeMode,
                    onSelectMode = { selectedMode ->
                        ThemeManager.setThemeMode(this@MainActivity, selectedMode)
                        SummitTicketWidgetProvider.updateAllWidgetsAsync(this@MainActivity)
                    }
                )
            }

            LaunchedEffect(themeMode, isDarkTheme) {
                SummitTicketWidgetProvider.updateAllWidgetsAsync(
                    context = this@MainActivity,
                    onlyIfThemeChanged = true
                )
            }

            CompositionLocalProvider(LocalThemeModeController provides themeController) {
                GoSummitTheme(darkTheme = isDarkTheme) {
                    GoSummitApp(
                        onSplashReady = {
                            isSplashReady = true
                        },
                        pendingNotificationAction = pendingNotificationAction.value,
                        onConsumeNotificationAction = {
                            pendingNotificationAction.value = null
                        },
                        pendingWidgetAction = pendingWidgetAction.value,
                        onConsumeWidgetAction = {
                            pendingWidgetAction.value = null
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        DeviceNotificationHelper.extractNavAction(intent)?.let {
            pendingNotificationAction.value = it
            DeviceNotificationHelper.clearNavExtras(intent)
        }
        SummitTicketWidgetProvider.extractNavAction(intent)?.let {
            pendingWidgetAction.value = it
            SummitTicketWidgetProvider.clearNavExtras(intent)
        }
    }

    override fun onDestroy() {
        DeviceNotificationSyncManager.stop()
        super.onDestroy()
    }
}

@Composable
fun GoSummitApp(
    onSplashReady: () -> Unit = {},
    pendingNotificationAction: NotificationNavAction? = null,
    onConsumeNotificationAction: () -> Unit = {},
    pendingWidgetAction: WidgetNavAction? = null,
    onConsumeWidgetAction: () -> Unit = {}
) {
    val context = LocalContext.current
    val authRepository = remember { AuthRepository() }
    var isUserLoggedIn by remember { mutableStateOf(authRepository.isUserLoggedIn) }
    var isSessionActive by remember { mutableStateOf(authRepository.isUserLoggedIn) }
    var showSplash by remember { mutableStateOf(true) }
    var hasRequestedNotifPermission by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        try {
            isUserLoggedIn = authRepository.isUserLoggedIn
            isSessionActive = isUserLoggedIn
        } catch (_: Exception) {}
    }

    LaunchedEffect(showSplash, isSessionActive) {
        if (!showSplash && isSessionActive) {
            // Defer WorkManager & realtime notification listener until Splash completes to keep Stage 1 60/120fps
            DeviceNotificationSyncManager.start(context)
            if (!hasRequestedNotifPermission) {
                hasRequestedNotifPermission = true
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }
        }
    }

    val navController = rememberNavController()
    val heroCoordinator = remember { HeroTransitionCoordinator() }

    CompositionLocalProvider(LocalHeroTransition provides heroCoordinator) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoSummitNavHost(
                navController = navController,
                isUserLoggedIn = isUserLoggedIn,
                onLogoutClicked = {
                    authRepository.logout()
                    isUserLoggedIn = false
                    isSessionActive = false
                    DeviceNotificationSyncManager.stop(context = context, isLogout = true)
                    TicketWidgetSyncManager.clearOnLogout(context)
                },
                isSplashVisible = showSplash,
                pendingNotificationAction = pendingNotificationAction,
                onConsumeNotificationAction = onConsumeNotificationAction,
                pendingWidgetAction = pendingWidgetAction,
                onConsumeWidgetAction = onConsumeWidgetAction,
                onSessionActiveChanged = { active ->
                    isSessionActive = active
                }
            )

            if (showSplash) {
                SplashScreen(
                    isLoggedIn = isUserLoggedIn,
                    onSplashReady = onSplashReady,
                    onSplashFinished = {
                        showSplash = false
                    }
                )
            }
        }
    }
}
