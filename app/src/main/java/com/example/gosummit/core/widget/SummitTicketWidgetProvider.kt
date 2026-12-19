package com.example.gosummit.core.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import com.example.gosummit.MainActivity
import com.example.gosummit.R
import com.example.gosummit.core.common.AppDispatchers
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.ui.theme.ThemeManager
import com.example.gosummit.ui.theme.resolveIsDarkTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale

data class WidgetNavAction(
    val action: String,
    val ticketId: String = ""
)

enum class WidgetCountdownMode {
    COUNTDOWN,
    TODAY,
    SCHEDULED
}

data class WidgetRenderModel(
    val shortCode: String,
    val originCode: String,
    val destCode: String,
    val elevationText: String,
    val routeSubtitle: String,
    val hBadgeText: String,
    val countdownMode: WidgetCountdownMode,
    val daysText: String,
    val hoursText: String,
    val minutesText: String,
    val extraDateText: String,
    val extraPaxText: String,
    val extraHikerText: String
)

object SummitWidgetRenderHelper {

    const val EXTRA_DETAILS_MIN_HEIGHT_DP = 180

    fun shouldShowExtraDetails(minHeightDp: Int): Boolean {
        return minHeightDp >= EXTRA_DETAILS_MIN_HEIGHT_DP
    }

    fun buildRenderModel(
        snapshot: WidgetTicketSnapshot,
        countdown: ClimbingCountdown?
    ): WidgetRenderModel {
        val shortCode = if (snapshot.ticketCode.isNotBlank()) {
            "#${snapshot.ticketCode.substringAfterLast("-").uppercase(Locale.ROOT)}"
        } else {
            ClimbingCountdownHelper.formatShortCode(snapshot.bookingId, "")
        }

        val routeInfo = OriginPostCatalog.resolveDestinationRoute(
            mountainName = snapshot.mountainName,
            elevationMeters = snapshot.elevationMeters
        )
        val origin = OriginPostCatalog.resolveOriginPost(
            mountainName = snapshot.mountainName,
            storedCode = snapshot.originPostCode,
            storedName = snapshot.originPostName,
            storedGate = snapshot.originGate
        )

        val elevationText = if (routeInfo.elevationMeters > 0) {
            " • ${routeInfo.elevationBadge}"
        } else {
            ""
        }
        val routeSubtitle = "${origin.name} • ${routeInfo.shortName} • ${origin.gate}"

        val hBadgeText: String
        val mode: WidgetCountdownMode
        var daysText = "00"
        var hoursText = "00"
        var minutesText = "00"

        when {
            countdown == null -> {
                hBadgeText = "TERJADWAL"
                mode = WidgetCountdownMode.SCHEDULED
            }
            countdown.isToday -> {
                hBadgeText = "HARI INI"
                mode = WidgetCountdownMode.TODAY
            }
            else -> {
                hBadgeText = if (countdown.days > 0) "H-${countdown.days} Hari" else "HARI INI"
                mode = WidgetCountdownMode.COUNTDOWN
                daysText = String.format(Locale.US, "%02d", countdown.days)
                hoursText = String.format(Locale.US, "%02d", countdown.hours)
                minutesText = String.format(Locale.US, "%02d", countdown.minutes)
            }
        }

        return WidgetRenderModel(
            shortCode = shortCode,
            originCode = origin.code,
            destCode = routeInfo.code,
            elevationText = elevationText,
            routeSubtitle = routeSubtitle,
            hBadgeText = hBadgeText,
            countdownMode = mode,
            daysText = daysText,
            hoursText = hoursText,
            minutesText = minutesText,
            extraDateText = OriginPostCatalog.formatTelemetryDate(snapshot.climbingDate),
            extraPaxText = OriginPostCatalog.formatPaxLabel(snapshot.ticketQuantity),
            extraHikerText = snapshot.hikerName.ifBlank { "Pendaki" }
        )
    }
}

private data class WidgetThemePalette(
    val containerBgRes: Int,
    val countdownContainerBgRes: Int,
    val countdownBoxBgRes: Int,
    val badgeGreenBgRes: Int,
    val iconContainerBgRes: Int,
    val emptyTerrainIconRes: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val textMuted: Int,
    val accentBlue: Int,
    val badgeGreenText: Int
)

private val DarkWidgetPalette = WidgetThemePalette(
    containerBgRes = R.drawable.bg_widget_container_dark,
    countdownContainerBgRes = R.drawable.bg_widget_countdown_container_dark,
    countdownBoxBgRes = R.drawable.bg_widget_countdown_box_dark,
    badgeGreenBgRes = R.drawable.bg_widget_badge_green_dark,
    iconContainerBgRes = R.drawable.bg_widget_icon_container_dark,
    emptyTerrainIconRes = R.drawable.ic_widget_terrain_dark,
    textPrimary = 0xFFF8FAFC.toInt(),
    textSecondary = 0xFF94A3B8.toInt(),
    textMuted = 0xFF64748B.toInt(),
    accentBlue = 0xFF60A5FA.toInt(),
    badgeGreenText = 0xFF34D399.toInt()
)

private val LightWidgetPalette = WidgetThemePalette(
    containerBgRes = R.drawable.bg_widget_container_light,
    countdownContainerBgRes = R.drawable.bg_widget_countdown_container_light,
    countdownBoxBgRes = R.drawable.bg_widget_countdown_box_light,
    badgeGreenBgRes = R.drawable.bg_widget_badge_green_light,
    iconContainerBgRes = R.drawable.bg_widget_icon_container_light,
    emptyTerrainIconRes = R.drawable.ic_widget_terrain_light,
    textPrimary = 0xFF0F172A.toInt(),
    textSecondary = 0xFF475569.toInt(),
    textMuted = 0xFF64748B.toInt(),
    accentBlue = 0xFF1D4ED8.toInt(),
    badgeGreenText = 0xFF047857.toInt()
)

class SummitTicketWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        TicketWidgetUpdateWorker.schedulePeriodicUpdate(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        TicketWidgetUpdateWorker.cancelPeriodicUpdate(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        TicketWidgetUpdateWorker.schedulePeriodicUpdate(context)
        appWidgetIds.forEach { appWidgetId ->
            updateSingleWidget(context, appWidgetManager, appWidgetId, null)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateSingleWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            updateAllWidgets(context)
            TicketWidgetUpdateWorker.enqueueImmediateSync(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.gosummit.action.REFRESH_TICKET_WIDGET"
        const val EXTRA_WIDGET_ACTION = "extra_gosummit_widget_action"
        const val EXTRA_WIDGET_TICKET_ID = "extra_gosummit_widget_ticket_id"
        const val ACTION_OPEN_TICKET = "open_ticket"
        const val ACTION_OPEN_EXPLORE = "open_explore"

        fun extractNavAction(intent: Intent?): WidgetNavAction? {
            if (intent == null) return null
            val action = intent.getStringExtra(EXTRA_WIDGET_ACTION) ?: return null
            val ticketId = intent.getStringExtra(EXTRA_WIDGET_TICKET_ID).orEmpty()
            return WidgetNavAction(action = action, ticketId = ticketId)
        }

        fun clearNavExtras(intent: Intent?) {
            intent?.removeExtra(EXTRA_WIDGET_ACTION)
            intent?.removeExtra(EXTRA_WIDGET_TICKET_ID)
        }

        private val widgetScope = CoroutineScope(SupervisorJob())
        private val widgetUpdateLock = Any()

        @Volatile
        private var lastAppliedDarkTheme: Boolean? = null

        fun updateAllWidgetsAsync(context: Context, onlyIfThemeChanged: Boolean = false) {
            val appContext = context.applicationContext
            widgetScope.launch(AppDispatchers.io) {
                if (onlyIfThemeChanged) {
                    val resolvedDark = resolveWidgetIsDark(appContext)
                    if (lastAppliedDarkTheme == resolvedDark) {
                        return@launch
                    }
                }
                updateAllWidgets(appContext)
            }
        }

        fun updateAllWidgets(context: Context) {
            val appContext = context.applicationContext
            synchronized(widgetUpdateLock) {
                val resolvedDark = resolveWidgetIsDark(appContext)
                lastAppliedDarkTheme = resolvedDark

                val manager = AppWidgetManager.getInstance(appContext)
                val componentName = ComponentName(appContext, SummitTicketWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(componentName)
                if (ids.isEmpty()) return

                ids.forEach { id ->
                    updateSingleWidget(appContext, manager, id, null)
                }
            }
        }

        private fun resolveWidgetIsDark(context: Context): Boolean {
            val mode = ThemeManager.getCurrentMode(context)
            val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val systemIsDark = nightMask == Configuration.UI_MODE_NIGHT_YES
            return resolveIsDarkTheme(mode, systemIsDark)
        }

        private fun resolveMinHeightDp(
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            overrideOptions: Bundle?
        ): Int {
            val options = overrideOptions ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            if (minHeight > 0) return minHeight
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                @Suppress("DEPRECATION")
                val sizes = options.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
                val sizeMin = sizes?.minOfOrNull { it.height }?.toInt() ?: 0
                if (sizeMin > 0) return sizeMin
            }
            return 0
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            overrideOptions: Bundle?
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_summit_ticket)
            val snapshot = TicketWidgetPrefs.getActiveTicket(context)
            val countdown = snapshot?.let { ClimbingCountdownHelper.calculate(it.climbingDate) }
            val palette = if (resolveWidgetIsDark(context)) DarkWidgetPalette else LightWidgetPalette
            val showExtraDetails = SummitWidgetRenderHelper.shouldShowExtraDetails(
                resolveMinHeightDp(appWidgetManager, appWidgetId, overrideOptions)
            )

            // Apply Profile-driven theme to root card
            views.setInt(R.id.widget_root, "setBackgroundResource", palette.containerBgRes)

            val refreshIntent = Intent(context, SummitTicketWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                9101,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (snapshot == null || countdown?.isPast == true) {
                views.setViewVisibility(R.id.layout_active_ticket, View.GONE)
                views.setViewVisibility(R.id.layout_empty_ticket, View.VISIBLE)

                views.setInt(R.id.frame_empty_icon, "setBackgroundResource", palette.iconContainerBgRes)
                views.setImageViewResource(R.id.iv_empty_terrain, palette.emptyTerrainIconRes)
                views.setTextColor(R.id.tv_empty_title, palette.textPrimary)
                views.setTextColor(R.id.tv_empty_subtitle, palette.textSecondary)

                val explorePendingIntent = createLaunchIntent(
                    context = context,
                    requestCode = 9102,
                    action = ACTION_OPEN_EXPLORE,
                    ticketId = ""
                )
                views.setOnClickPendingIntent(R.id.btn_widget_explore, explorePendingIntent)
                views.setOnClickPendingIntent(R.id.layout_empty_ticket, explorePendingIntent)
                views.setOnClickPendingIntent(R.id.btn_widget_empty_refresh, refreshPendingIntent)
            } else {
                views.setViewVisibility(R.id.layout_active_ticket, View.VISIBLE)
                views.setViewVisibility(R.id.layout_empty_ticket, View.GONE)

                val model = SummitWidgetRenderHelper.buildRenderModel(snapshot, countdown)

                // Theme surfaces
                views.setInt(R.id.tv_widget_h_badge, "setBackgroundResource", palette.badgeGreenBgRes)
                views.setInt(R.id.layout_countdown_matrix, "setBackgroundResource", palette.countdownContainerBgRes)
                views.setInt(R.id.box_widget_days, "setBackgroundResource", palette.countdownBoxBgRes)
                views.setInt(R.id.box_widget_hours, "setBackgroundResource", palette.countdownBoxBgRes)
                views.setInt(R.id.box_widget_minutes, "setBackgroundResource", palette.countdownBoxBgRes)
                views.setInt(R.id.layout_today_banner, "setBackgroundResource", palette.badgeGreenBgRes)
                views.setInt(R.id.layout_scheduled_banner, "setBackgroundResource", palette.countdownContainerBgRes)
                views.setInt(R.id.layout_widget_extra_details, "setBackgroundResource", palette.countdownContainerBgRes)

                // Theme text colors
                views.setTextColor(R.id.tv_widget_origin_code, palette.textPrimary)
                views.setTextColor(R.id.tv_widget_dest_code, palette.textPrimary)
                views.setTextColor(R.id.tv_widget_route_arrow, palette.accentBlue)
                views.setTextColor(R.id.tv_widget_elevation, palette.accentBlue)
                views.setTextColor(R.id.tv_widget_route_subtitle, palette.textSecondary)
                views.setTextColor(R.id.tv_widget_h_badge, palette.badgeGreenText)

                views.setTextColor(R.id.tv_widget_days, palette.accentBlue)
                views.setTextColor(R.id.tv_widget_hours, palette.accentBlue)
                views.setTextColor(R.id.tv_widget_minutes, palette.accentBlue)
                views.setTextColor(R.id.tv_widget_colon_1, palette.accentBlue)
                views.setTextColor(R.id.tv_widget_colon_2, palette.accentBlue)
                views.setTextColor(R.id.tv_widget_label_days, palette.textMuted)
                views.setTextColor(R.id.tv_widget_label_hours, palette.textMuted)
                views.setTextColor(R.id.tv_widget_label_minutes, palette.textMuted)
                views.setTextColor(R.id.tv_widget_today_title, palette.badgeGreenText)
                views.setTextColor(R.id.tv_widget_scheduled_title, palette.textSecondary)

                views.setTextColor(R.id.tv_widget_extra_label_date, palette.textMuted)
                views.setTextColor(R.id.tv_widget_extra_label_pax, palette.textMuted)
                views.setTextColor(R.id.tv_widget_extra_label_hiker, palette.textMuted)
                views.setTextColor(R.id.tv_widget_extra_date, palette.textPrimary)
                views.setTextColor(R.id.tv_widget_extra_pax, palette.textPrimary)
                views.setTextColor(R.id.tv_widget_extra_hiker, palette.textPrimary)

                // Bind data
                views.setTextViewText(R.id.tv_widget_booking_code, model.shortCode)
                views.setTextViewText(R.id.tv_widget_origin_code, model.originCode)
                views.setTextViewText(R.id.tv_widget_dest_code, model.destCode)
                views.setTextViewText(R.id.tv_widget_elevation, model.elevationText)
                views.setTextViewText(R.id.tv_widget_route_subtitle, model.routeSubtitle)
                views.setTextViewText(R.id.tv_widget_h_badge, model.hBadgeText)

                views.setViewVisibility(
                    R.id.tv_widget_elevation,
                    if (model.elevationText.isNotEmpty()) View.VISIBLE else View.GONE
                )

                when (model.countdownMode) {
                    WidgetCountdownMode.COUNTDOWN -> {
                        views.setViewVisibility(R.id.layout_countdown_matrix, View.VISIBLE)
                        views.setViewVisibility(R.id.layout_today_banner, View.GONE)
                        views.setViewVisibility(R.id.layout_scheduled_banner, View.GONE)
                        views.setTextViewText(R.id.tv_widget_days, model.daysText)
                        views.setTextViewText(R.id.tv_widget_hours, model.hoursText)
                        views.setTextViewText(R.id.tv_widget_minutes, model.minutesText)
                        views.setInt(R.id.btn_widget_open_ticket, "setBackgroundResource", R.drawable.bg_widget_cta_blue)
                    }
                    WidgetCountdownMode.TODAY -> {
                        views.setViewVisibility(R.id.layout_countdown_matrix, View.GONE)
                        views.setViewVisibility(R.id.layout_today_banner, View.VISIBLE)
                        views.setViewVisibility(R.id.layout_scheduled_banner, View.GONE)
                        views.setInt(R.id.btn_widget_open_ticket, "setBackgroundResource", R.drawable.bg_widget_cta_green)
                    }
                    WidgetCountdownMode.SCHEDULED -> {
                        views.setViewVisibility(R.id.layout_countdown_matrix, View.GONE)
                        views.setViewVisibility(R.id.layout_today_banner, View.GONE)
                        views.setViewVisibility(R.id.layout_scheduled_banner, View.VISIBLE)
                        views.setInt(R.id.btn_widget_open_ticket, "setBackgroundResource", R.drawable.bg_widget_cta_blue)
                    }
                }

                // Responsive 4x3 extra details telemetry strip
                views.setViewVisibility(
                    R.id.layout_widget_extra_details,
                    if (showExtraDetails) View.VISIBLE else View.GONE
                )
                if (showExtraDetails) {
                    views.setTextViewText(R.id.tv_widget_extra_date, model.extraDateText)
                    views.setTextViewText(R.id.tv_widget_extra_pax, model.extraPaxText)
                    views.setTextViewText(R.id.tv_widget_extra_hiker, model.extraHikerText)
                }

                val openTicketIntent = createLaunchIntent(
                    context = context,
                    requestCode = 9103,
                    action = ACTION_OPEN_TICKET,
                    ticketId = snapshot.navigationTicketId
                )
                views.setOnClickPendingIntent(R.id.btn_widget_open_ticket, openTicketIntent)
                views.setOnClickPendingIntent(R.id.layout_active_ticket, openTicketIntent)
                views.setOnClickPendingIntent(R.id.btn_widget_refresh, refreshPendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun createLaunchIntent(
            context: Context,
            requestCode: Int,
            action: String,
            ticketId: String
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_WIDGET_ACTION, action)
                if (ticketId.isNotBlank()) {
                    putExtra(EXTRA_WIDGET_TICKET_ID, ticketId)
                }
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
