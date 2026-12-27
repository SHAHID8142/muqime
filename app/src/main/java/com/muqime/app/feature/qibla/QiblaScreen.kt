package com.muqime.app.feature.qibla

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.SculptedCard
import com.muqime.app.core.model.CityPreset
import com.hassanjamil.hqibla.QiblaCompass
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun QiblaScreen(
    city: CityPreset,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = strings.lang == AppLanguage.BN

    val qiblaBearing = remember(city.latitude, city.longitude) {
        QiblaCalculator.bearingDegrees(city.latitude, city.longitude)
    }
    val distanceKm = remember(city.latitude, city.longitude) {
        QiblaCalculator.distanceKm(city.latitude, city.longitude).roundToInt()
    }
    val declination = remember(city.latitude, city.longitude) {
        runCatching {
            GeomagneticField(
                city.latitude.toFloat(),
                city.longitude.toFloat(),
                0f,
                System.currentTimeMillis(),
            ).declination
        }.getOrDefault(0f)
    }

    var hasCompassSensor by remember { mutableStateOf(true) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var trueAzimuthDeg by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context, declination) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sm == null || rotSensor == null) {
            hasCompassSensor = false
            onDispose {}
        } else {
            hasCompassSensor = true
            val rotMatrix = FloatArray(9)
            val orientation = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                    SensorManager.getOrientation(rotMatrix, orientation)
                    val magneticDeg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                    val trueDeg = ((magneticDeg + declination) % 360f + 360f) % 360f
                    trueAzimuthDeg = QiblaCalculator.smoothAngle(trueAzimuthDeg, trueDeg)
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    sensorAccuracy = accuracy
                }
            }
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val deltaToQibla = QiblaCalculator.shortestAngleDelta(trueAzimuthDeg, qiblaBearing.toFloat())
    val isAligned = hasCompassSensor && abs(deltaToQibla) <= 3.5f

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val indicatorColor by animateColorAsState(
        targetValue = if (isAligned) palette.primary else palette.brandPine,
        label = "qiblaIndicator",
    )

    val cityName = if (isBn) city.nameBn else city.id.replaceFirstChar { it.uppercase() }
    val needsCalibration = hasCompassSensor &&
        (sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
            sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header + City pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = strings.tabQibla,
                color = palette.onSurface,
                fontSize = theme.sp(22f),
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceRecessed)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = cityName,
                    color = palette.onSurface,
                    fontSize = theme.sp(13.5f),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Premade QiblaCompass inside SculptedCard
        SculptedCard(cornerRadius = 26.dp, contentPadding = 18.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val statusText = when {
                    !hasCompassSensor -> if (isBn) {
                        "এই ডিভাইসে কম্পাস সেন্সর নেই — নিচের উত্তর-ভিত্তিক কোণ দেখুন"
                    } else {
                        "No compass sensor — use True North bearing below"
                    }
                    isAligned -> if (isBn) "কিবলার দিক ঠিক আছে!" else "Aligned with Qibla!"
                    deltaToQibla > 0f -> {
                        val deg = QiblaCalculator.toLocalizedNumber(deltaToQibla.roundToInt(), strings.lang)
                        if (isBn) "ডানে $deg° ঘোরান" else "Turn $deg° right"
                    }
                    else -> {
                        val deg = QiblaCalculator.toLocalizedNumber(abs(deltaToQibla).roundToInt(), strings.lang)
                        if (isBn) "বামে $deg° ঘোরান" else "Turn $deg° left"
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isAligned) palette.navIndicator else palette.surfaceRecessed)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (isAligned) Icons.Rounded.CheckCircle else Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = if (isAligned) palette.brandPine else palette.mutedText,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = statusText,
                            color = if (isAligned) palette.brandPine else palette.onSurface,
                            fontSize = theme.sp(14f),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                QiblaCompass(
                    azimuthDegrees = if (hasCompassSensor) trueAzimuthDeg else 0f,
                    qiblaDirectionDegrees = qiblaBearing.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .aspectRatio(1f),
                    animationDurationMillis = 220,
                    backgroundColor = Color.Transparent,
                    borderColor = palette.hairline,
                    markerColor = palette.brandPine,
                    markerContentColor = Color.White,
                    showNorthMarker = true,
                    showInfoPanel = false,
                )

                val bearingStr = QiblaCalculator.toLocalizedDecimal(qiblaBearing, strings.lang)
                val cardinal = QiblaCalculator.cardinalLabel(qiblaBearing, strings.lang)
                Text(
                    text = if (isBn) "$bearingStr° $cardinal (প্রকৃত উত্তর থেকে)" else "$bearingStr° $cardinal (from True North)",
                    color = palette.mutedText,
                    fontSize = theme.sp(13f),
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Bearing & Distance Card
        SculptedCard(cornerRadius = 24.dp, contentPadding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (isBn) "কিবলার কোণ" else "Qibla Bearing",
                        color = palette.mutedText,
                        fontSize = theme.sp(12.5f),
                    )
                    Text(
                        text = "${QiblaCalculator.toLocalizedDecimal(qiblaBearing, strings.lang)}°",
                        color = palette.onSurface,
                        fontSize = theme.sp(18f),
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (isBn) "কাবা থেকে দূরত্ব" else "Distance to Kaaba",
                        color = palette.mutedText,
                        fontSize = theme.sp(12.5f),
                    )
                    Text(
                        text = if (isBn) {
                            "${QiblaCalculator.toLocalizedNumber(distanceKm, strings.lang)} কিমি"
                        } else {
                            "${QiblaCalculator.toLocalizedNumber(distanceKm, strings.lang)} km"
                        },
                        color = palette.onSurface,
                        fontSize = theme.sp(18f),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Sensor Calibration Note
        SculptedCard(cornerRadius = 22.dp, contentPadding = 14.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (needsCalibration) Icons.Rounded.WarningAmber else Icons.Rounded.Explore,
                    contentDescription = null,
                    tint = if (needsCalibration) palette.destructiveInk else palette.brandPine,
                    modifier = Modifier.size(20.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = when {
                            !hasCompassSensor -> if (isBn) "কম্পাস সেন্সর পাওয়া যায়নি" else "Compass Sensor Unavailable"
                            needsCalibration -> if (isBn) "কম্পাস ক্যালিব্রেট প্রয়োজন" else "Compass Needs Calibration"
                            else -> if (isBn) "সঠিক দিকনির্দেশনার টিপস" else "Accuracy Tip"
                        },
                        color = if (needsCalibration) palette.destructiveInk else palette.onSurface,
                        fontSize = theme.sp(14f),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (isBn) {
                            "ফোনটি সমতল রাখুন, চুম্বক বা ধাতব বস্তু থেকে দূরে থাকুন এবং প্রয়োজনে বাতাসে ৮ (∞) আকারে ঘুরিয়ে ক্যালিব্রেট করুন।"
                        } else {
                            "Keep phone flat, away from magnetic cases or metal, and wave in a figure-8 (∞) motion if needed."
                        },
                        color = palette.mutedText,
                        fontSize = theme.sp(12.5f),
                        lineHeight = theme.sp(18f),
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}
