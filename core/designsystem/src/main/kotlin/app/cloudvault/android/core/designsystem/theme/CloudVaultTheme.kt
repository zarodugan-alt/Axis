package app.cloudvault.android.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.theme.ColorPalette

/**
 * CloudVault theme — original premium design.
 *
 * Dark-first sophisticated cloud workspace:
 * - deep charcoal/navy backgrounds
 * - tonal elevated surfaces
 * - restrained indigo/violet accent
 * - subtle teal success state
 * - crisp typography and generous spacing
 * - minimal gradients only on hero/empty states
 *
 * Does NOT copy Telegram's icon, branding, chat UI, or default blue identity.
 */
@Composable
fun CloudVaultTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    darkTheme -> darkColorScheme(
      background = ColorPalette.DarkBackground,
      surface = ColorPalette.DarkSurface,
      surfaceContainer = ColorPalette.DarkSurfaceContainer,
      primary = ColorPalette.IndigoAccent,
      onPrimary = Color.White,
      secondary = ColorPalette.VioletAccent,
      onSecondary = Color.White,
      tertiary = ColorPalette.TealSuccess,
      onTertiary = Color.White,
      error = ColorPalette.Error,
      onError = Color.White,
      primaryContainer = ColorPalette.IndigoContainer,
      onPrimaryContainer = Color.White,
      surfaceContainerHigh = ColorPalette.DarkSurfaceElevated,
    )
    else -> lightColorScheme(
      background = ColorPalette.LightBackground,
      surface = ColorPalette.LightSurface,
      surfaceContainer = ColorPalette.LightSurfaceContainer,
      primary = ColorPalette.IndigoAccent,
      onPrimary = Color.White,
      secondary = ColorPalette.VioletAccent,
      onSecondary = Color.White,
      tertiary = ColorPalette.TealSuccess,
      onTertiary = Color.White,
      error = ColorPalette.Error,
      onError = Color.White,
      primaryContainer = ColorPalette.IndigoContainer,
      onPrimaryContainer = Color.White,
      surfaceContainerHigh = ColorPalette.LightSurfaceElevated,
    )
  }
  // Provide a non-dynamic (fixed) scheme so branding stays consistent across
  // device wallpaper themes.
  val finalScheme = if (darkTheme) darkScheme else lightScheme
  MaterialTheme(
    colorScheme = finalScheme,
    typography = CloudVaultTypography,
    shapes = CloudVaultShapes,
    content = content,
  )
}

private val darkScheme = darkColorScheme(
  background = Color(0xFF0B1016), // deep charcoal/navy
  surface = Color(0xFF131A24),
  surfaceContainer = Color(0xFF1B2430),
  primary = Color(0xFF7C6CF2), // indigo/violet accent
  onPrimary = Color(0xFFFFFFFF),
  secondary = Color(0xFF9B7CFA), // violet
  onSecondary = Color(0xFFFFFFFF),
  tertiary = Color(0xFF2EC4A6), // teal success
  onTertiary = Color(0xFF001A12),
  error = Color(0xFFE57373),
  onError = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFF2A255C),
  onPrimaryContainer = Color(0xFFFFFFFF),
  surfaceContainerHigh = Color(0xFF222A38),
)

private val lightScheme = lightColorScheme(
  background = Color(0xFFFAFAF9),
  surface = Color(0xFFFFFFFF),
  surfaceContainer = Color(0xFFF5F5F4),
  primary = Color(0xFF6A5ACD), // indigo/violet accent
  onPrimary = Color(0xFFFFFFFF),
  secondary = Color(0xFF8A6DE9),
  onSecondary = Color(0xFFFFFFFF),
  tertiary = Color(0xFF1FB98C), // teal success
  onTertiary = Color(0xFF001A12),
  error = Color(0xFFB3261E),
  onError = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFEDE7FE),
  onPrimaryContainer = Color(0xFF3A2E7A),
  surfaceContainerHigh = Color(0xFFEEEEEC),
)

object ColorPalette {
  // Dark
  val DarkBackground = Color(0xFF0B1016)
  val DarkSurface = Color(0xFF131A24)
  val DarkSurfaceContainer = Color(0xFF1B2430)
  val DarkSurfaceElevated = Color(0xFF222A38)
  // Light
  val LightBackground = Color(0xFFFAFAF9)
  val LightSurface = Color(0xFFFFFFFF)
  val LightSurfaceContainer = Color(0xFFF5F5F4)
  val LightSurfaceElevated = Color(0xFFEEEEEC)
  // Accent
  val IndigoAccent = Color(0xFF7C6CF2)
  val VioletAccent = Color(0xFF9B7CFA)
  val TealSuccess = Color(0xFF2EC4A6)
  val IndigoContainer = Color(0xFF2A255C)
  // Semantic
  val Error = Color(0xFFE57373)
}

private val CloudVaultTypography = androidx.compose.material3.Typography(
  displayLarge = androidx.compose.material3.TextStyle(
    fontSize = 32.sp, fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    lineHeight = 40.sp
  ),
  titleLarge = androidx.compose.material3.TextStyle(
    fontSize = 20.sp, fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    lineHeight = 28.sp
  ),
  bodyLarge = androidx.compose.material3.TextStyle(
    fontSize = 16.sp, lineHeight = 24.sp
  ),
  bodyMedium = androidx.compose.material3.TextStyle(
    fontSize = 14.sp, lineHeight = 20.sp
  ),
  labelLarge = androidx.compose.material3.TextStyle(
    fontSize = 14.sp, fontWeight = androidx.compose.ui.text.FontWeight.Medium,
    lineHeight = 20.sp
  ),
)

private val CloudVaultShapes = androidx.compose.material3.Shapes(
  small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
  medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
  large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
)
