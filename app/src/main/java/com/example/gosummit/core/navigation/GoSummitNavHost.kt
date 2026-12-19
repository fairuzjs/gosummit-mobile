@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.example.gosummit.core.navigation

import com.example.gosummit.feature.calculator.ui.CalculatorScreen
import com.example.gosummit.feature.contact.ui.BasecampContactScreen
import com.example.gosummit.feature.earthquake.ui.EarthquakeScreen
import com.example.gosummit.feature.hiking_cost.ui.HikingCostScreen
import com.example.gosummit.feature.hiking_time.ui.HikingTimeScreen
import com.example.gosummit.feature.news.ui.NewsDetailScreen
import com.example.gosummit.feature.news.ui.NewsFeedScreen
import com.example.gosummit.feature.thermal_safety.ui.ThermalSafetyScreen
import com.example.gosummit.feature.weather.ui.WeatherScreen

import android.app.Activity
import android.content.ContextWrapper
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.BundleCompat
import androidx.core.view.WindowCompat
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.notification.NotificationNavAction
import com.example.gosummit.core.widget.SummitTicketWidgetProvider
import com.example.gosummit.core.widget.WidgetNavAction
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.admin.ui.AdminBookingListScreen
import com.example.gosummit.feature.admin.ui.AdminDashboardScreen
import com.example.gosummit.feature.admin.ui.AdminMountainFormScreen
import com.example.gosummit.feature.admin.ui.AdminMountainListScreen
import com.example.gosummit.feature.admin.ui.AdminScheduleFormScreen
import com.example.gosummit.feature.admin.ui.AdminNotificationScreen
import com.example.gosummit.feature.admin.ui.AdminScheduleListScreen
import com.example.gosummit.feature.admin.ui.AdminUserDetailScreen
import com.example.gosummit.feature.admin.ui.AdminUserListScreen
import com.example.gosummit.feature.basecamp.ui.BasecampDashboardScreen
import com.example.gosummit.feature.basecamp.ui.QrTicketScannerScreen
import com.example.gosummit.feature.auth.ui.ForgotPasswordScreen
import com.example.gosummit.feature.auth.ui.LoginScreen
import com.example.gosummit.feature.booking.ui.BookingFormScreen
import com.example.gosummit.feature.booking.ui.BookingSummaryScreen
import com.example.gosummit.feature.explore.ui.ExploreScreen
import com.example.gosummit.feature.home.ui.HomeScreen
import com.example.gosummit.feature.mountain_detail.ui.MountainDetailScreen
import com.example.gosummit.feature.payment.ui.PaymentScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.feature.profile.ui.EditProfileScreen
import com.example.gosummit.feature.profile.ui.ProfileScreen
import com.example.gosummit.feature.profile.viewmodel.ProfileViewModel
import com.example.gosummit.feature.tickets.ui.TicketDetailScreen
import com.example.gosummit.feature.tickets.ui.TicketsScreen
import com.example.gosummit.ui.theme.ClassicSolidThemeScope
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.LocalGoSummitHazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

@Composable
fun GoSummitNavHost(
    navController: NavHostController,
    isUserLoggedIn: Boolean,
    onLogoutClicked: () -> Unit,
    modifier: Modifier = Modifier,
    isSplashVisible: Boolean = false,
    pendingNotificationAction: NotificationNavAction? = null,
    onConsumeNotificationAction: () -> Unit = {},
    pendingWidgetAction: WidgetNavAction? = null,
    onConsumeWidgetAction: () -> Unit = {},
    onSessionActiveChanged: (Boolean) -> Unit = {}
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val authRoutes = remember {
        setOf(NavRoutes.LOGIN, NavRoutes.REGISTER, NavRoutes.FORGOT_PASSWORD)
    }
    val utilityRoutes = remember {
        setOf(
            NavRoutes.WEATHER,
            NavRoutes.EARTHQUAKE,
            NavRoutes.CALCULATOR,
            NavRoutes.HIKING_COST,
            NavRoutes.THERMAL_SAFETY,
            NavRoutes.HIKING_TIME,
            NavRoutes.BASECAMP_CONTACT,
            NavRoutes.NEWS
        )
    }
    val tabItems = BottomNavItem.items
    val tabOrder = remember(tabItems) {
        tabItems.mapIndexed { index, item -> item.route to index }.toMap()
    }
    val isSessionActive = currentRoute != null && currentRoute !in authRoutes

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabItems.size })
    val coroutineScope = rememberCoroutineScope()
    var mountedMainTabs by rememberSaveable { mutableStateOf(listOf(NavRoutes.HOME)) }
    var programmaticJumpTargetIndex by remember { mutableIntStateOf(-1) }
    var scrubJob by remember { mutableStateOf<Job?>(null) }
    var tabScrollJob by remember { mutableStateOf<Job?>(null) }
    var scrubTargetPosition by remember { mutableFloatStateOf(0f) }
    val sharedHeroController = remember { GoSummitSharedHeroController() }
    val focusManager = LocalFocusManager.current

    val ensureTabMounted: (String) -> Unit = { tabRoute ->
        if (tabRoute !in mountedMainTabs) {
            mountedMainTabs = mountedMainTabs + tabRoute
        }
    }

    val currentPageIndex = pagerState.currentPage.coerceIn(0, tabItems.lastIndex)
    val selectedMainTab = tabItems[currentPageIndex].route

    // Lazily mount tabs as the user swipes/scrubs toward them and dismiss search focus mid-swipe
    LaunchedEffect(pagerState) {
        snapshotFlow {
            val pos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                .coerceIn(0f, tabItems.lastIndex.toFloat())
            pos to pagerState.isScrollInProgress
        }.collect { (pos, isScrolling) ->
            if (isScrolling) {
                focusManager.clearFocus(force = true)
            }

            val targetJump = programmaticJumpTargetIndex
            if (targetJump == -1 || abs(pos - targetJump) < 1f) {
                val lowerIdx = floor((pos + 0.005f).toDouble()).toInt().coerceIn(0, tabItems.lastIndex)
                val upperIdx = ceil((pos - 0.005f).toDouble()).toInt().coerceIn(0, tabItems.lastIndex)
                ensureTabMounted(tabItems[lowerIdx].route)
                ensureTabMounted(tabItems[upperIdx].route)
            } else {
                ensureTabMounted(tabItems[targetJump.coerceIn(0, tabItems.lastIndex)].route)
            }
        }
    }

    val animatePagerToTab: (Int) -> Unit = { rawTargetIndex ->
        val targetIndex = rawTargetIndex.coerceIn(0, tabItems.lastIndex)
        val targetRoute = tabItems[targetIndex].route
        ensureTabMounted(targetRoute)
        focusManager.clearFocus(force = true)

        val previousScrub = scrubJob
        scrubJob = null
        val previousTabScroll = tabScrollJob

        tabScrollJob = coroutineScope.launch {
            previousScrub?.cancelAndJoin()
            previousTabScroll?.cancelAndJoin()
            val currentPos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                .coerceIn(0f, tabItems.lastIndex.toFloat())
            if (abs(targetIndex - currentPos) < 0.005f) return@launch

            programmaticJumpTargetIndex = targetIndex
            try {
                if (abs(targetIndex - pagerState.currentPage) <= 2) {
                    pagerState.animateScrollToPage(
                        page = targetIndex,
                        animationSpec = spring(
                            dampingRatio = 0.88f,
                            stiffness = 380f
                        )
                    )
                } else {
                    val glideAnim = Animatable(currentPos)
                    pagerState.scroll {
                        with(pagerState) {
                            updateTargetPage(targetIndex)
                        }
                        glideAnim.animateTo(
                            targetValue = targetIndex.toFloat(),
                            animationSpec = tween(
                                durationMillis = 320,
                                easing = FastOutSlowInEasing
                            )
                        ) {
                            val (page, fraction) = resolvePagerPageAndOffsetFraction(
                                continuousPosition = value,
                                pageCount = tabItems.size
                            )
                            with(pagerState) {
                                updateCurrentPage(page, fraction)
                            }
                        }
                    }
                }
            } finally {
                if (programmaticJumpTargetIndex == targetIndex) {
                    programmaticJumpTargetIndex = -1
                }
            }
        }
    }

    val selectMainTab: (String) -> Unit = { tabRoute ->
        val targetIndex = tabOrder[tabRoute] ?: 0
        animatePagerToTab(targetIndex)
    }

    val navigateToMainTab: (String) -> Unit = { tabRoute ->
        val targetIndex = tabOrder[tabRoute] ?: 0
        if (navController.currentDestination?.route != NavRoutes.MAIN_TABS) {
            ensureTabMounted(tabRoute)
            focusManager.clearFocus(force = true)
            scrubJob?.cancel()
            scrubJob = null
            tabScrollJob?.cancel()
            tabScrollJob = null
            programmaticJumpTargetIndex = -1
            pagerState.requestScrollToPage(targetIndex)
            val popped = navController.popBackStack(NavRoutes.MAIN_TABS, inclusive = false)
            if (!popped) {
                navController.navigate(NavRoutes.MAIN_TABS) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            selectMainTab(tabRoute)
        }
    }

    LaunchedEffect(isSessionActive) {
        onSessionActiveChanged(isSessionActive)
    }

    val notificationRepo = remember { NotificationRepository() }
    val authRepo = remember { AuthRepository() }

    LaunchedEffect(pendingNotificationAction, isSplashVisible, isSessionActive) {
        val action = pendingNotificationAction ?: return@LaunchedEffect
        if (isSplashVisible || !isSessionActive) return@LaunchedEffect

        if (action.notificationId.isNotBlank()) {
            launch {
                notificationRepo.markAsRead(action.notificationId, authRepo.currentUid.orEmpty())
            }
        }

        when (action.type) {
            "ticket" -> {
                if (action.referenceId.isNotBlank()) {
                    navController.navigate(NavRoutes.ticketDetail(action.referenceId)) {
                        launchSingleTop = true
                    }
                } else {
                    navigateToMainTab(NavRoutes.TICKETS)
                }
            }
            "mountain", "schedule" -> {
                if (action.referenceId.isNotBlank()) {
                    sharedHeroController.clearActiveHero()
                    navController.navigate(NavRoutes.mountainDetail(action.referenceId)) {
                        launchSingleTop = true
                    }
                } else {
                    navigateToMainTab(NavRoutes.EXPLORE)
                }
            }
            "weather" -> {
                navController.navigate(NavRoutes.WEATHER) {
                    launchSingleTop = true
                }
            }
            "earthquake" -> {
                navController.navigate(NavRoutes.EARTHQUAKE) {
                    launchSingleTop = true
                }
            }
            "promo" -> {
                if (action.referenceId.isNotBlank()) {
                    sharedHeroController.clearActiveHero()
                    navController.navigate(NavRoutes.mountainDetail(action.referenceId)) {
                        launchSingleTop = true
                    }
                } else {
                    navigateToMainTab(NavRoutes.HOME)
                }
            }
            else -> {
                navigateToMainTab(NavRoutes.HOME)
            }
        }
        onConsumeNotificationAction()
    }

    LaunchedEffect(pendingWidgetAction, isSplashVisible, isSessionActive) {
        val widgetAction = pendingWidgetAction ?: return@LaunchedEffect
        if (isSplashVisible || !isSessionActive) return@LaunchedEffect

        when (widgetAction.action) {
            SummitTicketWidgetProvider.ACTION_OPEN_TICKET -> {
                if (widgetAction.ticketId.isNotBlank()) {
                    navController.navigate(NavRoutes.ticketDetail(widgetAction.ticketId)) {
                        launchSingleTop = true
                    }
                } else {
                    navigateToMainTab(NavRoutes.TICKETS)
                }
            }
            SummitTicketWidgetProvider.ACTION_OPEN_EXPLORE -> {
                navigateToMainTab(NavRoutes.EXPLORE)
            }
        }
        onConsumeWidgetAction()
    }

    // Dynamically adjust status & navigation bar icons:
    // Auth screens always stay Dark; Splash & all other screens follow active GoSummit theme (Dark when logged out).
    val view = LocalView.current
    val summitColors = GoSummitThemeColors.current
    val isDarkBars = (isSplashVisible && !isUserLoggedIn) || currentRoute in authRoutes || summitColors.isDark
    if (!view.isInEditMode) {
        SideEffect {
            var context = view.context
            while (context is ContextWrapper && context !is Activity) {
                context = context.baseContext
            }
            (context as? Activity)?.window?.let { window ->
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDarkBars
                controller.isAppearanceLightNavigationBars = !isDarkBars
            }
        }
    }

    // Show bottom bar only on the persistent main tab shell and after Hero Splash handoff
    val heroCoordinator = LocalHeroTransition.current
    val allowBottomBar = heroCoordinator?.shouldShowBottomBar ?: !isSplashVisible
    val showBottomBar = allowBottomBar && currentRoute == NavRoutes.MAIN_TABS
    val isOperationalRoute = currentRoute?.startsWith("admin") == true ||
        currentRoute?.startsWith("basecamp") == true ||
        currentRoute?.startsWith("staff_") == true
    val notifications = LocalGoSummitNotifications.current
    LaunchedEffect(isOperationalRoute) {
        notifications.forceClassicSolid = isOperationalRoute
    }
    val bottomBarHazeState = rememberHazeState()

    SharedTransitionLayout(modifier = modifier.fillMaxSize()) {
        var hadMountainDetailRoute by remember { mutableStateOf(false) }
        val isSharedTransitionActive = this@SharedTransitionLayout.isTransitionActive
        LaunchedEffect(currentRoute, isSharedTransitionActive) {
            if (currentRoute == NavRoutes.MOUNTAIN_DETAIL) {
                hadMountainDetailRoute = true
            } else if (hadMountainDetailRoute && currentRoute == NavRoutes.MAIN_TABS && !isSharedTransitionActive) {
                hadMountainDetailRoute = false
                sharedHeroController.clearActiveHero()
            }
        }

        CompositionLocalProvider(
            LocalSharedTransitionScope provides this,
            LocalSharedHeroController provides sharedHeroController
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = if (isUserLoggedIn) NavRoutes.MAIN_TABS else NavRoutes.LOGIN,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = {
                        val target = targetState.destination.route
                        val initial = initialState.destination.route
                        when {
                            target == NavRoutes.MOUNTAIN_DETAIL && sharedHeroController.activeHero != null ->
                                fadeIn(animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing))
                            target in utilityRoutes && initial == NavRoutes.MAIN_TABS ->
                                slideInVertically(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)) {
                                    (it * 0.10f).toInt()
                                } + fadeIn(animationSpec = tween(durationMillis = 220))
                            target in authRoutes || target == NavRoutes.MAIN_TABS ->
                                fadeIn(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing))
                            else ->
                                slideInHorizontally(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)) {
                                    (it * 0.22f).toInt()
                                } + scaleIn(
                                    initialScale = 0.96f,
                                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                                ) + fadeIn(animationSpec = tween(durationMillis = 220))
                        }
                    },
                    exitTransition = {
                        val target = targetState.destination.route
                        val initial = initialState.destination.route
                        when {
                            target == NavRoutes.MOUNTAIN_DETAIL && sharedHeroController.activeHero != null ->
                                fadeOut(
                                    animationSpec = tween(
                                        durationMillis = HERO_TRANSITION_DURATION_MS - 80,
                                        delayMillis = 80,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            target in utilityRoutes && initial == NavRoutes.MAIN_TABS ->
                                scaleOut(
                                    targetScale = 0.98f,
                                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                ) + fadeOut(animationSpec = tween(durationMillis = 180))
                            target in authRoutes || initial in authRoutes ->
                                fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
                            else ->
                                slideOutHorizontally(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) {
                                    -(it * 0.08f).toInt()
                                } + fadeOut(animationSpec = tween(durationMillis = 180))
                        }
                    },
                    popEnterTransition = {
                        val initial = initialState.destination.route
                        val target = targetState.destination.route
                        when {
                            initial == NavRoutes.MOUNTAIN_DETAIL && sharedHeroController.activeHero != null ->
                                fadeIn(animationSpec = tween(durationMillis = 120, easing = LinearOutSlowInEasing))
                            initial in utilityRoutes && target == NavRoutes.MAIN_TABS ->
                                scaleIn(
                                    initialScale = 0.98f,
                                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                ) + fadeIn(animationSpec = tween(durationMillis = 200))
                            initial in authRoutes || target in authRoutes ->
                                fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing))
                            else ->
                                slideInHorizontally(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) {
                                    -(it * 0.08f).toInt()
                                } + fadeIn(animationSpec = tween(durationMillis = 220))
                        }
                    },
                    popExitTransition = {
                        val initial = initialState.destination.route
                        val target = targetState.destination.route
                        when {
                            initial == NavRoutes.MOUNTAIN_DETAIL && sharedHeroController.activeHero != null ->
                                fadeOut(
                                    animationSpec = tween(
                                        durationMillis = HERO_TRANSITION_DURATION_MS,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            initial in utilityRoutes && target == NavRoutes.MAIN_TABS ->
                                slideOutVertically(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) {
                                    (it * 0.10f).toInt()
                                } + fadeOut(animationSpec = tween(durationMillis = 180))
                            initial in authRoutes || target in authRoutes ->
                                fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
                            else ->
                                slideOutHorizontally(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) {
                                    (it * 0.22f).toInt()
                                } + scaleOut(
                                    targetScale = 0.96f,
                                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                                ) + fadeOut(animationSpec = tween(durationMillis = 180))
                        }
                    }
                ) {

            // Auth Routes
            composable(NavRoutes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        mountedMainTabs = listOf(NavRoutes.HOME)
                        programmaticJumpTargetIndex = -1
                        scrubJob?.cancel()
                        scrubJob = null
                        tabScrollJob?.cancel()
                        tabScrollJob = null
                        pagerState.requestScrollToPage(0)
                        navController.navigate(NavRoutes.MAIN_TABS) {
                            popUpTo(NavRoutes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate(NavRoutes.FORGOT_PASSWORD)
                    }
                )
            }

            composable(NavRoutes.REGISTER) {
                LoginScreen(
                    initialRegister = true,
                    onLoginSuccess = {
                        mountedMainTabs = listOf(NavRoutes.HOME)
                        programmaticJumpTargetIndex = -1
                        scrubJob?.cancel()
                        scrubJob = null
                        tabScrollJob?.cancel()
                        tabScrollJob = null
                        pagerState.requestScrollToPage(0)
                        navController.navigate(NavRoutes.MAIN_TABS) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate(NavRoutes.FORGOT_PASSWORD)
                    }
                )
            }

            composable(NavRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Persistent Keep-Alive HorizontalPager Shell for the 4 Main Bottom Navigation Tabs
            composable(
                route = NavRoutes.MAIN_TABS,
                deepLinks = listOf(
                    navDeepLink { uriPattern = "gosummit://profile" },
                    navDeepLink { uriPattern = "https://gosummit.app/profile" }
                )
            ) { backStackEntry ->
                var handledInitialDeepLink by rememberSaveable(backStackEntry.id) {
                    mutableStateOf(false)
                }
                LaunchedEffect(backStackEntry) {
                    if (!handledInitialDeepLink) {
                        val deepLinkUri = backStackEntry.arguments?.let { args ->
                            BundleCompat.getParcelable(args, NavController.KEY_DEEP_LINK_INTENT, Intent::class.java)
                        }?.dataString
                        if (deepLinkUri?.contains("profile", ignoreCase = true) == true) {
                            handledInitialDeepLink = true
                            ensureTabMounted(NavRoutes.PROFILE)
                            pagerState.scrollToPage(tabOrder[NavRoutes.PROFILE] ?: 3)
                        }
                    }
                }

                BackHandler(enabled = currentPageIndex != 0) {
                    selectMainTab(NavRoutes.HOME)
                }

                val isMainShellActive = currentRoute == NavRoutes.MAIN_TABS

                CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 3,
                        key = { tabItems[it].route },
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = bottomBarHazeState)
                            .background(summitColors.bg)
                    ) { pageIndex ->
                        val pageRoute = tabItems[pageIndex].route
                        val isPageSelected = currentPageIndex == pageIndex
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .focusProperties { canFocus = isPageSelected }
                        ) {
                            if (pageRoute !in mountedMainTabs) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(summitColors.bg)
                                )
                            } else {
                                when (pageRoute) {
                                    NavRoutes.HOME -> {
                                        HomeScreen(
                                            onNavigateToExplore = { selectMainTab(NavRoutes.EXPLORE) },
                                            onNavigateToMountainDetail = { mountainId ->
                                                focusManager.clearFocus(force = true)
                                                navController.navigate(NavRoutes.mountainDetail(mountainId))
                                            },
                                            onNavigateToTickets = { selectMainTab(NavRoutes.TICKETS) },
                                            onNavigateToTicketDetail = { ticketOrBookingId ->
                                                navController.navigate(NavRoutes.ticketDetail(ticketOrBookingId))
                                            },
                                            onNavigateToCalculator = {
                                                navController.navigate(NavRoutes.CALCULATOR)
                                            },
                                            onNavigateToHikingCost = {
                                                navController.navigate(NavRoutes.HIKING_COST)
                                            },
                                            onNavigateToThermalSafety = {
                                                navController.navigate(NavRoutes.THERMAL_SAFETY)
                                            },
                                            onNavigateToHikingTime = {
                                                navController.navigate(NavRoutes.HIKING_TIME)
                                            },
                                            onNavigateToWeather = {
                                                navController.navigate(NavRoutes.WEATHER)
                                            },
                                            onNavigateToEarthquake = {
                                                navController.navigate(NavRoutes.EARTHQUAKE)
                                            },
                                            onNavigateToBasecampContact = {
                                                navController.navigate(NavRoutes.BASECAMP_CONTACT)
                                            },
                                            onNavigateToNews = {
                                                navController.navigate(NavRoutes.NEWS)
                                            },
                                            isTabActive = isMainShellActive && isPageSelected && !pagerState.isScrollInProgress,
                                            isSharedHeroSourceActive = isPageSelected
                                        )
                                    }

                                    NavRoutes.EXPLORE -> {
                                        ExploreScreen(
                                            onNavigateToMountainDetail = { mountainId ->
                                                focusManager.clearFocus(force = true)
                                                navController.navigate(NavRoutes.mountainDetail(mountainId))
                                            },
                                            isSharedHeroSourceActive = isPageSelected
                                        )
                                    }

                                    NavRoutes.TICKETS -> {
                                        TicketsScreen(
                                            onNavigateToBookingDetail = { bookingId ->
                                                navController.navigate(NavRoutes.bookingSummary(bookingId))
                                            },
                                            onNavigateToExplore = { selectMainTab(NavRoutes.EXPLORE) },
                                            onNavigateToTicketDetail = { ticketOrBookingId ->
                                                navController.navigate(NavRoutes.ticketDetail(ticketOrBookingId))
                                            },
                                            isTabActive = isMainShellActive && isPageSelected && !pagerState.isScrollInProgress
                                        )
                                    }

                                    NavRoutes.PROFILE -> {
                                        val profileViewModel: ProfileViewModel = viewModel(backStackEntry)
                                        ProfileScreen(
                                            viewModel = profileViewModel,
                                            onLogout = {
                                                mountedMainTabs = listOf(NavRoutes.HOME)
                                                programmaticJumpTargetIndex = -1
                                                scrubJob?.cancel()
                                                scrubJob = null
                                                tabScrollJob?.cancel()
                                                tabScrollJob = null
                                                pagerState.requestScrollToPage(0)
                                                sharedHeroController.clearActiveHero()
                                                onLogoutClicked()
                                                navController.navigate(NavRoutes.LOGIN) {
                                                    popUpTo(0) { inclusive = true }
                                                }
                                            },
                                            onNavigateToAdmin = {
                                                navController.navigate(NavRoutes.ADMIN_DASHBOARD)
                                            },
                                            onNavigateToBasecamp = {
                                                navController.navigate(NavRoutes.BASECAMP_DASHBOARD)
                                            },
                                            onNavigateToEditProfile = {
                                                navController.navigate(NavRoutes.EDIT_PROFILE)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            composable(NavRoutes.WEATHER) {
                WeatherScreen(onNavigateBack = { navController.popBackStack() })
            }

            composable(NavRoutes.EARTHQUAKE) {
                EarthquakeScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToMountainDetail = { mountainId ->
                        sharedHeroController.clearActiveHero()
                        navController.navigate(NavRoutes.mountainDetail(mountainId))
                    },
                    onNavigateToBasecampContact = {
                        navController.navigate(NavRoutes.BASECAMP_CONTACT)
                    }
                )
            }

            composable(NavRoutes.BASECAMP_CONTACT) {
                BasecampContactScreen(onNavigateBack = { navController.popBackStack() })
            }

            composable(NavRoutes.NEWS) {
                NewsFeedScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetail = { newsId ->
                        navController.navigate(NavRoutes.newsDetail(newsId))
                    }
                )
            }

            composable(
                route = NavRoutes.NEWS_DETAIL,
                arguments = listOf(
                    navArgument("newsId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val newsId = backStackEntry.arguments?.getString("newsId").orEmpty()
                NewsDetailScreen(
                    newsId = newsId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.EDIT_PROFILE) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    try {
                        navController.getBackStackEntry(NavRoutes.MAIN_TABS)
                    } catch (_: Exception) {
                        backStackEntry
                    }
                }
                val profileViewModel: ProfileViewModel = viewModel(parentEntry)
                EditProfileScreen(
                    viewModel = profileViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Mountain Detail Route
            composable(
                route = NavRoutes.MOUNTAIN_DETAIL,
                arguments = listOf(navArgument("mountainId") { type = NavType.StringType })
            ) { backStackEntry ->
                val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
                CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                    MountainDetailScreen(
                        mountainId = mountainId,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onScheduleSelectedForBooking = { mId, scheduleId ->
                            navController.navigate(NavRoutes.bookingForm(mId, scheduleId))
                        }
                    )
                }
            }

            // Booking Form Route
            composable(
                route = NavRoutes.BOOKING_FORM,
                arguments = listOf(
                    navArgument("mountainId") { type = NavType.StringType },
                    navArgument("scheduleId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
                val scheduleId = backStackEntry.arguments?.getString("scheduleId") ?: ""
                BookingFormScreen(
                    mountainId = mountainId,
                    scheduleId = scheduleId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onBookingSuccess = { bookingId ->
                        navController.navigate(NavRoutes.bookingSummary(bookingId)) {
                            popUpTo(NavRoutes.BOOKING_FORM) { inclusive = true }
                        }
                    }
                )
            }

            // Booking Summary Route
            composable(
                route = NavRoutes.BOOKING_SUMMARY,
                arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
            ) { backStackEntry ->
                val bookingId = backStackEntry.arguments?.getString("bookingId") ?: ""
                BookingSummaryScreen(
                    bookingId = bookingId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToPayment = { bId ->
                        navController.navigate(NavRoutes.paymentDetail(bId))
                    },
                    onNavigateToTicketsHistory = {
                        navigateToMainTab(NavRoutes.TICKETS)
                    },
                    onNavigateToTicketDetail = { ticketOrBookingId ->
                        navController.navigate(NavRoutes.ticketDetail(ticketOrBookingId))
                    }
                )
            }

            // Payment Screen Route
            composable(
                route = NavRoutes.PAYMENT_DETAIL,
                arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
            ) { backStackEntry ->
                val bookingId = backStackEntry.arguments?.getString("bookingId") ?: ""
                PaymentScreen(
                    bookingId = bookingId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onPaymentSuccessNavigateToTicket = { ticketId ->
                        navController.navigate(NavRoutes.ticketDetail(ticketId, fromPayment = true)) {
                            popUpTo(NavRoutes.BOOKING_SUMMARY) { inclusive = true }
                        }
                    },
                    onPaymentFailedNavigateToHistory = {
                        navigateToMainTab(NavRoutes.TICKETS)
                    }
                )
            }

            // Ticket Detail Route
            composable(
                route = NavRoutes.TICKET_DETAIL,
                arguments = listOf(
                    navArgument("ticketId") { type = NavType.StringType },
                    navArgument("fromPayment") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
                val fromPayment = backStackEntry.arguments?.getBoolean("fromPayment") ?: false
                TicketDetailScreen(
                    ticketId = ticketId,
                    fromPayment = fromPayment,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateHome = {
                        navigateToMainTab(NavRoutes.HOME)
                    }
                )
            }

            // ==========================================
            // Administrator Routes (Mobile Admin Panel)
            // ==========================================
            composable(NavRoutes.ADMIN_DASHBOARD) {
                AdminRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminDashboardScreen(
                        onNavigateBackToUserMode = {
                            navController.popBackStack()
                        },
                        onNavigateToMountains = {
                            navController.navigate(NavRoutes.ADMIN_MOUNTAINS)
                        },
                        onNavigateToSchedules = {
                            navController.navigate(NavRoutes.adminSchedules())
                        },
                        onNavigateToBookings = { period ->
                            navController.navigate(NavRoutes.adminBookings(period.name))
                        },
                        onNavigateToWeekend = { start, mountainId ->
                            navController.navigate(NavRoutes.adminSchedules(mountainId, start.toString()))
                        },
                        onNavigateToAddMountain = {
                            navController.navigate(NavRoutes.adminMountainForm())
                        },
                        onNavigateToAddSchedule = {
                            navController.navigate(NavRoutes.adminScheduleForm())
                        },
                        onNavigateToNotifications = {
                            navController.navigate(NavRoutes.ADMIN_NOTIFICATIONS)
                        },
                        onNavigateToUsers = {
                            navController.navigate(NavRoutes.ADMIN_USERS)
                        },
                        onNavigateToQrScanner = {
                            navController.navigate(NavRoutes.QR_SCANNER)
                        }
                    )
                }
            }

            composable(NavRoutes.ADMIN_MOUNTAINS) {
                AdminRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminMountainListScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onNavigateToAddMountain = {
                            navController.navigate(NavRoutes.adminMountainForm())
                        },
                        onNavigateToEditMountain = { mountainId ->
                            navController.navigate(NavRoutes.adminMountainForm(mountainId))
                        },
                        onNavigateToMountainSchedules = { mountainId ->
                            navController.navigate(NavRoutes.adminSchedules(mountainId))
                        }
                    )
                }
            }

            composable(
                route = NavRoutes.ADMIN_MOUNTAIN_FORM,
                arguments = listOf(
                    navArgument("mountainId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val mountainId = backStackEntry.arguments?.getString("mountainId")
                AdminRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminMountainFormScreen(
                        mountainId = mountainId,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(
                route = NavRoutes.ADMIN_SCHEDULES,
                arguments = listOf(
                    navArgument("weekendStart") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("mountainId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val mountainId = backStackEntry.arguments?.getString("mountainId")
                StaffRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminScheduleListScreen(
                        initialMountainId = mountainId,
                        initialWeekendStart = backStackEntry.arguments?.getString("weekendStart"),
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onNavigateToAddSchedule = { mId ->
                            navController.navigate(NavRoutes.adminScheduleForm(mountainId = mId))
                        },
                        onNavigateToEditSchedule = { scheduleId, mId ->
                            navController.navigate(NavRoutes.adminScheduleForm(scheduleId = scheduleId, mountainId = mId))
                        }
                    )
                }
            }

            composable(
                route = NavRoutes.ADMIN_SCHEDULE_FORM,
                arguments = listOf(
                    navArgument("scheduleId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("mountainId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getString("scheduleId")
                val mountainId = backStackEntry.arguments?.getString("mountainId")
                StaffRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminScheduleFormScreen(
                        scheduleId = scheduleId,
                        preselectedMountainId = mountainId,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(NavRoutes.ADMIN_BOOKINGS, arguments = listOf(
                navArgument("period") { type = NavType.StringType; defaultValue = "ALL" }
            )) { backStackEntry ->
                StaffRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminBookingListScreen(
                        initialPeriod = backStackEntry.arguments?.getString("period"),
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(NavRoutes.ADMIN_NOTIFICATIONS) {
                AdminRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminNotificationScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(NavRoutes.ADMIN_USERS) {
                AdminRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminUserListScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onNavigateToUserDetail = { userId ->
                            navController.navigate(NavRoutes.adminUserDetail(userId))
                        }
                    )
                }
            }

            composable(
                route = NavRoutes.ADMIN_USER_DETAIL,
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId").orEmpty()
                AdminRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    AdminUserDetailScreen(
                        userId = userId,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            // ==========================================
            // Basecamp Manager & Shared Staff Routes
            // ==========================================
            composable(NavRoutes.BASECAMP_DASHBOARD) {
                BasecampRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    BasecampDashboardScreen(
                        onNavigateBackToUserMode = {
                            navController.popBackStack()
                        },
                        onNavigateToQrScanner = {
                            navController.navigate(NavRoutes.QR_SCANNER)
                        },
                        onNavigateToBookings = { period ->
                            navController.navigate(NavRoutes.adminBookings(period.name))
                        },
                        onNavigateToSchedules = { mountainId ->
                            navController.navigate(NavRoutes.adminSchedules(mountainId = mountainId))
                        },
                        onNavigateToAddSchedule = { mountainId ->
                            navController.navigate(NavRoutes.adminScheduleForm(mountainId = mountainId))
                        },
                        onNavigateToWeekend = { start, mountainId ->
                            navController.navigate(NavRoutes.adminSchedules(mountainId, start.toString()))
                        }
                    )
                }
            }

            composable(NavRoutes.QR_SCANNER) {
                StaffRouteGuard(
                    authRepository = authRepo,
                    onDenied = {
                        if (!navController.popBackStack()) {
                            navigateToMainTab(NavRoutes.HOME)
                        }
                    }
                ) {
                    QrTicketScannerScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(NavRoutes.CALCULATOR) {
                CalculatorScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToHikingCost = {
                        navController.navigate(NavRoutes.HIKING_COST)
                    }
                )
            }

            composable(NavRoutes.HIKING_COST) {
                HikingCostScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToMountainDetail = { mountainId ->
                        sharedHeroController.clearActiveHero()
                        navController.navigate(NavRoutes.mountainDetail(mountainId))
                    }
                )
            }

            composable(NavRoutes.THERMAL_SAFETY) {
                ThermalSafetyScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(NavRoutes.HIKING_TIME) {
                HikingTimeScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
                }

                // Floating Bottom Navigation Bar (Hidden on Admin screens and sub-flows)
                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = tween(durationMillis = 300)
                    ) + fadeIn(animationSpec = tween(durationMillis = 200)),
                    exit = slideOutVertically(
                        targetOffsetY = { it },
                        animationSpec = tween(durationMillis = 250)
                    ) + fadeOut(animationSpec = tween(durationMillis = 150)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    GoSummitBottomBar(
                        selectedRoute = selectedMainTab,
                        onSelectRoute = selectMainTab,
                        hazeState = bottomBarHazeState,
                        continuousPositionProvider = {
                            (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                .coerceIn(0f, tabItems.lastIndex.toFloat())
                        },
                        onScrubStart = {
                            focusManager.clearFocus(force = true)
                            tabScrollJob?.cancel()
                            tabScrollJob = null
                            programmaticJumpTargetIndex = -1
                            val startPos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                .coerceIn(0f, tabItems.lastIndex.toFloat())
                            scrubTargetPosition = startPos
                            scrubJob?.cancel()
                            scrubJob = coroutineScope.launch {
                                pagerState.scroll(MutatePriority.UserInput) {
                                    snapshotFlow { scrubTargetPosition }
                                        .collect { targetPos ->
                                            val (page, offsetFraction) = resolvePagerPageAndOffsetFraction(
                                                continuousPosition = targetPos,
                                                pageCount = tabItems.size
                                            )
                                            with(pagerState) {
                                                updateTargetPage(page)
                                                updateCurrentPage(page, offsetFraction)
                                            }
                                        }
                                }
                            }
                        },
                        onScrubToPosition = { targetPos ->
                            scrubTargetPosition = targetPos
                        },
                        onScrubEnd = { targetIndex ->
                            animatePagerToTab(targetIndex)
                        }
                    )
                }

                // Real-time Banned / Deleted Account Session Enforcement Guard
                // Only applies to authenticated sessions (never blocks unauthenticated guest browsing).
                val activeUid = authRepo.currentUid?.takeIf { it.isNotBlank() }
                if (activeUid != null && currentRoute !in authRoutes && !isSplashVisible) {
                    val profileState by remember(activeUid) {
                        authRepo.observeUserProfile(activeUid)
                    }.collectAsState(initial = null)
                    val watchedProfile = (profileState as? Resource.Success)?.data
                    if (watchedProfile != null && (watchedProfile.isAccountBanned || watchedProfile.isAccountDeleted)) {
                        var isRefreshingStatus by remember { mutableStateOf(false) }
                        BackHandler(enabled = true) {}
                        BannedAccountLockoutOverlay(
                            profile = watchedProfile,
                            isRefreshing = isRefreshingStatus,
                            onRefreshStatus = {
                                if (!isRefreshingStatus) {
                                    isRefreshingStatus = true
                                    coroutineScope.launch {
                                        authRepo.getUserProfile(activeUid).collect { res ->
                                            if (res is Resource.Success) {
                                                AuthRepository.notifyDemoProfileChanged(res.data)
                                            }
                                            if (res !is Resource.Loading) {
                                                isRefreshingStatus = false
                                            }
                                        }
                                    }
                                }
                            },
                            onLogout = {
                                mountedMainTabs = listOf(NavRoutes.HOME)
                                programmaticJumpTargetIndex = -1
                                scrubJob?.cancel()
                                scrubJob = null
                                tabScrollJob?.cancel()
                                tabScrollJob = null
                                pagerState.requestScrollToPage(0)
                                sharedHeroController.clearActiveHero()
                                onLogoutClicked()
                                navController.navigate(NavRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdminRouteGuard(
    authRepository: AuthRepository,
    onDenied: () -> Unit,
    content: @Composable () -> Unit
) {
    ClassicSolidThemeScope {
        RoleRouteGuardContent(
            authRepository = authRepository,
            deniedTitle = "Akses Administrator Ditolak",
            deniedDescription = "Halaman ini hanya dapat diakses oleh akun administrator GoSummit yang aktif dan terotorisasi.",
            initialCheck = { authRepository.isCurrentUserAdmin() },
            profilePredicate = { p -> p.isAdmin && p.isAccountActive },
            onDenied = onDenied,
            content = content
        )
    }
}

@Composable
internal fun BasecampRouteGuard(
    authRepository: AuthRepository,
    onDenied: () -> Unit,
    content: @Composable () -> Unit
) {
    ClassicSolidThemeScope {
        RoleRouteGuardContent(
            authRepository = authRepository,
            deniedTitle = "Akses Pengelola Basecamp Ditolak",
            deniedDescription = "Halaman ini hanya dapat diakses oleh akun Pengelola Basecamp GoSummit yang aktif dan telah ditugaskan oleh Admin.",
            initialCheck = {
                val p = authRepository.getCurrentUserOperationalProfile()
                p != null && p.isAccountActive && (p.isBasecampManager || p.isAdmin)
            },
            profilePredicate = { p -> p.isAccountActive && (p.isBasecampManager || p.isAdmin) },
            onDenied = onDenied,
            content = content
        )
    }
}

@Composable
internal fun StaffRouteGuard(
    authRepository: AuthRepository,
    onDenied: () -> Unit,
    content: @Composable () -> Unit
) {
    ClassicSolidThemeScope {
        RoleRouteGuardContent(
            authRepository = authRepository,
            deniedTitle = "Akses Operasional Ditolak",
            deniedDescription = "Halaman ini hanya dapat diakses oleh Administrator atau Pengelola Basecamp GoSummit yang aktif.",
            initialCheck = { authRepository.isCurrentUserOperationalStaff() },
            profilePredicate = { p -> p.isOperationalStaff && p.isAccountActive },
            onDenied = onDenied,
            content = content
        )
    }
}

@Composable
private fun RoleRouteGuardContent(
    authRepository: AuthRepository,
    deniedTitle: String,
    deniedDescription: String,
    initialCheck: suspend () -> Boolean,
    profilePredicate: (UserProfile) -> Boolean,
    onDenied: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val currentUid = authRepository.currentUid
    var isChecking by remember(currentUid) { mutableStateOf(true) }
    var isAuthorized by remember(currentUid) { mutableStateOf(false) }

    LaunchedEffect(currentUid) {
        if (currentUid.isNullOrBlank()) {
            isAuthorized = false
            isChecking = false
            return@LaunchedEffect
        }
        isAuthorized = initialCheck()
        isChecking = false

        authRepository.observeUserProfile(currentUid).collect { res ->
            if (res is Resource.Success) {
                isAuthorized = profilePredicate(res.data)
            }
        }
    }

    when {
        isChecking -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.bg),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.skyAccent)
            }
        }
        isAuthorized -> content()
        else -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.bg)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.dangerBorder),
                    shadowElevation = if (colors.isDark) 0.dp else 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(colors.dangerBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = colors.dangerText,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = deniedTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = deniedDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onDenied,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primarySolid,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Kembali", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BannedAccountLockoutOverlay(
    profile: UserProfile,
    isRefreshing: Boolean,
    onRefreshStatus: () -> Unit,
    onLogout: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val isDeleted = profile.isAccountDeleted
    val reason = if (isDeleted) profile.deletionReason else profile.banReason

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg.copy(alpha = 0.96f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.5.dp, colors.dangerBorder),
            shadowElevation = if (colors.isDark) 0.dp else 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.dangerBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDeleted) Icons.Default.DeleteForever else Icons.Default.Block,
                        contentDescription = null,
                        tint = colors.dangerText,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = if (isDeleted) "Akun Telah Dihapus" else "Akun Anda Dibanned",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isDeleted) {
                        "Akun ini telah dinonaktifkan secara permanen oleh administrator. Anda tidak dapat mengakses fitur akun aktif."
                    } else {
                        "Akun ini sedang dibekukan oleh administrator. Seluruh akses fitur yang memerlukan akun aktif (pemesanan, pembayaran, tiket, dan ubah profil) dibatasi sampai ban dicabut."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )

                if (reason.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.dangerBg,
                        border = BorderStroke(1.dp, colors.dangerBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isDeleted) "Alasan Penghapusan" else "Alasan Pembekuan",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.dangerText
                            )
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (!isDeleted) {
                    OutlinedButton(
                        onClick = onRefreshStatus,
                        enabled = !isRefreshing,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colors.skyAccent
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = colors.skyAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Periksa Status Akun",
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                Button(
                    onClick = onLogout,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.dangerText,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Keluar dari Akun", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
