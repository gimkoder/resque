package com.example.a20261202.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val FridgeTeal = Color(0xFF00796B)
val MintWhite = Color(0xFFF4FAF9)
val SafeGreen = Color(0xFF388E3C)
val SoonOrange = Color(0xFFF57C00)
val ExpiredRed = Color(0xFFD32F2F)

private val FridgeColorScheme = lightColorScheme(
    primary = FridgeTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00332D),
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color.White,
    background = MintWhite,
    onBackground = Color(0xFF1B2B2A),
    surface = Color.White,
    onSurface = Color(0xFF1B2B2A),
    surfaceVariant = Color(0xFFE0F2F1),
    onSurfaceVariant = Color(0xFF5F6B6A),
    surfaceContainerHighest = Color.White,
    outline = Color(0xFF4DB6AC),
    error = ExpiredRed,
    onError = Color.White
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(28.dp)
)

private val AppTypography = androidx.compose.material3.Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun _20261202Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FridgeColorScheme,
        shapes = AppShapes,
        typography = AppTypography,
        content = content
    )
}