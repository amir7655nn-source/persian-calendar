package com.jalali.calendarwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate

/** ویجت کوچک ۲×۱: تاریخ امروز به شمسی (جای ویجت ساعت). */
class DateWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) render(context, manager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, DateWidgetProvider::class.java))
                for (id in ids) render(context, mgr, id)
            }
        }
    }

    private fun render(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val g = LocalDate.now()
        val j = Jalali.fromGregorian(g)
        val weekday = Jalali.weekdayNames[Jalali.weekdayIndex(g)]

        val views = RemoteViews(context.packageName, R.layout.widget_date)
        views.setTextViewText(R.id.date_big, "${Jalali.digits(j.day)} ${Jalali.monthNames[j.month - 1]}")
        views.setTextViewText(R.id.date_small, "$weekday ${Jalali.digits(j.year)}")

        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.date_root, open)

        manager.updateAppWidget(widgetId, views)
    }
}
