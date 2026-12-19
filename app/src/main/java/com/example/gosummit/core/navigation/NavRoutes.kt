package com.example.gosummit.core.navigation

object NavRoutes {
    // Splash Route
    const val SPLASH = "splash"

    // Auth Routes
    const val AUTH_GRAPH = "auth_graph"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"

    // Main Graph & Bottom Nav Tabs
    const val MAIN_GRAPH = "main_graph"
    const val MAIN_TABS = "main_tabs"
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val TICKETS = "tickets"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"

    // Detail & Flow Routes
    const val MOUNTAIN_DETAIL = "mountain_detail/{mountainId}"
    fun mountainDetail(mountainId: String) = "mountain_detail/$mountainId"

    const val BOOKING_FORM = "booking_form/{mountainId}/{scheduleId}"
    fun bookingForm(mountainId: String, scheduleId: String) = "booking_form/$mountainId/$scheduleId"

    const val BOOKING_SUMMARY = "booking_summary/{bookingId}"
    fun bookingSummary(bookingId: String) = "booking_summary/$bookingId"

    const val PAYMENT_DETAIL = "payment_detail/{bookingId}"
    fun paymentDetail(bookingId: String) = "payment_detail/$bookingId"

    const val TICKET_DETAIL = "ticket_detail/{ticketId}?fromPayment={fromPayment}"
    fun ticketDetail(ticketId: String, fromPayment: Boolean = false) =
        "ticket_detail/$ticketId?fromPayment=$fromPayment"

    // Utility Routes
    const val CALCULATOR = "calculator"
    const val HIKING_COST = "hiking_cost"
    const val THERMAL_SAFETY = "thermal_safety"
    const val HIKING_TIME = "hiking_time"
    const val WEATHER = "weather"
    const val EARTHQUAKE = "earthquake"
    const val BASECAMP_CONTACT = "basecamp_contact"
    const val NEWS = "news"
    const val NEWS_DETAIL = "news_detail/{newsId}"
    fun newsDetail(newsId: String) = "news_detail/$newsId"

    // Admin Routes
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_MOUNTAINS = "admin_mountains"
    const val ADMIN_MOUNTAIN_FORM = "admin_mountain_form?mountainId={mountainId}"
    fun adminMountainForm(mountainId: String? = null) =
        if (mountainId.isNullOrEmpty()) "admin_mountain_form" else "admin_mountain_form?mountainId=$mountainId"

    const val ADMIN_SCHEDULES = "admin_schedules?mountainId={mountainId}&weekendStart={weekendStart}"
    fun adminSchedules(mountainId: String? = null, weekendStart: String? = null): String {
        val params = mutableListOf<String>()
        if (!mountainId.isNullOrEmpty()) params.add("mountainId=${android.net.Uri.encode(mountainId)}")
        if (!weekendStart.isNullOrEmpty()) params.add("weekendStart=$weekendStart")
        return "admin_schedules" + if (params.isEmpty()) "" else "?${params.joinToString("&")}"
    }

    const val ADMIN_SCHEDULE_FORM = "admin_schedule_form?scheduleId={scheduleId}&mountainId={mountainId}"
    fun adminScheduleForm(scheduleId: String? = null, mountainId: String? = null): String {
        val params = mutableListOf<String>()
        if (!scheduleId.isNullOrEmpty()) params.add("scheduleId=$scheduleId")
        if (!mountainId.isNullOrEmpty()) params.add("mountainId=$mountainId")
        return if (params.isEmpty()) "admin_schedule_form" else "admin_schedule_form?${params.joinToString("&")}"
    }

    const val ADMIN_BOOKINGS = "admin_bookings?period={period}"
    fun adminBookings(period: String = "ALL") = "admin_bookings?period=$period"
    const val ADMIN_NOTIFICATIONS = "admin_notifications"
    const val ADMIN_USERS = "admin_users"
    const val ADMIN_USER_DETAIL = "admin_user_detail/{userId}"
    fun adminUserDetail(userId: String) = "admin_user_detail/${android.net.Uri.encode(userId)}"

    // Basecamp Manager & Shared Staff Operational Routes
    const val BASECAMP_DASHBOARD = "basecamp_dashboard"
    const val QR_SCANNER = "staff_qr_scanner"
}
