package com.ghogha.app.data

import java.time.LocalDate
import kotlin.math.*

data class DailyPrayerTimes(
    val fajr: Pair<Int, Int>,
    val sunrise: Pair<Int, Int>,
    val dhuhr: Pair<Int, Int>,
    val sunset: Pair<Int, Int>,
    val maghrib: Pair<Int, Int>
) {
    fun format(hm: Pair<Int, Int>): String =
        "${hm.first.toString().padStart(2, '0')}:${hm.second.toString().padStart(2, '0')}".toFaDigits()
}

object PrayerTimesCalculator {

    fun calculate(city: PrayerCity, date: LocalDate = LocalDate.now()): DailyPrayerTimes {
        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - city.lng / (15.0 * 24.0)
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqt = q / 15.0 - fixHour(ra)

        val tz = 3.5
        val dhuhrHour = fixHour(12.0 + tz - city.lng / 15.0 - eqt)

        val fajrHour = dhuhrHour - sunAngleTime(17.7, city.lat, decl)
        val sunriseHour = dhuhrHour - sunAngleTime(0.833, city.lat, decl)
        val sunsetHour = dhuhrHour + sunAngleTime(0.833, city.lat, decl)
        val maghribHour = dhuhrHour + sunAngleTime(4.5, city.lat, decl)

        return DailyPrayerTimes(
            fajr = toHourMin(fajrHour),
            sunrise = toHourMin(sunriseHour),
            dhuhr = toHourMin(dhuhrHour),
            sunset = toHourMin(sunsetHour),
            maghrib = toHourMin(maghribHour)
        )
    }

    private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
        val num = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        val cosVal = (num / den).coerceIn(-1.0, 1.0)
        return acosDeg(cosVal) / 15.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) { y -= 1; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun toHourMin(hours: Double): Pair<Int, Int> {
        val hFixed = fixHour(hours + 0.5 / 60.0)
        val h = floor(hFixed).toInt()
        val m = floor((hFixed - h) * 60.0).toInt()
        return h.coerceIn(0, 23) to m.coerceIn(0, 59)
    }

    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(a: Double): Double = (a % 24.0 + 24.0) % 24.0
    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double) = Math.toDegrees(acos(x))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
}
