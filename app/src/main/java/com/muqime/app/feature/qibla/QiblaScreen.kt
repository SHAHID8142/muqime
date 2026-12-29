package com.muqime.app.feature.qibla

import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import com.muqime.app.core.model.CityPreset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    city: CityPreset,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = strings.lang == AppLanguage.BN
    val isDark = theme.isDark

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
    var pitchRad by remember { mutableFloatStateOf(0f) }
    var rollRad by remember { mutableFloatStateOf(0f) }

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
                    trueAzimuthDeg = QiblaCalculator.smoothAngle(trueAzimuthDeg, trueDeg, alpha = 0.18f)
                    pitchRad += 0.18f * (orientation[1] - pitchRad)
                    rollRad += 0.18f * (orientation[2] - rollRad)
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

    val motionEnabled = MuqimeMotion.rememberEnabled()
    val qiblaAccent by animateColorAsState(
        targetValue = if (isAligned) {
            if (isDark) palette.primary else Color(0xFF157A42)
        } else {
            if (isDark) Color(0xFFD4AF5A) else Color(0xFF164A32)
        },
        animationSpec = MuqimeMotion.colorTween(200, motionEnabled),
        label = "qiblaAccent",
    )

    val cityName = if (isBn) city.nameBn else city.id.replaceFirstChar { it.uppercase() }
    val needsCalibration = hasCompassSensor &&
        (sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
            sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW)

    val displayHeadingDeg = if (hasCompassSensor) trueAzimuthDeg.roundToInt() % 360 else qiblaBearing.roundToInt()
    val headingCardinal = QiblaCalculator.cardinalLabel(displayHeadingDeg.toDouble(), strings.lang)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Serene Centered Header (with optional native Back button when pushed from Home/More)
        Box(modifier = Modifier.fillMaxWidth()) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isBn) "ফিরে যান" else "Back",
                        tint = palette.onSurface,
                    )
                }
            }
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = palette.mutedText,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = cityName,
                        color = palette.mutedText,
                        fontSize = theme.sp(14f),
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {

            // Big Crisp Native-Style Heading Readout (e.g. ২৭৮° পশ্চিম)
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${QiblaCalculator.toLocalizedInteger(displayHeadingDeg, strings.lang)}°",
                    style = banglaTabularStyle(
                        TextStyle(
                            color = if (isAligned) qiblaAccent else palette.onSurface,
                            fontSize = theme.sp(38f),
                            fontWeight = FontWeight.Bold,
                            lineHeight = theme.sp(42f),
                        ),
                    ),
                )
                Text(
                    text = headingCardinal,
                    style = banglaStyle(
                        TextStyle(
                            color = if (isAligned) qiblaAccent else palette.secondaryText,
                            fontSize = theme.sp(20f),
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                    modifier = Modifier.padding(bottom = 5.dp),
                )
            }

            // Live Guidance Status Pill
            val guidanceText = when {
                !hasCompassSensor -> if (isBn) {
                    "কম্পাস সেন্সর নেই · কিবলা ${QiblaCalculator.toLocalizedDecimal(qiblaBearing, strings.lang)}°"
                } else {
                    "No compass sensor · Qibla ${QiblaCalculator.toLocalizedDecimal(qiblaBearing, strings.lang)}°"
                }
                isAligned -> if (isBn) "কিবলার দিক বরাবর আছেন" else "Facing Qibla"
                deltaToQibla > 0f -> {
                    val deg = QiblaCalculator.toLocalizedInteger(deltaToQibla.roundToInt(), strings.lang)
                    if (isBn) "কিবলার দিকে ডানে $deg° ঘোরান" else "Turn $deg° right toward Qibla"
                }
                else -> {
                    val deg = QiblaCalculator.toLocalizedInteger(abs(deltaToQibla).roundToInt(), strings.lang)
                    if (isBn) "কিবলার দিকে বামে $deg° ঘোরান" else "Turn $deg° left toward Qibla"
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(
                        if (isAligned) qiblaAccent.copy(alpha = 0.14f) else palette.surfaceRecessed,
                    )
                    .padding(horizontal = 14.dp, vertical = 5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (isAligned) Icons.Rounded.CheckCircle else Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = if (isAligned) qiblaAccent else palette.mutedText,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = guidanceText,
                        style = banglaStyle(
                            TextStyle(
                                color = if (isAligned) qiblaAccent else palette.onSurface,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                }
            }
        }

        // Hardware-Grade Sculpted Islamic Qibla Instrument (Light Ceramic / Dark Machined Obsidian)
        IslamicHardwareCompassDial(
            azimuthDeg = if (hasCompassSensor) trueAzimuthDeg else 0f,
            qiblaBearingDeg = qiblaBearing.toFloat(),
            deltaToQiblaDeg = if (hasCompassSensor) deltaToQibla else qiblaBearing.toFloat(),
            pitchRad = pitchRad,
            rollRad = rollRad,
            isAligned = isAligned,
            isDark = isDark,
            lang = strings.lang,
            accentColor = qiblaAccent,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .aspectRatio(1f),
        )

        // Clean Native-Style Spec Rows (matching Android native compass NL / EL / Elevation clarity)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
        ) {
            CompassSpecRow(
                label = if (isBn) "কিবলার কোণ" else "Qibla Bearing",
                value = "${QiblaCalculator.toLocalizedDecimal(qiblaBearing, strings.lang)}° ${QiblaCalculator.cardinalLabel(qiblaBearing, strings.lang)}",
                valueColor = qiblaAccent,
            )
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            CompassSpecRow(
                label = if (isBn) "কাবা শরীফ থেকে দূরত্ব" else "Distance to Kaaba",
                value = if (isBn) {
                    "${QiblaCalculator.toLocalizedNumber(distanceKm, strings.lang)} কিমি"
                } else {
                    "${QiblaCalculator.toLocalizedNumber(distanceKm, strings.lang)} km"
                },
                valueColor = palette.onSurface,
            )
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            CompassSpecRow(
                label = if (isBn) "অক্ষাংশ ও দ্রাঘিমাংশ" else "Coordinates",
                value = "${QiblaCalculator.formatDms(city.latitude, true, strings.lang)}  ·  ${QiblaCalculator.formatDms(city.longitude, false, strings.lang)}",
                valueColor = palette.secondaryText,
                compact = true,
            )
        }

        // Subtle Calibration Strip (elevated alert only when accuracy is Low/Unreliable)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (needsCalibration) palette.destructiveBg else palette.surfaceRecessed.copy(alpha = 0.65f),
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (needsCalibration) Icons.Rounded.WarningAmber else Icons.Rounded.Explore,
                contentDescription = null,
                tint = if (needsCalibration) palette.destructiveInk else palette.mutedText,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = if (needsCalibration) {
                    if (isBn) {
                        "কম্পাস ক্যালিব্রেট প্রয়োজন — ফোনটি বাতাসে ৮ (∞) আকারে ঘোরান ও চুম্বক থেকে দূরে রাখুন।"
                    } else {
                        "Calibration needed — wave phone in a figure-8 (∞) away from metal."
                    }
                } else {
                    if (isBn) {
                        "সঠিক ফলের জন্য ফোন সমতল রাখুন (মাঝের ক্রস চিহ্ন মিলিয়ে নিন) এবং ধাতব বস্তু থেকে দূরে থাকুন।"
                    } else {
                        "Keep phone flat (align the center crosshair) and away from magnets."
                    }
                },
                style = banglaStyle(
                    TextStyle(
                        color = if (needsCalibration) palette.destructiveInk else palette.mutedText,
                        fontSize = theme.sp(14f),
                        lineHeight = theme.sp(21f),
                    ),
                ),
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CompassSpecRow(
    label: String,
    value: String,
    valueColor: Color,
    compact: Boolean = false,
) {
    val theme = LocalMuqimeTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = banglaStyle(
                TextStyle(
                    color = theme.palette.mutedText,
                    fontSize = theme.sp(14f),
                    fontWeight = FontWeight.Medium,
                ),
            ),
            modifier = Modifier.weight(0.45f),
        )
        Text(
            text = value,
            style = banglaTabularStyle(
                TextStyle(
                    color = valueColor,
                    fontSize = theme.sp(if (compact) 14f else 14.5f),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                ),
            ),
            modifier = Modifier.weight(0.55f),
        )
    }
}

@Composable
private fun IslamicHardwareCompassDial(
    azimuthDeg: Float,
    qiblaBearingDeg: Float,
    deltaToQiblaDeg: Float,
    pitchRad: Float,
    rollRad: Float,
    isAligned: Boolean,
    isDark: Boolean,
    lang: AppLanguage,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val northColor = if (isDark) Color(0xFFFF6B57) else Color(0xFFD64538)
    val goldColor = Color(0xFFD4AF5A)
    val dialSurfaceTop = if (isDark) Color(0xFF424B46) else Color(0xFFFFFFFF)
    val dialSurfaceMid = if (isDark) Color(0xFF1F2522) else Color(0xFFF3F7F4)
    val dialSurfaceBottom = if (isDark) Color(0xFF0C0F0E) else Color(0xFFD7E2DA)
    val innerWellTop = if (isDark) Color(0xFF0D100F) else Color(0xFFE7EFE9)
    val innerWellBottom = if (isDark) Color(0xFF1C221F) else Color(0xFFFFFFFF)
    val tickPrimary = if (isDark) Color(0xFFE8EFEA) else Color(0xFF193024)
    val tickMuted = if (isDark) Color(0xFF5A6660) else Color(0xFFAAB9AE)
    val bezelBorderTop = if (isDark) Color(0x70FFFFFF) else Color(0xFFFFFFFF)
    val bezelBorderBottom = if (isDark) Color(0x44000000) else Color(0x2812291E)

    val kaabaBitmap = ImageBitmap.imageResource(id = R.drawable.kaaba_qibla_clay)
    val kaabaScale by animateFloatAsState(
        targetValue = if (isAligned) 1.12f else 1.0f,
        animationSpec = tween(durationMillis = 180),
        label = "kaabaScale",
    )

    val degreePaint = remember(isDark) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (if (isDark) Color(0xFFB5C0B9) else Color(0xFF475B50)).toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val cardinalPaint = remember(isDark) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension / 2f
        val outerHaloTickR = maxR * 0.96f
        val bezelOuterR = maxR * 0.87f
        val bezelInnerR = maxR * 0.76f
        val degreeRingR = maxR * 0.675f
        val tickOuterR = maxR * 0.585f
        val tickInnerR = maxR * 0.495f
        val cardinalR = maxR * 0.365f
        val centerCapR = maxR * 0.235f

        // 0. Delicate Architectural Outer Scale Arcs (Reference 2 precision detail — faded at poles)
        for (deg in 0 until 360 step 3) {
            val rad = (deg - 90f) * PI / 180.0
            // Fade symmetrically near top (0°/360°) and bottom (180°)
            val sinAbs = abs(sin(deg * PI / 180.0)).toFloat()
            if (sinAbs > 0.35f) {
                val alphaFactor = ((sinAbs - 0.35f) / 0.65f).coerceIn(0f, 1f) * 0.28f
                val inner = bezelOuterR + 4.dp.toPx()
                val outer = outerHaloTickR - 1.dp.toPx()
                drawLine(
                    color = (if (isAligned) accentColor else tickMuted).copy(alpha = alphaFactor),
                    start = Offset(
                        center.x + inner * cos(rad).toFloat(),
                        center.y + inner * sin(rad).toFloat(),
                    ),
                    end = Offset(
                        center.x + outer * cos(rad).toFloat(),
                        center.y + outer * sin(rad).toFloat(),
                    ),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // 1. Soft Ambient Sanctuary Halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (isAligned) accentColor.copy(alpha = 0.24f) else accentColor.copy(alpha = if (isDark) 0.08f else 0.06f),
                    Color.Transparent,
                ),
                center = center,
                radius = maxR,
            ),
            radius = maxR,
            center = center,
        )

        // 2. Sculpted Cast Shadow under Hardware Bezel
        drawIntoCanvas { canvas ->
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (if (isDark) Color(0x99000000) else Color(0x2812291E)).toArgb()
                maskFilter = BlurMaskFilter(18.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.nativeCanvas.drawCircle(
                center.x,
                center.y + 8.dp.toPx(),
                bezelOuterR,
                shadowPaint,
            )
        }

        // 3. Outer Machined Anodized / Sculpted Ceramic Bezel Body (3-stop specular metallic sheen)
        drawCircle(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to dialSurfaceTop,
                    0.42f to dialSurfaceMid,
                    1.0f to dialSurfaceBottom,
                ),
                startY = center.y - bezelOuterR,
                endY = center.y + bezelOuterR,
            ),
            radius = bezelOuterR,
            center = center,
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(bezelBorderTop, Color.Transparent, bezelBorderBottom),
                startY = center.y - bezelOuterR,
                endY = center.y + bezelOuterR,
            ),
            radius = bezelOuterR,
            center = center,
            style = Stroke(width = 1.6.dp.toPx()),
        )

        // Subtle recessed outer groove channel for the Qibla track
        val trackR = (bezelOuterR + bezelInnerR) / 2f
        drawCircle(
            color = if (isDark) Color(0x40000000) else Color(0x1212291E),
            radius = trackR,
            center = center,
            style = Stroke(width = 5.dp.toPx()),
        )

        // 4. Recessed Inner Instrument Face with radial studio depth
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(innerWellTop, innerWellBottom),
                startY = center.y - bezelInnerR,
                endY = center.y + bezelInnerR,
            ),
            radius = bezelInnerR,
            center = center,
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (isDark) Color(0x66000000) else Color(0x2212291E),
                    Color.Transparent,
                    if (isDark) Color(0x22FFFFFF) else Color(0xCCFFFFFF),
                ),
                startY = center.y - bezelInnerR,
                endY = center.y + bezelInnerR,
            ),
            radius = bezelInnerR,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )

        // 5. Subtle Islamic 8-Point Rub el Hizb Filigree Watermark inside the well
        drawIslamicRubElHizb(
            center = center,
            radius = cardinalR * 0.92f,
            color = (if (isDark) goldColor else Color(0xFF164A32)).copy(alpha = if (isDark) 0.08f else 0.06f),
            rotationDeg = -azimuthDeg * 0.25f,
        )

        // 6. Native-Style Swept Qibla Arc along the Outer Bezel Track (from 12 o'clock to Kaaba)
        val arcTopLeft = Offset(center.x - trackR, center.y - trackR)
        val arcSize = Size(trackR * 2f, trackR * 2f)
        drawArc(
            color = accentColor.copy(alpha = if (isAligned) 0.95f else 0.88f),
            startAngle = -90f,
            sweepAngle = if (isAligned) 360f else deltaToQiblaDeg,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round),
        )

        // 7. Rotating Precision Degree Ring (180 hairline ticks every 2°, 12 degree numbers, N/E/S/W)
        degreePaint.textSize = 11.dp.toPx()
        cardinalPaint.textSize = 15.dp.toPx()

        for (deg in 0 until 360 step 2) {
            val screenAngleDeg = deg - azimuthDeg - 90f
            val rad = screenAngleDeg * PI / 180.0
            val isMajor30 = deg % 30 == 0
            val isTen = deg % 10 == 0
            val isNorth = deg == 0

            // Distance from 12 o'clock (top) for subtle native tick highlight fan
            val distFromTop = abs(QiblaCalculator.shortestAngleDelta(azimuthDeg, deg.toFloat()))
            val nearTopFactor = (1f - (distFromTop / 24f)).coerceIn(0f, 1f)

            val outer = tickOuterR
            val inner = when {
                isMajor30 -> tickInnerR - 4.dp.toPx()
                isTen -> tickInnerR + 1.dp.toPx()
                else -> tickInnerR + 4.dp.toPx()
            }
            val start = Offset(
                center.x + inner * cos(rad).toFloat(),
                center.y + inner * sin(rad).toFloat(),
            )
            val end = Offset(
                center.x + outer * cos(rad).toFloat(),
                center.y + outer * sin(rad).toFloat(),
            )
            val tickColor = when {
                isNorth -> northColor
                nearTopFactor > 0.1f -> Color(
                    red = tickMuted.red + (accentColor.red - tickMuted.red) * nearTopFactor,
                    green = tickMuted.green + (accentColor.green - tickMuted.green) * nearTopFactor,
                    blue = tickMuted.blue + (accentColor.blue - tickMuted.blue) * nearTopFactor,
                    alpha = 0.45f + 0.55f * nearTopFactor,
                )
                isMajor30 -> tickPrimary.copy(alpha = 0.72f)
                else -> tickMuted.copy(alpha = 0.48f)
            }
            drawLine(
                color = tickColor,
                start = start,
                end = end,
                strokeWidth = when {
                    isNorth -> 2.4.dp.toPx()
                    isMajor30 -> 1.6.dp.toPx()
                    else -> 1.dp.toPx()
                },
                cap = StrokeCap.Round,
            )

            // Degree labels every 30° (always upright!)
            if (isMajor30) {
                val tx = center.x + degreeRingR * cos(rad).toFloat()
                val ty = center.y + degreeRingR * sin(rad).toFloat() + degreePaint.textSize * 0.35f
                val label = QiblaCalculator.toLocalizedInteger(deg, lang)
                drawIntoCanvas { canvas ->
                    degreePaint.color = (if (isNorth) northColor else if (isDark) Color(0xFFB8C4BC) else Color(0xFF475B50)).toArgb()
                    canvas.nativeCanvas.drawText(label, tx, ty, degreePaint)
                }
            }
        }

        // Crisp small North chevron cleanly inside the tick ring (never collides with 12 o'clock marker!)
        rotate(degrees = -azimuthDeg, pivot = center) {
            val baseY = center.y - tickInnerR + 9.dp.toPx()
            val northTri = Path().apply {
                moveTo(center.x, baseY - 6.dp.toPx())
                lineTo(center.x - 4.2.dp.toPx(), baseY + 1.dp.toPx())
                lineTo(center.x + 4.2.dp.toPx(), baseY + 1.dp.toPx())
                close()
            }
            drawPath(path = northTri, color = northColor)
        }

        // Cardinal Letters (N / E / S / W or উ / পূ / দ / প), always upright!
        val cardinals = if (lang == AppLanguage.BN) {
            listOf(0 to "উ", 90 to "পূ", 180 to "দ", 270 to "প")
        } else {
            listOf(0 to "N", 90 to "E", 180 to "S", 270 to "W")
        }
        cardinals.forEach { (deg, text) ->
            val rad = (deg - azimuthDeg - 90f) * PI / 180.0
            val cx = center.x + cardinalR * cos(rad).toFloat()
            val cy = center.y + cardinalR * sin(rad).toFloat() + cardinalPaint.textSize * 0.36f
            drawIntoCanvas { canvas ->
                cardinalPaint.color = if (deg == 0) northColor.toArgb() else tickPrimary.toArgb()
                canvas.nativeCanvas.drawText(text, cx, cy, cardinalPaint)
            }
        }

        // 8. Fixed 12 O'clock Reference Pointer Triangle cleanly above the outer bezel (zero overlap with North!)
        val topTri = Path().apply {
            moveTo(center.x, center.y - bezelOuterR - 12.dp.toPx())
            lineTo(center.x - 6.5.dp.toPx(), center.y - bezelOuterR - 3.dp.toPx())
            lineTo(center.x + 6.5.dp.toPx(), center.y - bezelOuterR - 3.dp.toPx())
            close()
        }
        drawPath(path = topTri, color = if (isAligned) accentColor else tickPrimary)
        // Precision index notch right on the top bezel rim
        drawLine(
            color = accentColor,
            start = Offset(center.x, center.y - bezelOuterR + 1.dp.toPx()),
            end = Offset(center.x, center.y - bezelInnerR - 1.dp.toPx()),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // 9. Sculpted Center Bezel + Tear-Drop Qibla Sight Beak (Reference 2 precision detail!)
        val qiblaRelAngleDeg = qiblaBearingDeg - azimuthDeg
        val qiblaScreenRad = (qiblaRelAngleDeg - 90f) * PI / 180.0
        val kaabaCenter = Offset(
            center.x + trackR * cos(qiblaScreenRad).toFloat(),
            center.y + trackR * sin(qiblaScreenRad).toFloat(),
        )

        // Luminous sight hairline from sculpted center beak to Kaaba Medallion
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(accentColor.copy(alpha = 0.72f), accentColor.copy(alpha = 0.16f)),
                start = Offset(
                    center.x + (centerCapR * 1.28f) * cos(qiblaScreenRad).toFloat(),
                    center.y + (centerCapR * 1.28f) * sin(qiblaScreenRad).toFloat(),
                ),
                end = Offset(
                    center.x + (trackR - 15.dp.toPx()) * cos(qiblaScreenRad).toFloat(),
                    center.y + (trackR - 15.dp.toPx()) * sin(qiblaScreenRad).toFloat(),
                ),
            ),
            start = Offset(
                center.x + (centerCapR * 1.28f) * cos(qiblaScreenRad).toFloat(),
                center.y + (centerCapR * 1.28f) * sin(qiblaScreenRad).toFloat(),
            ),
            end = Offset(
                center.x + (trackR - 15.dp.toPx()) * cos(qiblaScreenRad).toFloat(),
                center.y + (trackR - 15.dp.toPx()) * sin(qiblaScreenRad).toFloat(),
            ),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Machined tear-drop pointer collar wrapping around center cap pointing at Qibla
        rotate(degrees = qiblaRelAngleDeg, pivot = center) {
            val beakR = centerCapR * 1.38f
            val collarR = centerCapR * 1.08f
            val beakPath = Path().apply {
                moveTo(center.x, center.y - beakR)
                lineTo(center.x + collarR * 0.56f, center.y - collarR * 0.78f)
                lineTo(center.x - collarR * 0.56f, center.y - collarR * 0.78f)
                close()
            }
            drawPath(path = beakPath, color = accentColor)
        }

        // Sculpted Center Cap + Live 2-Axis Bubble Level Crosshair
        drawCircle(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to dialSurfaceTop,
                    0.5f to dialSurfaceMid,
                    1.0f to dialSurfaceBottom,
                ),
                startY = center.y - centerCapR,
                endY = center.y + centerCapR,
            ),
            radius = centerCapR,
            center = center,
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (isAligned) accentColor else bezelBorderTop,
                    accentColor.copy(alpha = if (isAligned) 0.7f else 0.25f),
                ),
                startY = center.y - centerCapR,
                endY = center.y + centerCapR,
            ),
            radius = centerCapR,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )

        // Fixed target crosshair
        val crossLen = centerCapR * 0.52f
        val fixedCrossColor = tickMuted.copy(alpha = 0.45f)
        drawLine(fixedCrossColor, Offset(center.x - crossLen, center.y), Offset(center.x + crossLen, center.y), 1.2.dp.toPx())
        drawLine(fixedCrossColor, Offset(center.x, center.y - crossLen), Offset(center.x, center.y + crossLen), 1.2.dp.toPx())

        // Live floating bubble-level crosshair driven by pitch/roll
        val maxOffsetPx = centerCapR * 0.45f
        val bubbleDx = (rollRad / 0.6f).coerceIn(-1f, 1f) * maxOffsetPx
        val bubbleDy = (-pitchRad / 0.6f).coerceIn(-1f, 1f) * maxOffsetPx
        val bubbleCenter = Offset(center.x + bubbleDx, center.y + bubbleDy)
        val isLevel = abs(rollRad) < 0.07f && abs(pitchRad) < 0.07f
        val liveCrossLen = centerCapR * 0.34f
        val liveCrossColor = if (isAligned || isLevel) accentColor else tickPrimary
        if (isLevel) {
            drawCircle(
                color = accentColor.copy(alpha = 0.20f),
                radius = 7.dp.toPx(),
                center = center,
            )
            drawCircle(
                color = accentColor,
                radius = 5.dp.toPx(),
                center = center,
                style = Stroke(width = 1.4.dp.toPx()),
            )
        }
        drawLine(liveCrossColor, Offset(bubbleCenter.x - liveCrossLen, bubbleCenter.y), Offset(bubbleCenter.x + liveCrossLen, bubbleCenter.y), 1.8.dp.toPx(), StrokeCap.Round)
        drawLine(liveCrossColor, Offset(bubbleCenter.x, bubbleCenter.y - liveCrossLen), Offset(bubbleCenter.x, bubbleCenter.y + liveCrossLen), 1.8.dp.toPx(), StrokeCap.Round)

        // 10. Real 3D Kaaba Clay Icon floating directly on the Qibla Bearing (container-free!)
        drawKaabaIcon(
            center = kaabaCenter,
            kaabaBitmap = kaabaBitmap,
            iconSizePx = 40.dp.toPx() * kaabaScale,
            haloColor = if (isAligned) accentColor else goldColor,
            isAligned = isAligned,
        )
    }
}

private fun DrawScope.drawIslamicRubElHizb(
    center: Offset,
    radius: Float,
    color: Color,
    rotationDeg: Float,
) {
    val side = radius * 1.42f
    val half = side / 2f
    listOf(rotationDeg, rotationDeg + 45f).forEach { angle ->
        rotate(degrees = angle, pivot = center) {
            drawRect(
                color = color,
                topLeft = Offset(center.x - half, center.y - half),
                size = Size(side, side),
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawKaabaIcon(
    center: Offset,
    kaabaBitmap: ImageBitmap,
    iconSizePx: Float,
    haloColor: Color,
    isAligned: Boolean,
) {
    // Subtle luminous glow behind the 3D Kaaba icon (no container box!)
    val haloRadius = iconSizePx * (if (isAligned) 0.92f else 0.72f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                haloColor.copy(alpha = if (isAligned) 0.45f else 0.24f),
                Color.Transparent,
            ),
            center = center,
            radius = haloRadius,
        ),
        radius = haloRadius,
        center = center,
    )
    val sz = iconSizePx.roundToInt()
    val dstOffset = IntOffset(
        x = (center.x - sz / 2f).roundToInt(),
        y = (center.y - sz / 2f).roundToInt(),
    )
    drawImage(
        image = kaabaBitmap,
        dstOffset = dstOffset,
        dstSize = IntSize(sz, sz),
    )
}
