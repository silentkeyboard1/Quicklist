package dev.silentkeyboard1.quicklist.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.silentkeyboard1.quicklist.R

/** Same palette as StepCounter / JustWeather: neutral surfaces, one green accent. */
@Immutable
data class AppColors(
    val background: Color,
    val card: Color,
    val track: Color,       // empty progress tracks, icon tiles, input fields
    val divider: Color,
    val text: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentText: Color,  // green that is readable as text on the background
    val inverse: Color,     // round floating button (dark in light mode, light in dark mode)
    val onInverse: Color,
    val danger: Color,
)

private val LightColors = AppColors(
    background = Color(0xFFF4F5F7),
    card = Color(0xFFFFFFFF),
    track = Color(0xFFE6E6E6),
    divider = Color(0xFFE3E5E8),
    text = Color(0xFF111111),
    textSecondary = Color(0xFF8A8A8A),
    accent = Color(0xFF6AB551),
    onAccent = Color(0xFFFFFFFF),
    accentText = Color(0xFF4E9A3A),
    inverse = Color(0xFF2B2A28),
    onInverse = Color(0xFFFFFFFF),
    danger = Color(0xFFD64545),
)

private val DarkColors = AppColors(
    background = Color(0xFF141414),
    card = Color(0xFF2B2B2B),
    track = Color(0xFF1E1E1E),
    divider = Color(0xFF1A1A1A),
    text = Color(0xFFF2F2F2),
    textSecondary = Color(0xFF9A9A9A),
    accent = Color(0xFF43873A),
    onAccent = Color(0xFFFFFFFF),
    accentText = Color(0xFF5DAE4F),
    inverse = Color(0xFFFFFFFF),
    onInverse = Color(0xFF111111),
    danger = Color(0xFFEF6B6B),
)

val LocalAppColors = staticCompositionLocalOf { LightColors }

/** Squared display font for numbers, labels and buttons (like in StepCounter). */
val Exo2 = FontFamily(
    Font(R.font.exo2_regular, FontWeight.Normal),
    Font(R.font.exo2_semibold, FontWeight.SemiBold),
    Font(R.font.exo2_extrabold, FontWeight.ExtraBold),
)

object AppText {
    /** Small uppercase label, e.g. "IN THE CART" */
    val label = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.Normal, fontSize = 13.sp, letterSpacing = 1.4.sp)
    val display = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.ExtraBold, fontSize = 80.sp, lineHeight = 80.sp)
    val displaySuffix = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.Normal, fontSize = 30.sp)
    val button = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
    val title = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp)
    val item = TextStyle(fontWeight = FontWeight.Medium, fontSize = 17.sp)
    val body = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp)
}

object AppTheme {
    val colors: AppColors
        @Composable get() = LocalAppColors.current
}

@Composable
fun QuicklistTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors

    // Material components (bottom sheet, snackbar, text field, ripple) use the same palette.
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent,
            background = colors.background, onBackground = colors.text,
            surface = colors.card, onSurface = colors.text,
            surfaceContainerLow = colors.card, surfaceContainerHigh = colors.card,
            onSurfaceVariant = colors.textSecondary, error = colors.danger,
        )
    } else {
        lightColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent,
            background = colors.background, onBackground = colors.text,
            surface = colors.card, onSurface = colors.text,
            surfaceContainerLow = colors.card, surfaceContainerHigh = colors.card,
            onSurfaceVariant = colors.textSecondary, error = colors.danger,
        )
    }

    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
