package com.example.gosummit.core.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context

object TicketWidgetPinHelper {

    fun isPinSupported(context: Context): Boolean {
        return try {
            AppWidgetManager.getInstance(context.applicationContext).isRequestPinAppWidgetSupported
        } catch (_: Throwable) {
            false
        }
    }

    fun hasActiveWidgets(context: Context): Boolean {
        return try {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val provider = ComponentName(appContext, SummitTicketWidgetProvider::class.java)
            manager.getAppWidgetIds(provider).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }

    fun requestPinWidget(context: Context): Boolean {
        return try {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(appContext, SummitTicketWidgetProvider::class.java)
            manager.requestPinAppWidget(provider, null, null)
        } catch (_: Throwable) {
            false
        }
    }
}

