package com.example.util

import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class IranianCity(
    val id: String,
    val nameFa: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneHours: Double = 3.5
)

val IRAN_CITIES = listOf(
    IranianCity("tehran", "تهران", 35.6892, 51.3890),
    IranianCity("mashhad", "مشهد", 36.2605, 59.6168),
    IranianCity("qom", "قم", 34.6416, 50.8746),
    IranianCity("isfahan", "اصفهان", 32.6546, 51.6680),
    IranianCity("shiraz", "شیراز", 29.5918, 52.5837),
    IranianCity("tabriz", "تبریز", 38.0962, 46.2738),
    IranianCity("ahvaz", "اهواز", 31.3183, 48.6706),
    IranianCity("rasht", "رشت", 37.2808, 49.5832),
    IranianCity("karaj", "کرج", 35.8400, 50.9391),
    IranianCity("kerman", "کرمان", 30.2839, 57.0834),
    IranianCity("yazd", "یزد", 31.8974, 54.3569),
    IranianCity("urmia", "ارومیه", 37.5527, 45.0761),
    IranianCity("hamedan", "همدان", 34.7989, 48.5150),
    IranianCity("bandar_abbas", "بندرعباس", 27.1832, 56.2666),
    IranianCity("zahedan", "زاهدان", 29.4963, 60.8629),
    IranianCity("sari", "ساری", 36.5659, 53.0586),
    IranianCity("ardabil", "اردبیل", 38.2498, 48.2933),
    IranianCity("kermanshah", "کرمانشاه", 34.3142, 47.0650)
)

enum class PrayerCalcMethod(
    val titleFa: String,
    val fajrAngle: Double,
    val maghribAngle: Double,
    val ishaAngle: Double,
    val useMaghribMinutes: Boolean = false,
    val maghribMinutesAfterSunset: Double = 0.0
) {
    TEHRAN_GEOPHYSICS(
        titleFa = "موسسه ژئوفیزیک دانشگاه تهران (شیعه)",
        fajrAngle = 17.7,
        maghribAngle = 4.5,
        ishaAngle = 14.0
    ),
    LEVA_QOM(
        titleFa = "موسسه لواء قم (شیعه)",
        fajrAngle = 16.0,
        maghribAngle = 4.0,
        ishaAngle = 14.0
    ),
        MWL_SUNNI(
        titleFa = "رابطه العالم الاسلامی (اهل سنت)",
        fajrAngle = 18.0,
        maghribAngle = 0.833,
        ishaAngle = 17.0,
        useMaghribMinutes = true,
        maghribMinutesAfterSunset = 2.0
    )
}

enum class PrayerKey(val titleFa: String, val isMainAdhan: Boolean) {
    FAJR("اذان صبح", true),
    SUNRISE("طلوع آفتاب", false),
    DHUHR("اذان ظهر", true),
    ASR("نماز عصر", false),
    SUNSET("غروب آفتاب", false),
    MAGHRIB("اذان مغرب", true),
    ISHA("نماز عشا", false),
    MIDNIGHT("نیمه‌شب شرعی", false)
}

data class DailyPrayerTimes(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val sunsetMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
    val midnightMinutes: Int
) {
    fun minutesFor(key: PrayerKey): Int = when (key) {
        PrayerKey.FAJR -> fajrMinutes
        PrayerKey.SUNRISE -> sunriseMinutes
        PrayerKey.DHUHR -> dhuhrMinutes
        PrayerKey.ASR -> asrMinutes
        PrayerKey.SUNSET -> sunsetMinutes
        PrayerKey.MAGHRIB -> maghribMinutes
        PrayerKey.ISHA -> ishaMinutes
        PrayerKey.MIDNIGHT -> midnightMinutes
    }

    fun formatTime(key: PrayerKey): String = formatMinutesFa(minutesFor(key))

    data class NextPrayerInfo(
        val key: PrayerKey,
        val timeTextFa: String,
        val remainingTextFa: String,
        val remainingSeconds: Int
    )

    fun nextAdhanInfo(now: Calendar = Calendar.getInstance()): NextPrayerInfo {
        val nowSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)

        val candidates = listOf(PrayerKey.FAJR, PrayerKey.DHUHR, PrayerKey.MAGHRIB)
        for (k in candidates) {
            val targetSec = minutesFor(k) * 60
            if (targetSec > nowSeconds) {
                val diff = targetSec - nowSeconds
                return NextPrayerInfo(
                    key = k,
                    timeTextFa = formatTime(k),
                    remainingTextFa = formatDurationFa(diff),
                    remainingSeconds = diff
                )
            }
        }
        // Otherwise next Fajr (next day)
        val diff = (24 * 3600 - nowSeconds) + fajrMinutes * 60
        return NextPrayerInfo(
            key = PrayerKey.FAJR,
            timeTextFa = formatTime(PrayerKey.FAJR),
            remainingTextFa = formatDurationFa(diff),
            remainingSeconds = diff
        )
    }

    companion object {
        fun formatMinutesFa(totalMinutes: Int): String {
            val normalized = ((totalMinutes % 1440) + 1440) % 1440
            val h = normalized / 60
            val m = normalized % 60
            return String.format("%02d:%02d", h, m).toPersianDigits()
        }

        fun formatDurationFa(totalSeconds: Int): String {
            val s = totalSeconds.coerceAtLeast(0)
            val h = s / 3600
            val m = (s % 3600) / 60
            val sec = s % 60
            return String.format("%02d:%02d:%02d", h, m, sec).toPersianDigits()
        }
    }
}

object PrayerTimesCalculator {

    fun calculate(
        year: Int,
        month: Int,
        day: Int,
        city: IranianCity,
        method: PrayerCalcMethod = PrayerCalcMethod.TEHRAN_GEOPHYSICS
    ): DailyPrayerTimes {
        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)

        var fajr = 5.0
        var sunrise = 6.0
        var dhuhr = 12.0
        var asr = 15.5
        var sunset = 18.0
        var maghrib = 18.25
        var isha = 19.5

        repeat(2) {
            fajr = sunAngleTime(jd + fajr / 24.0, city.latitude, method.fajrAngle, ccw = true)
            sunrise = sunAngleTime(jd + sunrise / 24.0, city.latitude, 0.833, ccw = true)
            dhuhr = midDay(jd + dhuhr / 24.0)
            asr = asrTime(jd + asr / 24.0, city.latitude, factor = 1.0)
            sunset = sunAngleTime(jd + sunset / 24.0, city.latitude, 0.833, ccw = false)
            maghrib = if (method.useMaghribMinutes) {
                sunset + method.maghribMinutesAfterSunset / 60.0
            } else {
                sunAngleTime(jd + maghrib / 24.0, city.latitude, method.maghribAngle, ccw = false)
            }
            isha = sunAngleTime(jd + isha / 24.0, city.latitude, method.ishaAngle, ccw = false)
        }

        val tzShift = city.timezoneHours - city.longitude / 15.0
        val fajrMin = hourToMinutes(fajr + tzShift)
        val sunriseMin = hourToMinutes(sunrise + tzShift)
        val dhuhrMin = hourToMinutes(dhuhr + tzShift)
        val asrMin = hourToMinutes(asr + tzShift)
        val sunsetMin = hourToMinutes(sunset + tzShift)
        val maghribMin = hourToMinutes(maghrib + tzShift)
        val ishaMin = hourToMinutes(isha + tzShift)

        // Shia Midnight: midpoint between Sunset and next Fajr
        val nightDuration = ((fajrMin + 1440) - sunsetMin) % 1440
        val midnightMin = (sunsetMin + nightDuration / 2) % 1440

        return DailyPrayerTimes(
            fajrMinutes = fajrMin,
            sunriseMinutes = sunriseMin,
            dhuhrMinutes = dhuhrMin,
            asrMinutes = asrMin,
            sunsetMinutes = sunsetMin,
            maghribMinutes = maghribMin,
            ishaMinutes = ishaMin,
            midnightMinutes = midnightMin
        )
    }

    fun calculateToday(
        city: IranianCity,
        method: PrayerCalcMethod = PrayerCalcMethod.TEHRAN_GEOPHYSICS
    ): DailyPrayerTimes {
        val cal = Calendar.getInstance()
        return calculate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            city,
            method
        )
    }

    private fun hourToMinutes(hour: Double): Int {
        val normalized = ((hour % 24.0) + 24.0) % 24.0
        return (normalized * 60.0 + 0.5).toInt() % 1440
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = datan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = dasin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun midDay(jd: Double): Double {
        val (_, eqt) = sunPosition(jd)
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleTime(jd: Double, lat: Double, angle: Double, ccw: Boolean): Double {
        val (decl, _) = sunPosition(jd)
        val noon = midDay(jd)
        val cosH = (-dsin(angle) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat))
        val clamped = cosH.coerceIn(-0.999, 0.999)
        val t = dacos(clamped) / 15.0
        return noon + if (ccw) -t else t
    }

    private fun asrTime(jd: Double, lat: Double, factor: Double): Double {
        val (decl, _) = sunPosition(jd)
        val angle = -darccot(factor + dtan(abs(lat - decl)))
        return sunAngleTime(jd, lat, angle, ccw = false)
    }

    private fun dsin(d: Double) = sin(d * PI / 180.0)
    private fun dcos(d: Double) = cos(d * PI / 180.0)
    private fun dtan(d: Double) = tan(d * PI / 180.0)
    private fun dasin(x: Double) = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun dacos(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun datan2(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun darccot(x: Double) = atan(1.0 / x) * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }
    private fun fixHour(h: Double): Double {
        val r = h - 24.0 * floor(h / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}
