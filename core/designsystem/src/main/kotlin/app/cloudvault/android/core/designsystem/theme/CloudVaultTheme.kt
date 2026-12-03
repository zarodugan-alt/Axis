package app.cloudvault.android.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.theme.ColorPalette

/** CloudVault — Premium hyper-technical neon theme.
 *
 * Dark-first cyber-workspace aesthetic:
 * - Deep obsidian/charcoal backgrounds (#050A0F)
 * - Neon cyan (#00F3FF) primary accent
 * - Neon magenta (#FF00D4) secondary
 * - Neon amber (#FFD700) for alerts/transfers
 * - Grid-glow surface elevation
 * - Crisp monospace + geometric typography
 * - Subtle grid pattern and glow effects
 *
 * Does NOT copy Telegram's branding, icon, chat UI, or default blue identity.
 */
@Composable
fun CloudVaultTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    darkTheme -> NeonColorScheme.dark
    else -> NeonColorScheme.light
  }
  MaterialTheme(
    colorScheme = colorScheme,
    typography = NeonTypography,
    shapes = NeonShapes,
    content = content,
  )
}

/** Neon color palette — hyper-technical cyber aesthetic. */
object NeonColorScheme {
  val dark = androidx.compose.material3.darkColorScheme(
    background = Color(0xFF050A0F), // deep obsidian
    surface = Color(0xFF0A121A), // charcoal surface
    surfaceContainer = Color(0xFF101A24), // slightly elevated
    primary = Color(0xFF00F3FF), // neon cyan
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFF00D4FF), // cyan-secondary
    onSecondary = Color(0xFF000000),
    tertiary = Color(0xFFFF00D4), // neon magenta
    onTertiary = Color(0xFF000000),
    error = Color(0xFFFF003C), // neon red error
    onError = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF004A5C),
    onPrimaryContainer = Color(0xFF00F3FF),
    surfaceContainerHigh = Color(0xFF14222E),
    surfaceTint = Color(0xFF00F3FF),
  )
  val light = androidx.compose.material3.lightColorScheme(
    background = Color(0xFFF0F4F8),
    surface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFE4E9EF),
    primary = Color(0xFF0099CC),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0077A8),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFCC0099),
    onTertiary = Color(0xFFFFFFFF),
    error = Color(0xFFCC0029),
    onError = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF004A5C),
    onPrimaryContainer = Color(0xFF00F3FF),
    surfaceContainerHigh = Color(0xFFD4D9DE),
    surfaceTint = Color(0xFF0099CC),
  )
}

object ColorPalette {
  // Neon accents
  val NeonCyan = Color(0xFF00F3FF)
  val NeonCyanDim = Color(0xFF007A8A)
  val NeonMagenta = Color(0xFFFF00D4)
  val NeonMagentaDim = Color(0xFF7A007A)
  val NeonAmber = Color(0xFFFFD700)
  val NeonAmberDim = Color(0xFF7A6A00)
  val NeonRed = Color(0xFFFF003C)
  val NeonRedDim = Color(0xFF7A0023)
  // Backgrounds
  val Obsidian = Color(0xFF050A0F)
  val Charcoal = Color(0xFF0A121A)
  val Slate = Color(0xFF101A24)
  val SurfaceElevated = Color(0xFF14222E)
  // Grid glow
  val GridLine = Color(0x1A00F3FF)
  val Glow = Color(0x0D00F3FF)
  // Semantic
  val Success = Color(0xFF00F3FF)
  val Warning = Color(0xFFFFD700)
  val Error = Color(0xFFFF003C)
  val TextPrimary = Color(0xFFE8F4F8)
  val TextSecondary = Color(0xFF8FB3C4)
  val TextMuted = Color(0xFF4A5F6E)
}

private val NeonTypography = androidx.compose.material3.Typography(
  displayLarge = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 34.sp,
    fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    letterSpacing = 0.5.sp,
    lineHeight = 44.sp,
  ),
  displayMedium = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 28.sp,
    fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    letterSpacing = 0.4.sp,
    lineHeight = 36.sp,
  ),
  titleLarge = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 20.sp,
    fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    letterSpacing = 0.25.sp,
    lineHeight = 28.sp,
  ),
  titleMedium = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 16.sp,
    fontWeight = androidx.compose.ui.text.FontWeight.Medium,
    letterSpacing = 0.2.sp,
    lineHeight = 24.sp,
  ),
  bodyLarge = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 16.sp,
    lineHeight = 24.sp,
  ),
  bodyMedium = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 14.sp,
    lineHeight = 22.sp,
  ),
  bodySmall = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 12.sp,
    lineHeight = 18.sp,
  ),
  labelLarge = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 14.sp,
    fontWeight = androidx.compose.ui.text.FontWeight.Medium,
    letterSpacing = 0.25.sp,
    lineHeight = 20.sp,
  ),
  labelMedium = androidx.compose.material3.TextStyle(
    fontFamily = "monospace",
    fontSize = 12.sp,
    fontWeight = androidx.compose.ui.text.FontWeight.Medium,
    letterSpacing = 0.2.sp,
    lineHeight = 16.sp,
  ),
)

private val NeonShapes = androidx.compose.material3.Shapes(
  small = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
  medium = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
  large = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
  extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
)
