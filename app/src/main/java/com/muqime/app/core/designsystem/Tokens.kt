package com.muqime.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muqime.app.R
import kotlin.math.max
import kotlin.math.roundToInt

enum class ThemeMode { SYSTEM, LIGHT, DARK }

@kotlinx.serialization.Serializable
enum class LearnerGender { MEN, WOMEN }

enum class TextSizeMode(val scale: Float, val labelBn: String) {
    DEFAULT(1.0f, "সাধারণ"),
    LARGER(1.125f, "বড়"),
    LARGEST(1.25f, "সবচেয়ে বড়"),
}

const val MIN_FONT_SP = 14f
const val MAX_CHROME_EFFECTIVE_SCALE = 1.35f

fun scaledSp(baseSp: Float, size: TextSizeMode): TextUnit {
    return max(MIN_FONT_SP, (baseSp * size.scale).roundToInt().toFloat()).sp
}

/**
 * Scales compact UI chrome (bottom nav labels, segmented pills, compact badges, buttons)
 * while capping the combined `OS fontScale × TextSizeMode.scale` at [MAX_CHROME_EFFECTIVE_SCALE]
 * so double-scaling never crushes compact chrome on 360dp phones.
 * Reading/body/Quran/Tafsir text continues to use uncapped [scaledSp].
 */
fun scaledChromeSp(
    baseSp: Float,
    size: TextSizeMode,
    osFontScale: Float,
    minFloorSp: Float = MIN_FONT_SP,
): TextUnit {
    val safeOs = osFontScale.coerceAtLeast(1f)
    val clampedBase = max(minFloorSp, baseSp)
    val desiredEffectiveScale = (size.scale * safeOs).coerceAtMost(MAX_CHROME_EFFECTIVE_SCALE)
    val targetDp = clampedBase * desiredEffectiveScale
    return (targetDp / safeOs).sp
}

/**
 * Converts ASCII digits inside a version/status string (e.g. "0.12.0-audit") into Bengali digits
 * when Bangla mode is active, preserving letters, dots, and hyphens.
 */
fun localizeDigits(raw: String, isBn: Boolean): String {
    if (!isBn) return raw
    val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') append(bnDigits[ch - '0']) else append(ch)
        }
    }
}

val MuqimeSerifBengaliFont: FontFamily = FontFamily(
    Font(
        resId = R.font.noto_serif_bengali,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        resId = R.font.noto_serif_bengali,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        resId = R.font.noto_serif_bengali,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
    Font(
        resId = R.font.noto_serif_bengali,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
)

val BanglaPlatformStyle = PlatformTextStyle(includeFontPadding = true)

fun banglaStyle(base: TextStyle): TextStyle = base.copy(
    fontFamily = base.fontFamily ?: MuqimeSerifBengaliFont,
    letterSpacing = 0.sp,
    platformStyle = BanglaPlatformStyle,
)

fun banglaTabularStyle(base: TextStyle): TextStyle = banglaStyle(base).copy(
    fontFeatureSettings = "tnum",
)

object MuqimeSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val base = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object MuqimeRadius {
    val sm = 10.dp
    val row = 16.dp
    val opt = 18.dp
    val deck = 20.dp
    val card = 24.dp
    val sheet = 28.dp
    val pill = 999.dp
}

data class MuqimePalette(
    val surface: Color,
    val surfaceCard: Color,
    val surfaceRecessed: Color,
    val navSurface: Color,
    val navIndicator: Color,
    val onSurface: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val disabledText: Color,
    val primary: Color,
    val onPrimary: Color,
    val brandPine: Color,
    val onBrandPine: Color,
    val track: Color,
    val hairline: Color,
    val topHighlight: Color,
    val rowPress: Color,
    val heroTop: Color,
    val heroBottom: Color,
    val badgePeach: Color,
    val onBadgePeach: Color,
    val badgeWajib: Color,
    val onBadgeWajib: Color,
    val badgeSage: Color,
    val onBadgeSage: Color,
    val destructiveBg: Color,
    val destructiveInk: Color,
)

val LightMuqimePalette = MuqimePalette(
    surface = Color(0xFFFAF8F4),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceRecessed = Color(0xFFEFECE4),
    navSurface = Color(0xFFF3F0E9),
    navIndicator = Color(0xFFD9F4B4),
    onSurface = Color(0xFF12291E),
    secondaryText = Color(0xFF43574C),
    mutedText = Color(0xFF556B5F),
    disabledText = Color(0xFF7B9184),
    primary = Color(0xFFA8EA3B),
    onPrimary = Color(0xFF0E291B),
    brandPine = Color(0xFF123524),
    onBrandPine = Color(0xFFFFFFFF),
    track = Color(0xFFE0DDD4),
    hairline = Color(0x1712291E),
    topHighlight = Color(0x00FFFFFF),
    rowPress = Color(0x1F12291E),
    heroTop = Color(0xFF123524),
    heroBottom = Color(0xFF0D281B),
    badgePeach = Color(0xFFFBE9DF),
    onBadgePeach = Color(0xFF6B3E26),
    badgeWajib = Color(0xFFFEF3C7),
    onBadgeWajib = Color(0xFF78350F),
    badgeSage = Color(0xFFE5F2DF),
    onBadgeSage = Color(0xFF1E4D2B),
    destructiveBg = Color(0xFFFCEAEA),
    destructiveInk = Color(0xFF9F1D1D),
)

val DarkMuqimePalette = MuqimePalette(
    surface = Color(0xFF0C1410),
    surfaceCard = Color(0xFF131D18),
    surfaceRecessed = Color(0xFF192620),
    navSurface = Color(0xFF0F1914),
    navIndicator = Color(0xFF223328),
    onSurface = Color(0xFFF3F5F4),
    secondaryText = Color(0xFFAAB4AF),
    mutedText = Color(0xFF838F89),
    disabledText = Color(0xFF5A6560),
    primary = Color(0xFFA8EA3B),
    onPrimary = Color(0xFF0E291B),
    brandPine = Color(0xFFA8EA3B),
    onBrandPine = Color(0xFF0E291B),
    track = Color(0xFF223029),
    hairline = Color(0x14FFFFFF),
    topHighlight = Color(0x12FFFFFF),
    rowPress = Color(0x1FA8EA3B),
    heroTop = Color(0xFF12231B),
    heroBottom = Color(0xFF0D1712),
    badgePeach = Color(0xFF2D211A),
    onBadgePeach = Color(0xFFF3B895),
    badgeWajib = Color(0xFF2B2415),
    onBadgeWajib = Color(0xFFFCD34D),
    badgeSage = Color(0xFF1C2B22),
    onBadgeSage = Color(0xFFA8EA3B),
    destructiveBg = Color(0xFF321A1A),
    destructiveInk = Color(0xFFF49797),
)
