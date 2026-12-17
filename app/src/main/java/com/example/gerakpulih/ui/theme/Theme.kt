package com.example.gerakpulih.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Warna dari desain Stitch GerakPulih.
val ForestGreen = Color(0xFF143F31)
val LimeMint = Color(0xFFD2F07A)
val Mint = Color(0xFFE2EFE6)

private val AppColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    secondary = Color(0xFF2D6A54),
    secondaryContainer = Mint,
    onSecondaryContainer = ForestGreen,
    background = Color(0xFFF5F8F5),
    onBackground = Color(0xFF131C18),
    surface = Color(0xFFF5F8F5),
    onSurface = Color(0xFF131C18),
    surfaceVariant = Mint,
    onSurfaceVariant = Color(0xFF46544D),
    outline = Color(0xFF6E7D75),
)

// Kartu 24dp, kotak isian 16dp.
private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun GerakPulihTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, shapes = AppShapes, content = content)
}