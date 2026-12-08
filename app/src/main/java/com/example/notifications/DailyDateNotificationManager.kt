package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.data.StoredAppSettings
import com.example.util.HijriDate
import com.example.util.IRAN_CITIES
import com.example.util.JalaliDate
import com.example.util.PrayerCalcMethod
import com.example.util.PrayerKey
import com.example.util.PrayerTimesCalculator
import com.example.util.SpiritualOccasions
import com.example.util.toPersianDigits
import java.util.Calendar

object DailyDateNotificationManager {
    const val CHANNEL_DAILY_DATE = "navaye_daily_date_channel"
    const val CHANNEL_ADHAN = "navaye_adhan_channel"
    const val NOTIFICATION_ID_DAILY_DATE = 1101
    const val NOTIFICATION_ID_ADHAN = 1102

    const val ACTION_REFRESH_DATE = "com.example.ACTION_REFRESH_DATE_NOTIFICATION"
    const val ACTION_TRIGGER_ADHAN = "com.example.ACTION_TRIGGER_ADHAN"
    const val EXTRA_PRAYER_TITLE = "extra_prayer_title"
    const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    const val EXTRA_CITY_NAME = "extra_city_name"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val dateChannel = NotificationChannel(
                CHANNEL_DAILY_DATE,
                "اعلان روزانه تقویم (شمسی، قمری و میلادی)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "نمایش تاریخ روز شمسی، قمری و میلادی در پنل اعلان با نشان دایره‌ای تاریخ شمسی"
                setShowBadge(false)
            }
            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN,
                "اوقات شرعی و اذان",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "یادآوری و اعلان هنگام فرا رسیدن اذان صبح، ظهر و مغرب"
                enableVibration(true)
            }
            manager.createNotificationChannel(dateChannel)
            manager.createNotificationChannel(adhanChannel)
        }
    }

    /**
     * Generates a crisp circular small notification icon containing the Solar Hijri day number.
     */
    fun createCircularDaySmallIconBitmap(jalaliDay: Int): Bitmap {
        val size = 96
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - 5f, ringPaint)

        val dayText = jalaliDay.toPersianDigits()
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = if (dayText.length >= 2) 42f else 48f
        }
        val fm = textPaint.fontMetrics
        val baseline = size / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(dayText, size / 2f, baseline, textPaint)
        return bitmap
    }

    /**
     * Generates a navy-and-gold circular large badge with Solar Hijri day and month name.
     */
    fun createCircularDayLargeIconBitmap(jalali: JalaliDate): Bitmap {
        val size = 144
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 21, 40) // DeepNavy
            style = Paint.Style.FILL
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 2f, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 208, 118) // LuminousGold
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 5f, borderPaint)

        val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 208, 118)
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 54f
        }
        canvas.drawText(jalali.day.toPersianDigits(), size / 2f, size * 0.56f, dayPaint)

        val monthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textSize = 22f
        }
        canvas.drawText(jalali.monthName, size / 2f, size * 0.80f, monthPaint)
        return bitmap
    }

    fun showOrUpdateDailyDateNotification(
        context: Context,
        settings: StoredAppSettings
    ) {
        if (!settings.dailyDateNotificationEnabled || !hasNotificationPermission(context)) {
            if (!settings.dailyDateNotificationEnabled) {
                cancelDailyDateNotification(context)
            }
            return
        }
        ensureChannels(context)

        val cal = Calendar.getInstance()
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)

        val jalali = JalaliDate.fromGregorian(gy, gm, gd)
        val hijri = HijriDate.fromGregorian(gy, gm, gd, settings.hijriOffsetDays)
        val weekday = JalaliDate.WEEKDAY_NAMES_FULL[JalaliDate.weekdayIndexOf(cal)]
        val gregorianFa = JalaliDate.formatGregorianFa(gy, gm, gd)

        val city = IRAN_CITIES.firstOrNull { it.id == settings.selectedCityId } ?: IRAN_CITIES.first()
        val prayerTimes = PrayerTimesCalculator.calculate(gy, gm, gd, city, settings.prayerCalcMethod)
        val nextAdhan = prayerTimes.nextAdhanInfo(cal)
        val occasions = SpiritualOccasions.getOccasionsForDate(jalali, hijri)

        val title = "$weekday ${jalali.formatFullPersian()}"
        val summaryLine = "قمری: ${hijri.formatFullPersian()}  •  میلادی: $gregorianFa"
        val bigText = buildString {
            append(summaryLine)
            append("\nافق ${city.nameFa} • ${nextAdhan.key.titleFa}: ${nextAdhan.timeTextFa}")
            if (occasions.isNotEmpty()) {
                append("\nمناسبت: ")
                append(occasions.joinToString(" | ") { it.title })
            }
        }

        val smallIconBitmap = createCircularDaySmallIconBitmap(jalali.day)
        val largeIconBitmap = createCircularDayLargeIconBitmap(jalali)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY_DATE)
            .setSmallIcon(IconCompat.createWithBitmap(smallIconBitmap))
            .setLargeIcon(largeIconBitmap)
            .setContentTitle(title)
            .setContentText(summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setOngoing(settings.dailyDateNotificationOngoing)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DAILY_DATE, notification)
        } catch (_: SecurityException) {
            // Ignored if permission was revoked
        }
    }

    fun cancelDailyDateNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_DAILY_DATE)
    }

    fun showAdhanNotification(
        context: Context,
        prayerTitle: String,
        prayerTime: String,
        cityName: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val jalali = JalaliDate.today()
        val smallIconBitmap = createCircularDaySmallIconBitmap(jalali.day)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            101,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ADHAN)
            .setSmallIcon(IconCompat.createWithBitmap(smallIconBitmap))
            .setContentTitle("$prayerTitle به افق $cityName")
            .setContentText("اکنون وقت $prayerTitle ($prayerTime) است — نوای آرامش")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_ADHAN, notification)
        } catch (_: SecurityException) {
        }
    }

    fun scheduleDailyRefreshAndAdhans(context: Context, settings: StoredAppSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 1. Daily midnight refresh for date notification
        val midnightIntent = Intent(context, DailyDateBroadcastReceiver::class.java).apply {
            action = ACTION_REFRESH_DATE
        }
        val midnightPi = PendingIntent.getBroadcast(
            context,
            200,
            midnightIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val midnightCal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            midnightCal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            midnightPi
        )

        // 2. Schedule next enabled Adhans using standard inexact alarms (Play-compliant)
        val city = IRAN_CITIES.firstOrNull { it.id == settings.selectedCityId } ?: IRAN_CITIES.first()
        val times = PrayerTimesCalculator.calculateToday(city, settings.prayerCalcMethod)
        val now = Calendar.getInstance()

        val adhanSlots = listOf(
            Triple(PrayerKey.FAJR, settings.adhanFajrEnabled, 201),
            Triple(PrayerKey.DHUHR, settings.adhanDhuhrEnabled, 202),
            Triple(PrayerKey.MAGHRIB, settings.adhanMaghribEnabled, 203)
        )

        adhanSlots.forEach { (key, enabled, reqCode) ->
            val mins = times.minutesFor(key)
            val intent = Intent(context, DailyDateBroadcastReceiver::class.java).apply {
                action = ACTION_TRIGGER_ADHAN
                putExtra(EXTRA_PRAYER_TITLE, key.titleFa)
                putExtra(EXTRA_PRAYER_TIME, times.formatTime(key))
                putExtra(EXTRA_CITY_NAME, city.nameFa)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (enabled && hasNotificationPermission(context)) {
                val targetCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, mins / 60)
                    set(Calendar.MINUTE, mins % 60)
                    set(Calendar.SECOND, 0)
                    if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
                }
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetCal.timeInMillis,
                    pi
                )
            } else {
                alarmManager.cancel(pi)
            }
        }
    }
}
