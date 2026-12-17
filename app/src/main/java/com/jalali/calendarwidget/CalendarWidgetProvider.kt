package com.jalali.calendarwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import java.time.LocalDate

class CalendarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) render(context, manager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_PREV, ACTION_NEXT, ACTION_RESET -> {
                val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return
                val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                val cur = prefs.getInt("offset_$id", 0)
                val next = when (intent.action) {
                    ACTION_PREV -> cur - 1
                    ACTION_NEXT -> cur + 1
                    else -> 0
                }
                prefs.edit().putInt("offset_$id", next).apply()
                render(context, AppWidgetManager.getInstance(context), id)
            }
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                // با عوض شدن روز، به ماه جاری برگرد
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, CalendarWidgetProvider::class.java))
                for (id in ids) render(context, mgr, id)
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val edit = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        for (id in appWidgetIds) edit.remove("offset_$id")
        edit.apply()
    }

    private fun render(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val offset = prefs.getInt("offset_$widgetId", 0)

        val todayG = LocalDate.now()
        val today = Jalali.fromGregorian(todayG)

        val total = today.year * 12 + (today.month - 1) + offset
        val year = total / 12
        val month = total % 12 + 1

        val views = RemoteViews(context.packageName, R.layout.widget_calendar)

        views.setTextViewText(R.id.title, "${Jalali.monthNames[month - 1]} ${Jalali.digits(year)}")

        val firstG = Jalali.toGregorian(year, month, 1)
        val length = Jalali.monthLength(year, month)
        val lastG = firstG.plusDays((length - 1).toLong())
        views.setTextViewText(R.id.subtitle, gregorianRange(firstG, lastG))

        val startCol = Jalali.weekdayIndex(firstG)

        for (i in 0 until 42) {
            val r = i / 7
            val c = i % 7
            val id = cellId(r, c)
            val day = i - startCol + 1
            if (day in 1..length) {
                views.setTextViewText(id, Jalali.digits(day))
                val isToday = offset == 0 && day == today.day
                when {
                    isToday -> {
                        views.setTextColor(id, Color.WHITE)
                        views.setInt(id, "setBackgroundResource", R.drawable.today_bg)
                    }
                    c == 6 -> {
                        views.setTextColor(id, Color.parseColor("#FF6B6B"))
                        views.setInt(id, "setBackgroundResource", 0)
                    }
                    else -> {
                        views.setTextColor(id, Color.WHITE)
                        views.setInt(id, "setBackgroundResource", 0)
                    }
                }
            } else {
                views.setTextViewText(id, "")
                views.setInt(id, "setBackgroundResource", 0)
            }
        }

        views.setOnClickPendingIntent(R.id.btn_prev, actionIntent(context, widgetId, ACTION_PREV, 0))
        views.setOnClickPendingIntent(R.id.btn_next, actionIntent(context, widgetId, ACTION_NEXT, 1))
        views.setOnClickPendingIntent(R.id.title_box, actionIntent(context, widgetId, ACTION_RESET, 2))

        manager.updateAppWidget(widgetId, views)
    }

    private fun gregorianRange(a: LocalDate, b: LocalDate): String {
        val first = "${Jalali.gregorianMonthNames[a.monthValue - 1]} ${Jalali.digits(a.year)}"
        if (a.year == b.year && a.monthValue == b.monthValue) return first
        val second = "${Jalali.gregorianMonthNames[b.monthValue - 1]} ${Jalali.digits(b.year)}"
        return "$first – $second"
    }

    private fun actionIntent(context: Context, widgetId: Int, action: String, slot: Int): PendingIntent {
        val intent = Intent(context, CalendarWidgetProvider::class.java).apply {
            this.action = action
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        }
        return PendingIntent.getBroadcast(
            context, widgetId * 3 + slot, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cellId(r: Int, c: Int): Int = IDS[r][c]

    companion object {
        const val PREFS = "calendar_widget"
        const val ACTION_PREV = "com.jalali.calendarwidget.PREV"
        const val ACTION_NEXT = "com.jalali.calendarwidget.NEXT"
        const val ACTION_RESET = "com.jalali.calendarwidget.RESET"

        private val IDS: Array<IntArray> = arrayOf(
            intArrayOf(R.id.day_0_0, R.id.day_0_1, R.id.day_0_2, R.id.day_0_3, R.id.day_0_4, R.id.day_0_5, R.id.day_0_6),
            intArrayOf(R.id.day_1_0, R.id.day_1_1, R.id.day_1_2, R.id.day_1_3, R.id.day_1_4, R.id.day_1_5, R.id.day_1_6),
            intArrayOf(R.id.day_2_0, R.id.day_2_1, R.id.day_2_2, R.id.day_2_3, R.id.day_2_4, R.id.day_2_5, R.id.day_2_6),
            intArrayOf(R.id.day_3_0, R.id.day_3_1, R.id.day_3_2, R.id.day_3_3, R.id.day_3_4, R.id.day_3_5, R.id.day_3_6),
            intArrayOf(R.id.day_4_0, R.id.day_4_1, R.id.day_4_2, R.id.day_4_3, R.id.day_4_4, R.id.day_4_5, R.id.day_4_6),
            intArrayOf(R.id.day_5_0, R.id.day_5_1, R.id.day_5_2, R.id.day_5_3, R.id.day_5_4, R.id.day_5_5, R.id.day_5_6)
        )
    }
}
