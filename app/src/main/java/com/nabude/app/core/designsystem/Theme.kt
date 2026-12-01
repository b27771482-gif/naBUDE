package com.nabude.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.nabude.app.core.datastore.ThemeMode

private val DarkColors = darkColorScheme(
    primary = PrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = DeepPurple,
    onPrimaryContainer = Color.White,
    secondary = AccentOrange,
    onSecondary = Color(0xFF1A0E00),
    secondaryContainer = Color(0xFF3A2410),
    onSecondaryContainer = LightOrange,
    tertiary = LightOrange,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSecondaryDark,
    onSurfaceVariant = TextSecondary,
    outline = DividerDark,
    outlineVariant = DividerDark,
    error = Color(0xFFFF6B6B),
)

private val LightColors = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9DDFB),
    onPrimaryContainer = DeepPurple,
    secondary = Color(0xFFD9620F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE3CC),
    onSecondaryContainer = Color(0xFF5A2A00),
    background = Color(0xFFF8F5FC),
    onBackground = Color(0xFF1B1626),
    surface = Color.White,
    onSurface = Color(0xFF1B1626),
    surfaceVariant = Color(0xFFEFE9F7),
    onSurfaceVariant = Color(0xFF5E566C),
    outline = Color(0xFFD9D1E6),
    outlineVariant = Color(0xFFD9D1E6),
)

private val NaBudeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun NaBudeTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = NaBudeTypography,
        shapes = NaBudeShapes,
        content = content,
    )
}
