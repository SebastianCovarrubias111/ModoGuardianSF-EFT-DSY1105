package cl.duoc.modoguardian.presentation.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Claro = lightColorScheme(
    primary = Indigo40, onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = Indigo90, onPrimaryContainer = Indigo20,
    secondary = Teal40, onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = Teal80, onSecondaryContainer = Indigo20,
    tertiary = Violet60,
    background = Neutral98, surface = androidx.compose.ui.graphics.Color.White,
    surfaceVariant = Indigo95, surfaceContainer = Indigo95,
    error = ErrorRed
)

private val Oscuro = darkColorScheme(
    primary = Indigo80, onPrimary = Indigo20,
    primaryContainer = Indigo30, onPrimaryContainer = Indigo90,
    secondary = Teal60, onSecondary = Indigo10,
    secondaryContainer = Teal40,
    tertiary = Violet60,
    background = Indigo10, surface = Neutral12,
    surfaceVariant = Neutral17, surfaceContainer = Neutral17,
    error = ErrorRedDark
)

private val Tipografia = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
)

private val Formas = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun ModoGuardianTheme(oscuro: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (oscuro) Oscuro else Claro,
        typography = Tipografia,
        shapes = Formas,
        content = content
    )
}
