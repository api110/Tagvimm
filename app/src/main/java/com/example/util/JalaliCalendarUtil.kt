package com.example.util

import java.util.Calendar
import kotlin.math.floor

data class JalaliDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) {
    val monthName: String
        get() = MONTH_NAMES[(month - 1).coerceIn(0, 11)]

    fun formatFullPersian(): String =
        "${day.toPersianDigits()} $monthName ${year.toPersianDigits()}"

    companion object {
        val MONTH_NAMES = listOf(
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
        )

        val GREGORIAN_MONTH_NAMES_FA = listOf(
            "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
            "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
        )

        val WEEKDAY_NAMES_SHORT = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        val WEEKDAY_NAMES_FULL = listOf(
            "شنبه", "یک‌شنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه"
        )

        fun isLeapYear(jy: Int): Boolean {
            val breaks = intArrayOf(
                -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
                1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
            )
            val bl = breaks[0]
            var jp = bl
            var jump = 0
            for (i in 1 until breaks.size) {
                val jm = breaks[i]
                jump = jm - jp
                if (jy < jm) break
                jp = jm
            }
            var n = jy - jp
            if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
            var leap = ((n + 1) % 33 - 1) % 4
            if (leap == -1) leap = 4
            return leap == 0
        }

        fun daysInMonth(year: Int, month: Int): Int = when {
            month <= 6 -> 31
            month <= 11 -> 30
            isLeapYear(year) -> 30
            else -> 29
        }

        fun fromGregorian(gy: Int, gm: Int, gd: Int): JalaliDate {
            val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
            val gy2 = if (gm > 2) gy + 1 else gy
            var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
            var jy = -1595 + (33 * (days / 12053))
            days %= 12053
            jy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) {
                jy += (days - 1) / 365
                days = (days - 1) % 365
            }
            val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
            val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30
            return JalaliDate(jy, jm, jd)
        }

        fun today(): JalaliDate {
            val cal = Calendar.getInstance()
            return fromGregorian(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun todayWeekdayIndex(): Int {
            val cal = Calendar.getInstance()
            return weekdayIndexOf(cal)
        }

        fun weekdayIndexOf(cal: Calendar): Int = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }

        fun firstWeekdayOfMonth(jy: Int, jm: Int): Int {
            val g = toGregorian(jy, jm, 1)
            val cal = Calendar.getInstance().apply {
                set(g.first, g.second - 1, g.third)
            }
            return weekdayIndexOf(cal)
        }

        fun toGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
            val jyAdj = jy + 1595
            var days = -355668 + (365 * jyAdj) + ((jyAdj / 33) * 8) + (((jyAdj % 33) + 3) / 4) + jd +
                if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
            var gy = 400 * (days / 146097)
            days %= 146097
            if (days > 36524) {
                gy += 100 * (--days / 36524)
                days %= 36524
                if (days >= 365) days++
            }
            gy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) {
                gy += (days - 1) / 365
                days = (days - 1) % 365
            }
            var gd = days + 1
            val salA = intArrayOf(
                0, 31, if ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)) 29 else 28,
                31, 30, 31, 30, 31, 31, 30, 31, 30, 31
            )
            var gm = 0
            while (gm < 13 && gd > salA[gm]) {
                gd -= salA[gm]
                gm++
            }
            return Triple(gy, gm, gd)
        }

        fun formatGregorianFa(gy: Int, gm: Int, gd: Int): String {
            val mName = GREGORIAN_MONTH_NAMES_FA[(gm - 1).coerceIn(0, 11)]
            return "${gd.toPersianDigits()} $mName ${gy.toPersianDigits()}"
        }
    }
}

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..30
) {
    val monthName: String
        get() = MONTH_NAMES[(month - 1).coerceIn(0, 11)]

    fun formatFullPersian(): String =
        "${day.toPersianDigits()} $monthName ${year.toPersianDigits()}"

    companion object {
        val MONTH_NAMES = listOf(
            "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی",
            "جمادی‌الاول", "جمادی‌الثانی", "رجب", "شعبان",
            "رمضان", "شوال", "ذی‌القعده", "ذی‌الحجه"
        )

        /**
         * Kuwaiti / Islamic Civil astronomical conversion from Gregorian to Hijri Lunar.
         * Supports an optional user-configurable offset (-2..+2 days) for moon-sighting alignment.
         */
        fun fromGregorian(gy: Int, gm: Int, gd: Int, offsetDays: Int = 0): HijriDate {
            val cal = Calendar.getInstance().apply {
                set(gy, gm - 1, gd)
                if (offsetDays != 0) add(Calendar.DAY_OF_MONTH, offsetDays)
            }
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)

            var jd = floor((1461.0 * (y + 4800 + floor((m - 14.0) / 12.0))) / 4.0) +
                floor((367.0 * (m - 2 - 12 * floor((m - 14.0) / 12.0))) / 12.0) -
                floor((3.0 * floor((y + 4900 + floor((m - 14.0) / 12.0)) / 100.0)) / 4.0) +
                d - 32075.0

            val l = jd - 1948440.0 + 10632.0
            val n = floor((l - 1.0) / 10631.0)
            var l2 = l - 10631.0 * n + 354.0
            val j = (floor((10985.0 - l2) / 5316.0)) * (floor((50.0 * l2) / 17719.0)) +
                (floor(l2 / 5670.0)) * (floor((43.0 * l2) / 15238.0))
            l2 = l2 - (floor((30.0 - j) / 15.0)) * (floor((17719.0 * j) / 50.0)) -
                (floor(j / 16.0)) * (floor((15238.0 * j) / 43.0)) + 29.0
            val hm = floor((24.0 * l2) / 709.0).toInt()
            val hd = (l2 - floor((709.0 * hm) / 24.0)).toInt()
            val hy = (30.0 * n + j - 30.0).toInt()

            return HijriDate(hy, hm.coerceIn(1, 12), hd.coerceIn(1, 30))
        }

        fun fromJalali(jy: Int, jm: Int, jd: Int, offsetDays: Int = 0): HijriDate {
            val g = JalaliDate.toGregorian(jy, jm, jd)
            return fromGregorian(g.first, g.second, g.third, offsetDays)
        }

        fun today(offsetDays: Int = 0): HijriDate {
            val cal = Calendar.getInstance()
            return fromGregorian(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
                offsetDays
            )
        }
    }
}

fun Int.toPersianDigits(): String = this.toString().toPersianDigits()

fun String.toPersianDigits(): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(persianDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

enum class OccasionType(val labelFa: String) {
    SOLAR("مناسبت شمسی"),
    LUNAR("مناسبت قمری")
}

data class CalendarOccasion(
    val title: String,
    val type: OccasionType,
    val isHoliday: Boolean = false
)

data class SpiritualDayInsight(
    val title: String,
    val reflection: String,
    val recommendedDhikr: String
)

object SpiritualOccasions {

    private val solarOccasions = mapOf(
        (1 to 1) to listOf(CalendarOccasion("جشن نوروز و آغاز سال نو خورشیدی", OccasionType.SOLAR, true)),
        (1 to 2) to listOf(CalendarOccasion("عید نوروز", OccasionType.SOLAR, true)),
        (1 to 3) to listOf(CalendarOccasion("عید نوروز", OccasionType.SOLAR, true)),
        (1 to 4) to listOf(CalendarOccasion("عید نوروز", OccasionType.SOLAR, true)),
        (1 to 12) to listOf(CalendarOccasion("روز جمهوری اسلامی ایران", OccasionType.SOLAR, true)),
        (1 to 13) to listOf(CalendarOccasion("روز طبیعت (سیزده‌بدر)", OccasionType.SOLAR, true)),
        (1 to 25) to listOf(CalendarOccasion("روز بزرگداشت عطار نیشابوری", OccasionType.SOLAR)),
        (2 to 1) to listOf(CalendarOccasion("روز بزرگداشت سعدی", OccasionType.SOLAR)),
        (2 to 25) to listOf(CalendarOccasion("روز بزرگداشت فردوسی و زبان فارسی", OccasionType.SOLAR)),
        (2 to 28) to listOf(CalendarOccasion("روز بزرگداشت حکیم عمر خیام", OccasionType.SOLAR)),
        (3 to 14) to listOf(CalendarOccasion("رحلت امام خمینی (ره)", OccasionType.SOLAR, true)),
        (3 to 15) to listOf(CalendarOccasion("قیام ۱۵ خرداد", OccasionType.SOLAR, true)),
        (4 to 1) to listOf(CalendarOccasion("آغاز فصل تابستان", OccasionType.SOLAR)),
        (4 to 10) to listOf(CalendarOccasion("جشن تیرگان", OccasionType.SOLAR)),
        (5 to 1) to listOf(CalendarOccasion("روز بزرگداشت شیخ صفی‌الدین اردبیلی", OccasionType.SOLAR)),
        (6 to 1) to listOf(CalendarOccasion("روز پزشک (بزرگداشت ابوعلی سینا)", OccasionType.SOLAR)),
        (6 to 27) to listOf(CalendarOccasion("روز شعر و ادب فارسی (شهریار)", OccasionType.SOLAR)),
        (7 to 1) to listOf(CalendarOccasion("آغاز فصل پاییز", OccasionType.SOLAR)),
        (7 to 8) to listOf(CalendarOccasion("روز بزرگداشت مولانا جلال‌الدین بلخی", OccasionType.SOLAR)),
        (7 to 20) to listOf(CalendarOccasion("روز بزرگداشت حافظ شیرازی", OccasionType.SOLAR)),
        (8 to 7) to listOf(CalendarOccasion("سالروز بزرگداشت کوروش بزرگ", OccasionType.SOLAR)),
        (9 to 16) to listOf(CalendarOccasion("روز دانشجو", OccasionType.SOLAR)),
        (9 to 25) to listOf(CalendarOccasion("روز پژوهش و فناوری", OccasionType.SOLAR)),
        (9 to 30) to listOf(CalendarOccasion("شب یلدا؛ بلندترین شب مهر و همدلی", OccasionType.SOLAR)),
        (10 to 1) to listOf(CalendarOccasion("آغاز فصل زمستان و میلاد خورشید", OccasionType.SOLAR)),
        (11 to 22) to listOf(CalendarOccasion("پیروزی انقلاب اسلامی ایران", OccasionType.SOLAR, true)),
        (12 to 29) to listOf(CalendarOccasion("روز ملی شدن صنعت نفت", OccasionType.SOLAR, true))
    )

    private val lunarOccasions = mapOf(
        (1 to 1) to listOf(CalendarOccasion("آغاز سال نو هجری قمری", OccasionType.LUNAR)),
        (1 to 9) to listOf(CalendarOccasion("تاسوعای حسینی", OccasionType.LUNAR, true)),
        (1 to 10) to listOf(CalendarOccasion("عاشورای حسینی", OccasionType.LUNAR, true)),
        (2 to 20) to listOf(CalendarOccasion("اربعین حسینی", OccasionType.LUNAR, true)),
        (2 to 28) to listOf(CalendarOccasion("رحلت پیامبر اکرم (ص) و شهادت امام حسن مجتبی (ع)", OccasionType.LUNAR, true)),
        (2 to 29) to listOf(CalendarOccasion("شهادت امام رضا (ع)", OccasionType.LUNAR, true)),
        (3 to 8) to listOf(CalendarOccasion("شهادت امام حسن عسکری (ع)", OccasionType.LUNAR, true)),
        (3 to 17) to listOf(CalendarOccasion("ولادت حضرت محمد (ص) و امام جعفر صادق (ع)", OccasionType.LUNAR, true)),
        (6 to 3) to listOf(CalendarOccasion("شهادت حضرت فاطمه زهرا (س)", OccasionType.LUNAR, true)),
        (6 to 20) to listOf(CalendarOccasion("ولادت حضرت فاطمه زهرا (س) و روز مادر", OccasionType.LUNAR)),
        (7 to 1) to listOf(CalendarOccasion("حلول ماه مبارک رجب و ولادت امام باقر (ع)", OccasionType.LUNAR)),
        (7 to 13) to listOf(CalendarOccasion("ولادت حضرت علی (ع) و روز پدر", OccasionType.LUNAR, true)),
        (7 to 15) to listOf(CalendarOccasion("ایام‌البیض و اعتکاف", OccasionType.LUNAR)),
        (7 to 27) to listOf(CalendarOccasion("مبعث حضرت رسول اکرم (ص)", OccasionType.LUNAR, true)),
        (8 to 3) to listOf(CalendarOccasion("ولادت امام حسین (ع)", OccasionType.LUNAR)),
        (8 to 15) to listOf(CalendarOccasion("نیمه شعبان و ولادت حضرت مهدی (عج)", OccasionType.LUNAR, true)),
        (9 to 1) to listOf(CalendarOccasion("آغاز ماه مبارک رمضان", OccasionType.LUNAR)),
        (9 to 19) to listOf(CalendarOccasion("شب قدر و ضربت خوردن حضرت علی (ع)", OccasionType.LUNAR)),
        (9 to 21) to listOf(CalendarOccasion("شهادت حضرت علی (ع) و شب قدر", OccasionType.LUNAR, true)),
        (9 to 23) to listOf(CalendarOccasion("شب بیست‌وسوم رمضان (شب قدر)", OccasionType.LUNAR)),
        (10 to 1) to listOf(CalendarOccasion("عید سعید فطر", OccasionType.LUNAR, true)),
        (10 to 25) to listOf(CalendarOccasion("شهادت امام جعفر صادق (ع)", OccasionType.LUNAR, true)),
        (11 to 1) to listOf(CalendarOccasion("ولادت حضرت معصومه (س) و روز دختر", OccasionType.LUNAR)),
        (11 to 11) to listOf(CalendarOccasion("ولادت امام رضا (ع)", OccasionType.LUNAR)),
        (12 to 10) to listOf(CalendarOccasion("عید سعید قربان", OccasionType.LUNAR, true)),
        (12 to 18) to listOf(CalendarOccasion("عید سعید غدیر خم", OccasionType.LUNAR, true))
    )

    fun getOccasionsForDate(jalali: JalaliDate, hijri: HijriDate): List<CalendarOccasion> {
        val list = mutableListOf<CalendarOccasion>()
        solarOccasions[jalali.month to jalali.day]?.let { list.addAll(it) }
        lunarOccasions[hijri.month to hijri.day]?.let { list.addAll(it) }
        return list
    }

    fun getInsightForDay(month: Int, day: Int): SpiritualDayInsight {
        val special = mapOf(
            (1 to 1) to SpiritualDayInsight(
                "آغاز سال نو و بهار طبیعت",
                "یا مقلّب القلوب و الابصار، سال نو را با قلبی آرام و نیتی روشن آغاز کنید.",
                "یا مُقَلِّبَ القُلُوبِ وَ الاَبْصار"
            ),
            (1 to 13) to SpiritualDayInsight(
                "روز طبیعت و انس با آفرینش",
                "تماشای شگفتی‌های آفرینش، آینه‌ای از آرامش و لطافت الهی است.",
                "سُبْحانَ اللّهِ وَ بِحَمْدِهِ"
            ),
            (9 to 30) to SpiritualDayInsight(
                "شب یلدا؛ بلندترین شب مهر و همدلی",
                "نور محبت و آرامش در کنار عزیزان، روشنایی‌بخش تاریکی‌های شب است.",
                "یا نُورَ السَّمَاوَاتِ وَالْأَرْضِ"
            )
        )
        special[month to day]?.let { return it }

        val reflections = listOf(
            SpiritualDayInsight(
                "نوای آرامش و سکون قلب",
                "لحظه‌ای چشم‌ها را ببندید، نفس عمیق بکشید و آرامش را به جان خود دعوت کنید.",
                "سُبْحانَ اللّهِ الْعَظیمِ وَ بِحَمْدِهِ"
            ),
            SpiritualDayInsight(
                "شکرگزاری و برکت روزانه",
                "هر سپاس خالصانه، دریچه‌ای تازه از نور و آرامش در زندگی می‌گشاید.",
                "اَلْحَمْدُ لِلّهِ رَبِّ الْعالَمینَ"
            ),
            SpiritualDayInsight(
                "نیایش و توکل",
                "آنچه با توکل و آرامش سپرده شود، در بهترین زمان به ثمر می‌نشیند.",
                "حَسْبُنَا اللّهُ وَ نِعْمَ الْوَکیلُ"
            ),
            SpiritualDayInsight(
                "ذکر نور و رحمت",
                "قلب مهربان و زبان آرام، خانه همیشگی نور و صلح درونی است.",
                "یا لَطیفُ اِرْحَمْ عَبْدَکَ"
            ),
            SpiritualDayInsight(
                "تأمل در زیبایی لحظه",
                "در هر لحظه، نشانه‌ای از لطف و مهربانی جاری است؛ با آرامش به آن بنگرید.",
                "اَللّهُمَّ صَلِّ عَلی مُحَمَّدٍ وَ آلِ مُحَمَّدٍ"
            )
        )
        return reflections[(month * 31 + day) % reflections.size]
    }
}
