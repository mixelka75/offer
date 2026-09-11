package ru.offer.app.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Legacy screens still use these constants; the simulator uses semantic Material roles.
val Paper = Color(0xFFF9F7FD)
val Ink = Color(0xFF1D1B20)
val Muted = Color(0xFF625D69)
val Lime = Color(0xFFE9DDFF)
val Line = Color(0xFFCEC7D5)
val Lilac = Color(0xFFE5E0F2)
val Forest = Color(0xFF67508C)
val White = Color(0xFFFFFFFF)

private val LightColors = lightColorScheme(
    primary = Color(0xFF67508C), onPrimary = Color.White,
    primaryContainer = Color(0xFFEBDDFF), onPrimaryContainer = Color(0xFF25123E),
    secondary = Color(0xFF635B70), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9DEF8), onSecondaryContainer = Color(0xFF20182C),
    tertiary = Color(0xFF805158), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD9DE), onTertiaryContainer = Color(0xFF321017),
    background = Paper, onBackground = Ink, surface = Paper, onSurface = Ink,
    surfaceVariant = Color(0xFFE8E0ED), onSurfaceVariant = Color(0xFF494550),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF3EDF8),
    surfaceContainer = Color(0xFFEDE7F2), surfaceContainerHigh = Color(0xFFE7E1EC),
    surfaceContainerHighest = Color(0xFFE1DBE6),
    outline = Color(0xFF7B7482), outlineVariant = Line,
    error = Color(0xFFBA1A1A), onError = Color.White,
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFD3BAFB), onPrimary = Color(0xFF382354),
    primaryContainer = Color(0xFF4F396F), onPrimaryContainer = Color(0xFFEBDDFF),
    secondary = Color(0xFFCDC2DB), onSecondary = Color(0xFF352D41),
    secondaryContainer = Color(0xFF4B4358), onSecondaryContainer = Color(0xFFE9DEF8),
    tertiary = Color(0xFFF2B7C0), onTertiary = Color(0xFF4B252C),
    tertiaryContainer = Color(0xFF653B42), onTertiaryContainer = Color(0xFFFFD9DE),
    background = Color(0xFF151218), onBackground = Color(0xFFE8E0EB),
    surface = Color(0xFF151218), onSurface = Color(0xFFE8E0EB),
    surfaceVariant = Color(0xFF494550), onSurfaceVariant = Color(0xFFCEC4D4),
    surfaceContainerLowest = Color(0xFF100D13), surfaceContainerLow = Color(0xFF1D1921),
    surfaceContainer = Color(0xFF211D25), surfaceContainerHigh = Color(0xFF2C2730),
    surfaceContainerHighest = Color(0xFF37323B),
    outline = Color(0xFF978E9E), outlineVariant = Color(0xFF494550)
)

@Composable
fun OfferTheme(
    dynamicColor: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colors,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(32.dp)
        ),
        typography = Typography(
            headlineLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.8).sp),
            headlineMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 27.sp, lineHeight = 33.sp, letterSpacing = (-0.5).sp),
            headlineSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 30.sp),
            titleLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 21.sp, lineHeight = 27.sp, letterSpacing = (-0.3).sp),
            titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
            bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
            bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
            bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
            labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
            labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
        ), content = content
    )
}
