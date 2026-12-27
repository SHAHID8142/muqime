package com.muqime.app.feature.qibla

import com.muqime.app.core.designsystem.AppLanguage
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object QiblaCalculator {
    private const val KAABA_LAT_DEG = 21.422487
    private const val KAABA_LON_DEG = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    /**
     * Forward great-circle azimuth from (latDeg, lonDeg) to the Kaaba, in [0, 360) degrees
     * clockwise from True North.
     */
    fun bearingDegrees(latDeg: Double, lonDeg: Double): Double {
        val lat1 = Math.toRadians(latDeg)
        val lat2 = Math.toRadians(KAABA_LAT_DEG)
        val dLon = Math.toRadians(KAABA_LON_DEG - lonDeg)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val raw = Math.toDegrees(atan2(y, x))
        return ((raw % 360.0) + 360.0) % 360.0
    }

    /** Haversine distance in kilometers from (latDeg, lonDeg) to the Kaaba. */
    fun distanceKm(latDeg: Double, lonDeg: Double): Double {
        val lat1 = Math.toRadians(latDeg)
        val lat2 = Math.toRadians(KAABA_LAT_DEG)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(KAABA_LON_DEG - lonDeg)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1) * cos(lat2) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    /** Signed shortest angular difference (target - current) in [-180, 180]. */
    fun shortestAngleDelta(currentDeg: Float, targetDeg: Float): Float {
        var diff = ((targetDeg - currentDeg) % 360f + 540f) % 360f - 180f
        if (diff < -180f) diff += 360f
        return diff
    }

    /** Smoothly interpolates an azimuth angle across the 0/360 boundary. */
    fun smoothAngle(currentDeg: Float, targetDeg: Float, alpha: Float = 0.16f): Float {
        val delta = shortestAngleDelta(currentDeg, targetDeg)
        return ((currentDeg + alpha * delta) % 360f + 360f) % 360f
    }

    fun cardinalLabel(bearingDeg: Double, lang: AppLanguage): String {
        val idx = (((bearingDeg + 22.5) % 360.0) / 45.0).toInt()
        return if (lang == AppLanguage.BN) {
            when (idx) {
                0 -> "উত্তর"
                1 -> "উত্তর-পূর্ব"
                2 -> "পূর্ব"
                3 -> "দক্ষিণ-পূর্ব"
                4 -> "দক্ষিণ"
                5 -> "দক্ষিণ-পশ্চিম"
                6 -> "পশ্চিম"
                else -> "পশ্চিম-উত্তর-পশ্চিম"
            }
        } else {
            when (idx) {
                0 -> "N"
                1 -> "NE"
                2 -> "E"
                3 -> "SE"
                4 -> "S"
                5 -> "SW"
                6 -> "W"
                else -> "WNW"
            }
        }
    }

    fun toLocalizedNumber(value: Int, lang: AppLanguage): String {
        val raw = "%,d".format(java.util.Locale.US, value)
        return if (lang == AppLanguage.BN) toBnDigits(raw) else raw
    }

    fun toLocalizedDecimal(value: Double, lang: AppLanguage): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        val raw = "%.1f".format(java.util.Locale.US, rounded)
        return if (lang == AppLanguage.BN) toBnDigits(raw) else raw
    }

    fun toLocalizedInteger(value: Int, lang: AppLanguage): String {
        val raw = value.toString()
        return if (lang == AppLanguage.BN) toBnDigits(raw) else raw
    }

    fun formatDms(coord: Double, isLat: Boolean, lang: AppLanguage): String {
        val hemi = when {
            isLat && coord >= 0 -> if (lang == AppLanguage.BN) "উ" else "N"
            isLat -> if (lang == AppLanguage.BN) "দ" else "S"
            coord >= 0 -> if (lang == AppLanguage.BN) "পূ" else "E"
            else -> if (lang == AppLanguage.BN) "প" else "W"
        }
        val absVal = kotlin.math.abs(coord)
        val deg = absVal.toInt()
        val minFull = (absVal - deg) * 60.0
        val min = minFull.toInt()
        val sec = ((minFull - min) * 60.0).roundToInt().coerceAtMost(59)
        val raw = "$deg°${min.toString().padStart(2, '0')}′${sec.toString().padStart(2, '0')}″ $hemi"
        return if (lang == AppLanguage.BN) toBnDigits(raw) else raw
    }

    private fun toBnDigits(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') append(bnDigits[ch - '0']) else append(ch)
        }
    }
}
