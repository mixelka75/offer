package ru.offer.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Paper = Color(0xFFF5F4F0)
val Ink = Color(0xFF222C25)
val Muted = Color(0xFF777D73)
val Lime = Color(0xFFD6F478)
val Line = Color(0xFFE4E5DC)
val Lilac = Color(0xFFE9E3F6)
val Forest = Color(0xFF344C39)
val White = Color(0xFFFFFFFF)

@Composable
fun OfferTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink, onPrimary = White, primaryContainer = Lime, onPrimaryContainer = Ink,
            secondary = Forest, secondaryContainer = Lilac, onSecondaryContainer = Ink,
            background = Paper, onBackground = Ink, surface = Paper, onSurface = Ink,
            surfaceVariant = Color(0xFFECEEE5), onSurfaceVariant = Muted,
            outline = Muted, outlineVariant = Line, error = Color(0xFFB74D38)
        ),
        typography = Typography(
            headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-1).sp),
            headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 33.sp, letterSpacing = (-0.7).sp),
            titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 26.sp, letterSpacing = (-0.3).sp),
            titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
            bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
            bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
            bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
            labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
            labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
        ), content = content
    )
}
