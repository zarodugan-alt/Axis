package app.cloudvault.android.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
  val dark = darkColorScheme(
    background = Color(0xFF050A0F),
    surface = Color(0xFF0A121A),
    surfaceContainer = Color(0xFF101A24),
    primary = Color(0xFF00F3FF),
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFF00D4FF),
    onSecondary = Color(0xFF000000),
    tertiary = Color(0xFFFF00D4),
    onTertiary = Color(0xFF000000),
    error = Color(0xFFFF003C),
    onError = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF004A5C),
    onPrimaryContainer = Color(0xFF00F3FF),
    surfaceContainerHigh = Color(0xFF14222E),
    surfaceTint = Color(0xFF00F3FF),
  )
  val light = lightColorScheme(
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
  val Surface = Color(0xFF0A121A)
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

private val NeonTypography = Typography(
  displayLarge = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 34.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.5.sp,
    lineHeight = 44.sp,
  ),
  displayMedium = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 28.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.4.sp,
    lineHeight = 36.sp,
  ),
  titleLarge = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 20.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.25.sp,
    lineHeight = 28.sp,
  ),
  titleMedium = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 16.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.2.sp,
    lineHeight = 24.sp,
  ),
  bodyLarge = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 16.sp,
    lineHeight = 24.sp,
  ),
  bodyMedium = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 14.sp,
    lineHeight = 22.sp,
  ),
  bodySmall = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 12.sp,
    lineHeight = 18.sp,
  ),
  labelLarge = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 14.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.25.sp,
    lineHeight = 20.sp,
  ),
  labelMedium = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 12.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.2.sp,
    lineHeight = 16.sp,
  ),
)

private val NeonShapes = Shapes(
  small = RoundedCornerShape(4.dp),
  medium = RoundedCornerShape(8.dp),
  large = RoundedCornerShape(12.dp),
  extraLarge = RoundedCornerShape(20.dp),
)
