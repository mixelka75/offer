package ru.offer.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** User-selectable theme mode persisted locally. */
enum class ThemeMode(val key: String, val label: String) {
    System("system", "Системная"),
    Light("light", "Светлая"),
    Dark("dark", "Тёмная");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.find { it.key == key } ?: System
    }
}

/** Semantic and brand-editorial color tokens complementing Material 3 [ColorScheme]. */
@Immutable
data class OfferExtraColors(
    val heroContainer: Color,
    val onHeroContainer: Color,
    val heroMuted: Color,
    val heroAccent: Color,
    val onHeroAccent: Color,
    val dockContainer: Color,
    val dockActiveBg: Color,
    val dockActiveFg: Color,
    val dockInactiveFg: Color,
    val cardBorder: Color,
    val cardSurface: Color,
    val softTile: Color,
    val warmTile: Color,
    val mintTile: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val neutralContainer: Color,
    val onNeutralContainer: Color,
)

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF14533E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD9F1E4),
        onPrimaryContainer = Color(0xFF0A2E21),
        secondary = Color(0xFF2E473D),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE7ECE7),
        onSecondaryContainer = Color(0xFF192B24),
        tertiary = Color(0xFF9C5221),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFBE9D7),
        onTertiaryContainer = Color(0xFF492208),
        background = Color(0xFFF3F2EE),
        onBackground = Color(0xFF121715),
        surface = Color(0xFFF3F2EE),
        onSurface = Color(0xFF121715),
        surfaceVariant = Color(0xFFE6E6E0),
        onSurfaceVariant = Color(0xFF56605A),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8F8F5),
        surfaceContainer = Color(0xFFEBEBE5),
        surfaceContainerHigh = Color(0xFFE2E3DC),
        surfaceContainerHighest = Color(0xFFD8DAD2),
        outline = Color(0xFF7D8982),
        outlineVariant = Color(0xFFDDDFD8),
        error = Color(0xFFC2352B),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFDE8E6),
        onErrorContainer = Color(0xFF5C110C),
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFF83E3B8),
        onPrimary = Color(0xFF07261A),
        primaryContainer = Color(0xFF163D2E),
        onPrimaryContainer = Color(0xFFC9F6E1),
        secondary = Color(0xFFACC0B6),
        onSecondary = Color(0xFF182A22),
        secondaryContainer = Color(0xFF21302A),
        onSecondaryContainer = Color(0xFFD6E5DE),
        tertiary = Color(0xFFF3B786),
        onTertiary = Color(0xFF422108),
        tertiaryContainer = Color(0xFF432915),
        onTertiaryContainer = Color(0xFFFDE3CD),
        background = Color(0xFF0A0D0C),
        onBackground = Color(0xFFEDF2EF),
        surface = Color(0xFF0A0D0C),
        onSurface = Color(0xFFEDF2EF),
        surfaceVariant = Color(0xFF1F2824),
        onSurfaceVariant = Color(0xFF96A69E),
        surfaceContainerLowest = Color(0xFF111715),
        surfaceContainerLow = Color(0xFF151C19),
        surfaceContainer = Color(0xFF1B231F),
        surfaceContainerHigh = Color(0xFF232D28),
        surfaceContainerHighest = Color(0xFF2C3832),
        outline = Color(0xFF66756E),
        outlineVariant = Color(0xFF242F2A),
        error = Color(0xFFF59890),
        onError = Color(0xFF54110C),
        errorContainer = Color(0xFF4A1916),
        onErrorContainer = Color(0xFFFFDAD6),
    )

private val LightExtraColors =
    OfferExtraColors(
        heroContainer = Color(0xFF112A21),
        onHeroContainer = Color(0xFFF5F8F5),
        heroMuted = Color(0xFFB3CCC0),
        heroAccent = Color(0xFFD4F56B),
        onHeroAccent = Color(0xFF112119),
        dockContainer = Color(0xFF141C19),
        dockActiveBg = Color(0xFFD4F56B),
        dockActiveFg = Color(0xFF112119),
        dockInactiveFg = Color(0xFF93A59C),
        cardBorder = Color(0xFFE3E4DD),
        cardSurface = Color(0xFFFFFFFF),
        softTile = Color(0xFFEAEAE3),
        warmTile = Color(0xFFF5ECE0),
        mintTile = Color(0xFFE0F0E7),
        successContainer = Color(0xFFD9F3E5),
        onSuccessContainer = Color(0xFF0C4830),
        warningContainer = Color(0xFFFDEDD8),
        onWarningContainer = Color(0xFF7A410B),
        infoContainer = Color(0xFFE4EEFA),
        onInfoContainer = Color(0xFF1C4472),
        neutralContainer = Color(0xFFEBECE6),
        onNeutralContainer = Color(0xFF49544E),
    )

private val DarkExtraColors =
    OfferExtraColors(
        heroContainer = Color(0xFF163428),
        onHeroContainer = Color(0xFFEDF6F1),
        heroMuted = Color(0xFFA0C0B2),
        heroAccent = Color(0xFFD4F56B),
        onHeroAccent = Color(0xFF112119),
        dockContainer = Color(0xFF17201C),
        dockActiveBg = Color(0xFFD4F56B),
        dockActiveFg = Color(0xFF112119),
        dockInactiveFg = Color(0xFF8EA197),
        cardBorder = Color(0xFF232E29),
        cardSurface = Color(0xFF141B18),
        softTile = Color(0xFF1B231F),
        warmTile = Color(0xFF2A2118),
        mintTile = Color(0xFF152921),
        successContainer = Color(0xFF133728),
        onSuccessContainer = Color(0xFF8AE5BC),
        warningContainer = Color(0xFF392712),
        onWarningContainer = Color(0xFFF7C686),
        infoContainer = Color(0xFF172A40),
        onInfoContainer = Color(0xFF9AC3F2),
        neutralContainer = Color(0xFF202A25),
        onNeutralContainer = Color(0xFFB0C0B8),
    )

private fun dynamicExtraColors(colors: ColorScheme, darkTheme: Boolean): OfferExtraColors =
    OfferExtraColors(
        heroContainer = colors.primaryContainer,
        onHeroContainer = colors.onPrimaryContainer,
        heroMuted = colors.onPrimaryContainer.copy(alpha = 0.78f),
        heroAccent = colors.primary,
        onHeroAccent = colors.onPrimary,
        dockContainer = if (darkTheme) colors.surfaceContainerHigh else colors.inverseSurface,
        dockActiveBg = colors.primaryContainer,
        dockActiveFg = colors.onPrimaryContainer,
        dockInactiveFg =
            if (darkTheme) colors.onSurfaceVariant else colors.inverseOnSurface.copy(alpha = 0.72f),
        cardBorder = colors.outlineVariant.copy(alpha = if (darkTheme) 0.5f else 0.7f),
        cardSurface = if (darkTheme) colors.surfaceContainerLow else colors.surfaceContainerLowest,
        softTile = colors.surfaceContainer,
        warmTile = colors.tertiaryContainer.copy(alpha = 0.55f),
        mintTile = colors.secondaryContainer.copy(alpha = 0.75f),
        successContainer = if (darkTheme) Color(0xFF133728) else Color(0xFFD9F3E5),
        onSuccessContainer = if (darkTheme) Color(0xFF8AE5BC) else Color(0xFF0C4830),
        warningContainer = if (darkTheme) Color(0xFF392712) else Color(0xFFFDEDD8),
        onWarningContainer = if (darkTheme) Color(0xFFF7C686) else Color(0xFF7A410B),
        infoContainer = colors.secondaryContainer,
        onInfoContainer = colors.onSecondaryContainer,
        neutralContainer = colors.surfaceContainerHigh,
        onNeutralContainer = colors.onSurfaceVariant,
    )

val LocalOfferColors = staticCompositionLocalOf { LightExtraColors }

object OfferTokens {
    val colors: OfferExtraColors
        @Composable @ReadOnlyComposable get() = LocalOfferColors.current
}

private val OfferShapes =
    Shapes(
        extraSmall = RoundedCornerShape(10.dp),
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

private val OfferTypography =
    Typography(
        displayMedium =
            TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                letterSpacing = (-1.1).sp,
            ),
        displaySmall =
            TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 35.sp,
                letterSpacing = (-0.8).sp,
            ),
        headlineLarge =
            TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                lineHeight = 33.sp,
                letterSpacing = (-0.6).sp,
            ),
        headlineMedium =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.4).sp,
            ),
        headlineSmall =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp,
                lineHeight = 25.sp,
                letterSpacing = (-0.25).sp,
            ),
        titleLarge =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.5.sp,
                lineHeight = 23.sp,
                letterSpacing = (-0.2).sp,
            ),
        titleMedium =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp,
                lineHeight = 21.sp,
                letterSpacing = (-0.1).sp,
            ),
        titleSmall =
            TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp),
        bodyLarge = TextStyle(fontSize = 15.5.sp, lineHeight = 23.sp),
        bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
        bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 18.sp),
        labelLarge =
            TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp),
        labelMedium =
            TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.2.sp,
            ),
    )

@Composable
fun OfferTheme(
    dynamicColor: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colors =
        when {
            useDynamic ->
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            darkTheme -> DarkColors
            else -> LightColors
        }
    val extraColors =
        when {
            useDynamic -> dynamicExtraColors(colors, darkTheme)
            darkTheme -> DarkExtraColors
            else -> LightExtraColors
        }
    CompositionLocalProvider(LocalOfferColors provides extraColors) {
        MaterialTheme(
            colorScheme = colors,
            shapes = OfferShapes,
            typography = OfferTypography,
            content = content,
        )
    }
}
