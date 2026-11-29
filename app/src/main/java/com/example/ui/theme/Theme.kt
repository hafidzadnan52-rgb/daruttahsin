package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold),
    Font(R.font.outfit, FontWeight.ExtraBold)
)

val DmSansFontFamily = FontFamily(
    Font(R.font.dm_sans, FontWeight.Normal),
    Font(R.font.dm_sans, FontWeight.Medium),
    Font(R.font.dm_sans, FontWeight.SemiBold),
    Font(R.font.dm_sans, FontWeight.Bold)
)

val IbmPlexMonoFontFamily = FontFamily(
    Font(R.font.ibm_plex_mono, FontWeight.Medium),
    Font(R.font.ibm_plex_mono, FontWeight.SemiBold)
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

object BrandColors {
    val Ink = Color(0xFF222B26)
    val InkSoft = Color(0xFF5B6B62)
    val InkFaint = Color(0xFF8D9E95)
    val Bg = Color(0xFFF2F5F1)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceAlt = Color(0xFFE6EBE7)
    val Border = Color(0xFFDDE3DE)
    val Primary = Color(0xFF2D5A45)
    val PrimaryDeep = Color(0xFF0B5A3F)
    val PrimaryHover = Color(0xFF224736)
    val PrimarySoft = Color(0xFFE2EDE7)
    val Gold = Color(0xFFC2872E)
    val GoldSoft = Color(0xFFFBF2E3)
    val Danger = Color(0xFFC95147)
    val DangerSoft = Color(0xFFFBEBE9)
    val Info = Color(0xFF3F6AA3)
    val InfoSoft = Color(0xFFEAF1F9)
    val SuccessGreen = Color(0xFF2F9E63)
    val WarningAmber = Color(0xFFE0A526)
}

private val DaruttahsinLightColorScheme = lightColorScheme(
    primary = BrandColors.Primary,
    onPrimary = Color.White,
    primaryContainer = BrandColors.PrimarySoft,
    onPrimaryContainer = BrandColors.PrimaryDeep,
    secondary = BrandColors.Gold,
    onSecondary = Color.White,
    secondaryContainer = BrandColors.GoldSoft,
    onSecondaryContainer = Color(0xFF4A3109),
    tertiary = BrandColors.Info,
    onTertiary = Color.White,
    tertiaryContainer = BrandColors.InfoSoft,
    onTertiaryContainer = BrandColors.Info,
    background = BrandColors.Bg,
    onBackground = BrandColors.Ink,
    surface = BrandColors.Surface,
    onSurface = BrandColors.Ink,
    surfaceVariant = BrandColors.SurfaceAlt,
    onSurfaceVariant = BrandColors.InkSoft,
    outline = BrandColors.Border,
    outlineVariant = BrandColors.SurfaceAlt,
    error = BrandColors.Danger,
    onError = Color.White,
    errorContainer = BrandColors.DangerSoft,
    onErrorContainer = BrandColors.Danger
)

val DaruttahsinTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    titleMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

val DaruttahsinShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun DaruttahsinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DaruttahsinLightColorScheme,
        typography = DaruttahsinTypography,
        shapes = DaruttahsinShapes,
        content = content
    )
}
