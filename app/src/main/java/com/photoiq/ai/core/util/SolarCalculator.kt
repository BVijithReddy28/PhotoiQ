package com.photoiq.ai.core.util

import com.photoiq.ai.domain.model.SolarGoldenHourInfo
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Computes approximate local sunrise, sunset, and golden-hour windows on-device
 * using standard NOAA solar zenith geometry (90.833 deg for sunrise/sunset, 84 deg for golden hour).
 * Runs 100% offline whenever the user optionally grants location access.
 */
object SolarCalculator {

    fun calculateForLocation(
        latitude: Double,
        longitude: Double,
        calendar: Calendar = Calendar.getInstance()
    ): SolarGoldenHourInfo {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val tzOffsetHours =
            (calendar.timeZone.getOffset(calendar.timeInMillis)) / 3_600_000.0

        val sunriseHrs = computeSolarEventHours(dayOfYear, latitude, longitude, tzOffsetHours, isSunrise = true, zenithDeg = 90.833)
        val sunsetHrs = computeSolarEventHours(dayOfYear, latitude, longitude, tzOffsetHours, isSunrise = false, zenithDeg = 90.833)
        val morningGoldenEndHrs = computeSolarEventHours(dayOfYear, latitude, longitude, tzOffsetHours, isSunrise = true, zenithDeg = 84.0)
        val eveningGoldenStartHrs = computeSolarEventHours(dayOfYear, latitude, longitude, tzOffsetHours, isSunrise = false, zenithDeg = 84.0)

        return SolarGoldenHourInfo(
            sunriseLocal = formatHours(sunriseHrs),
            sunsetLocal = formatHours(sunsetHrs),
            morningGoldenHour = "${formatHours(sunriseHrs)} – ${formatHours(morningGoldenEndHrs)}",
            eveningGoldenHour = "${formatHours(eveningGoldenStartHrs)} – ${formatHours(sunsetHrs)}",
            latitude = latitude,
            longitude = longitude
        )
    }

    private fun computeSolarEventHours(
        dayOfYear: Int,
        lat: Double,
        lng: Double,
        tzOffsetHours: Double,
        isSunrise: Boolean,
        zenithDeg: Double
    ): Double? {
        val lngHour = lng / 15.0
        val t = if (isSunrise) dayOfYear + ((6.0 - lngHour) / 24.0) else dayOfYear + ((18.0 - lngHour) / 24.0)

        val m = (0.9856 * t) - 3.289
        var l = m + (1.916 * sin(Math.toRadians(m))) + (0.020 * sin(Math.toRadians(2 * m))) + 282.634
        l = ((l % 360.0) + 360.0) % 360.0

        var ra = Math.toDegrees(kotlin.math.atan(0.91764 * tan(Math.toRadians(l))))
        ra = ((ra % 360.0) + 360.0) % 360.0

        val lQuadrant = floor(l / 90.0) * 90.0
        val raQuadrant = floor(ra / 90.0) * 90.0
        ra = (ra + (lQuadrant - raQuadrant)) / 15.0

        val sinDec = 0.39782 * sin(Math.toRadians(l))
        val cosDec = cos(kotlin.math.asin(sinDec))

        val cosH = (cos(Math.toRadians(zenithDeg)) - (sinDec * sin(Math.toRadians(lat)))) /
            (cosDec * cos(Math.toRadians(lat)))

        if (cosH > 1.0 || cosH < -1.0) return null

        var h = if (isSunrise) {
            360.0 - Math.toDegrees(acos(cosH))
        } else {
            Math.toDegrees(acos(cosH))
        }
        h /= 15.0

        val localMeanTime = h + ra - (0.06571 * t) - 6.622
        var utc = localMeanTime - lngHour
        utc = ((utc % 24.0) + 24.0) % 24.0

        val local = ((utc + tzOffsetHours) % 24.0 + 24.0) % 24.0
        return local
    }

    private fun formatHours(hours: Double?): String {
        if (hours == null || hours.isNaN()) return "--:--"
        val totalMinutes = (hours * 60.0).toInt()
        val h24 = (totalMinutes / 60) % 24
        val mins = totalMinutes % 60
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%d:%02d %s".format(h12, mins, amPm)
    }
}
