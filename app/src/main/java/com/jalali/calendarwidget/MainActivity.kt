package com.jalali.calendarwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val todayG = LocalDate.now()
        val j = Jalali.fromGregorian(todayG)
        val weekday = Jalali.weekdayNames[Jalali.weekdayIndex(todayG)]
        findViewById<TextView>(R.id.today).text =
            "$weekday ${Jalali.digits(j.day)} ${Jalali.monthNames[j.month - 1]} ${Jalali.digits(j.year)}"

        findViewById<Button>(R.id.add_date_widget).setOnClickListener {
            pin(ComponentName(this, DateWidgetProvider::class.java))
        }
        findViewById<Button>(R.id.add_widget).setOnClickListener {
            pin(ComponentName(this, CalendarWidgetProvider::class.java))
        }
    }

    private fun pin(provider: ComponentName) {
        val mgr = AppWidgetManager.getInstance(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && mgr.isRequestPinAppWidgetSupported) {
            mgr.requestPinAppWidget(provider, null, null)
        } else {
            Toast.makeText(
                this,
                "روی صفحه اصلی نگه دار ← ویجت‌ها ← تقویم شمسی",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
