package com.example.system

import java.util.Calendar

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val monthName: String,
    val weekDayName: String,
    val formattedLong: String,
    val formattedShort: String
)

object JalaliDateConverter {

    private val MONTH_NAMES = arrayOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    fun fromCalendar(calendar: Calendar = Calendar.getInstance()): JalaliDate {
        val gYear = calendar.get(Calendar.YEAR)
        val gMonth = calendar.get(Calendar.MONTH) + 1
        val gDay = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        val (jYear, jMonth, jDay) = gregorianToJalali(gYear, gMonth, gDay)
        val monthName = MONTH_NAMES.getOrElse(jMonth - 1) { "" }
        val weekDayName = when (dayOfWeek) {
            Calendar.SATURDAY -> "شنبه"
            Calendar.SUNDAY -> "یکشنبه"
            Calendar.MONDAY -> "دوشنبه"
            Calendar.TUESDAY -> "سه‌شنبه"
            Calendar.WEDNESDAY -> "چهارشنبه"
            Calendar.THURSDAY -> "پنجشنبه"
            Calendar.FRIDAY -> "جمعه"
            else -> ""
        }

        return JalaliDate(
            year = jYear,
            month = jMonth,
            day = jDay,
            monthName = monthName,
            weekDayName = weekDayName,
            formattedLong = "$weekDayName، ${toPersianDigits(jDay.toString())} $monthName ${toPersianDigits(jYear.toString())}",
            formattedShort = "${toPersianDigits(jDay.toString())} $monthName"
        )
    }

    /**
     * Standard Borkowski / Kazimierz Gregorian -> Solar Hijri (Jalali) conversion.
     */
    private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gDaysInMonth[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '0' -> sb.append('۰')
                '1' -> sb.append('۱')
                '2' -> sb.append('۲')
                '3' -> sb.append('۳')
                '4' -> sb.append('۴')
                '5' -> sb.append('۵')
                '6' -> sb.append('۶')
                '7' -> sb.append('۷')
                '8' -> sb.append('۸')
                '9' -> sb.append('۹')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDuration(elapsedMillis: Long): String {
        val totalSeconds = (elapsedMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            "%02d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }

    fun greetingForHour(hour24: Int): String = when (hour24) {
        in 5..11 -> "صبح بخیر"
        in 12..16 -> "ظهر بخیر"
        in 17..20 -> "عصر بخیر"
        else -> "شب بخیر"
    }

    fun cardinalDirectionFa(degrees: Float): String {
        val normalized = ((degrees % 360f) + 360f) % 360f
        return when {
            normalized < 22.5f || normalized >= 337.5f -> "شمال"
            normalized < 67.5f -> "شمال‌شرق"
            normalized < 112.5f -> "شرق"
            normalized < 157.5f -> "جنوب‌شرق"
            normalized < 202.5f -> "جنوب"
            normalized < 247.5f -> "جنوب‌غرب"
            normalized < 292.5f -> "غرب"
            else -> "شمال‌غرب"
        }
    }
}
