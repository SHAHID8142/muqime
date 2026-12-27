package com.muqime.app.feature.qibla

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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

    val dialAccent by animateColorAsState(
        targetValue = if (isAligned) palette.primary else palette.brandPine,
        label = "qiblaDialAccent",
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
        // Header + City & Sensor Accuracy Badge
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

        // Main Sculpted Qibla Compass Dial Card
        SculptedCard(cornerRadius = 26.dp, contentPadding = 20.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Alignment Guidance Pill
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
                        .background(
                            if (isAligned) palette.navIndicator else palette.surfaceRecessed,
                        )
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

                // Custom Canvas Compass Dial
                val dialRotation = if (hasCompassSensor) -trueAzimuthDeg else 0f
                val needleRotation = if (hasCompassSensor) deltaToQibla else qiblaBearing.toFloat()

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerR = size.minDimension / 2f - 8.dp.toPx()

                        // Subtle alignment glow behind dial when aligned
                        if (isAligned) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        palette.primary.copy(alpha = 0.25f),
                                        Color.Transparent,
                                    ),
                                    center = center,
                                    radius = outerR * 1.05f,
                                ),
                                radius = outerR * 1.05f,
                                center = center,
                            )
                        }

                        // Outer track ring
                        drawCircle(
                            color = palette.hairline,
                            radius = outerR,
                            center = center,
                            style = Stroke(width = 2.dp.toPx()),
                        )

                        // Fixed top lubber mark (where the phone top points)
                        drawLine(
                            color = palette.onSurface,
                            start = Offset(center.x, center.y - outerR - 6.dp.toPx()),
                            end = Offset(center.x, center.y - outerR + 8.dp.toPx()),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                        )

                        // Rotating degree ticks (every 5 deg, major every 30 deg)
                        rotate(degrees = dialRotation, pivot = center) {
                            for (deg in 0 until 360 step 5) {
                                val isMajor = deg % 30 == 0
                                val isNorth = deg == 0
                                val len = if (isMajor) 12.dp.toPx() else 6.dp.toPx()
                                val rad = Math.toRadians((deg - 90).toDouble())
                                val start = Offset(
                                    center.x + (outerR - len) * cos(rad).toFloat(),
                                    center.y + (outerR - len) * sin(rad).toFloat(),
                                )
                                val end = Offset(
                                    center.x + (outerR - 2.dp.toPx()) * cos(rad).toFloat(),
                                    center.y + (outerR - 2.dp.toPx()) * sin(rad).toFloat(),
                                )
                                drawLine(
                                    color = when {
                                        isNorth -> palette.destructiveInk
                                        isMajor -> palette.onSurface.copy(alpha = 0.55f)
                                        else -> palette.mutedText.copy(alpha = 0.35f)
                                    },
                                    start = start,
                                    end = end,
                                    strokeWidth = if (isNorth) 2.5.dp.toPx() else if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        }

                        // Qibla Pointer Needle
                        rotate(degrees = needleRotation, pivot = center) {
                            val needleTip = Offset(center.x, center.y - outerR * 0.72f)
                            val leftWing = Offset(center.x - 11.dp.toPx(), center.y)
                            val rightWing = Offset(center.x + 11.dp.toPx(), center.y)
                            val tailTip = Offset(center.x, center.y + outerR * 0.35f)

                            val frontPath = Path().apply {
                                moveTo(needleTip.x, needleTip.y)
                                lineTo(rightWing.x, rightWing.y)
                                lineTo(leftWing.x, leftWing.y)
                                close()
                            }
                            drawPath(path = frontPath, color = dialAccent)

                            val tailPath = Path().apply {
                                moveTo(tailTip.x, tailTip.y)
                                lineTo(rightWing.x, rightWing.y)
                                lineTo(leftWing.x, leftWing.y)
                                close()
                            }
                            drawPath(path = tailPath, color = palette.mutedText.copy(alpha = 0.35f))

                            // Kaaba badge dot near tip
                            drawCircle(
                                color = palette.surfaceCard,
                                radius = 6.dp.toPx(),
                                center = Offset(center.x, center.y - outerR * 0.78f),
                            )
                            drawCircle(
                                color = dialAccent,
                                radius = 4.dp.toPx(),
                                center = Offset(center.x, center.y - outerR * 0.78f),
                            )
                        }

                        // Center pivot cap
                        drawCircle(
                            color = palette.onSurface,
                            radius = 7.dp.toPx(),
                            center = center,
                        )
                        drawCircle(
                            color = palette.surfaceCard,
                            radius = 3.dp.toPx(),
                            center = center,
                        )
                    }
                }

                // True North Qibla Bearing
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

        // Sensor Calibration Note (prominent if low accuracy, calm tip otherwise)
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
