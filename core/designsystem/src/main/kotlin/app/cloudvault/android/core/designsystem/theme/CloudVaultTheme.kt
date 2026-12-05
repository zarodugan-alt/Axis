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

/**
 * CloudVault — a premium media-vault aesthetic that blends the calm, content-first
 * canvas of a video platform with the crisp, glassy structure of a messenger.
 *
 * Design language:
 *  - Obsidian canvas (#0E0E10) with velvet slate cards (#171A1F → #20242B)
 *  - Vibrant "signal blue" primary (#2AABEE) for actions and focus
 *  - Crimson accent (#FF3355) for record/upload/destructive emphasis
 *  - Melted-gem gradients (indigo → violet → magenta) for media placeholders
 *  - Humanist sans typography, tight tracking, tabular figures for numbers
 *  - Generous 20–28dp radii, 1dp hairline borders at 8% white
 */
@Composable
fun CloudVaultTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) VaultColorScheme.dark else VaultColorScheme.light
  MaterialTheme(
    colorScheme = colorScheme,
    typography = VaultTypography,
    shapes = VaultShapes,
    content = content,
  )
}

object VaultColorScheme {
  val dark = darkColorScheme(
    primary = Color(0xFF2AABEE),
    onPrimary = Color(0xFF03141C),
    primaryContainer = Color(0xFF10394C),
    onPrimaryContainer = Color(0xFFB8E6FA),
    secondary = Color(0xFF8B7BF7),
    onSecondary = Color(0xFF120C2B),
    secondaryContainer = Color(0xFF2A2350),
    onSecondaryContainer = Color(0xFFD9D2FF),
    tertiary = Color(0xFFFF3355),
    onTertiary = Color(0xFF2A0009),
    tertiaryContainer = Color(0xFF4A1220),
    onTertiaryContainer = Color(0xFFFFD6DD),
    background = Color(0xFF0E0E10),
    onBackground = Color(0xFFF2F4F7),
    surface = Color(0xFF0E0E10),
    onSurface = Color(0xFFF2F4F7),
    surfaceVariant = Color(0xFF20242B),
    onSurfaceVariant = Color(0xFFA3ADBA),
    surfaceContainerLowest = Color(0xFF09090B),
    surfaceContainerLow = Color(0xFF141519),
    surfaceContainer = Color(0xFF171A1F),
    surfaceContainerHigh = Color(0xFF1E2228),
    surfaceContainerHighest = Color(0xFF262B33),
    outline = Color(0xFF3A414B),
    outlineVariant = Color(0xFF272C33),
    error = Color(0xFFFF4D5E),
    onError = Color(0xFF2A0007),
    errorContainer = Color(0xFF45101A),
    onErrorContainer = Color(0xFFFFD9DE),
    inverseSurface = Color(0xFFF2F4F7),
    inverseOnSurface = Color(0xFF141519),
    scrim = Color(0xFF000000),
  )

  val light = lightColorScheme(
    primary = Color(0xFF0F86C4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3EEFF),
    onPrimaryContainer = Color(0xFF00263A),
    secondary = Color(0xFF5B4BD6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4E0FF),
    onSecondaryContainer = Color(0xFF150A55),
    tertiary = Color(0xFFE01B3C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDADF),
    onTertiaryContainer = Color(0xFF40000D),
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF11141A),
    surface = Color(0xFFF7F8FA),
    onSurface = Color(0xFF11141A),
    surfaceVariant = Color(0xFFE6EAF0),
    onSurfaceVariant = Color(0xFF4A5563),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBFCFD),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEFF2F6),
    surfaceContainerHighest = Color(0xFFE4E9EF),
    outline = Color(0xFFC2CAD4),
    outlineVariant = Color(0xFFD8DEE6),
    error = Color(0xFFC6113C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDADF),
    onErrorContainer = Color(0xFF40000D),
  )
}

/** Semantic accents that are not part of the Material scheme. */
object VaultColors {
  val SignalBlue = Color(0xFF2AABEE)
  val SignalBlueDeep = Color(0xFF1C7FBF)
  val Crimson = Color(0xFFFF3355)
  val CrimsonDeep = Color(0xFFD31640)
  val Violet = Color(0xFF8B7BF7)
  val Mint = Color(0xFF35D6A4)
  val Amber = Color(0xFFFFB020)
  val Canvas = Color(0xFF0E0E10)
  val Velvet = Color(0xFF171A1F)
  val Slate = Color(0xFF20242B)
  val Hairline = Color(0x14FFFFFF)
  val HairlineStrong = Color(0x26FFFFFF)
  val TextPrimary = Color(0xFFF2F4F7)
  val TextSecondary = Color(0xFFA3ADBA)
  val TextMuted = Color(0xFF6D7783)

  /** Melted-gem gradient stops used for generated media artwork. */
  val GemGradients: List<List<Color>> = listOf(
    listOf(Color(0xFF2AABEE), Color(0xFF6E5BF6)),
    listOf(Color(0xFF8B7BF7), Color(0xFFE24DBB)),
    listOf(Color(0xFFFF3355), Color(0xFFFF8A3D)),
    listOf(Color(0xFF35D6A4), Color(0xFF2AABEE)),
    listOf(Color(0xFF1F3A93), Color(0xFF8B7BF7)),
    listOf(Color(0xFFD31640), Color(0xFF8B7BF7)),
  )

  fun gradientFor(seed: String): List<Color> {
    if (seed.isEmpty()) return GemGradients[0]
    val hash = seed.fold(17) { acc, c -> (acc * 31 + c.code) and 0x7FFFFFFF }
    return GemGradients[hash % GemGradients.size]
  }
}

private val Sans = FontFamily.SansSerif

private fun display(size: Int, weight: FontWeight, spacing: Double, lineHeight: Int) = TextStyle(
  fontFamily = Sans,
  fontSize = size.sp,
  fontWeight = weight,
  letterSpacing = spacing.sp,
  lineHeight = lineHeight.sp,
)

private fun text(size: Int, weight: FontWeight, spacing: Double, lineHeight: Int) = TextStyle(
  fontFamily = Sans,
  fontSize = size.sp,
  fontWeight = weight,
  letterSpacing = spacing.sp,
  lineHeight = lineHeight.sp,
)

/** Tabular figures keep byte counters and durations from jittering. */
val NumericStyle = TextStyle(
  fontFamily = Sans,
  fontFeatureSettings = "tnum",
  fontSize = 13.sp,
  fontWeight = FontWeight.Medium,
  letterSpacing = 0.2.sp,
)

val VaultTypography = Typography(
  displayLarge = display(40, FontWeight.Bold, -1.2, 46),
  displayMedium = display(34, FontWeight.Bold, -1.0, 40),
  displaySmall = display(28, FontWeight.SemiBold, -0.8, 34),
  headlineLarge = display(26, FontWeight.SemiBold, -0.6, 32),
  headlineMedium = display(22, FontWeight.SemiBold, -0.4, 28),
  headlineSmall = display(19, FontWeight.SemiBold, -0.3, 26),
  titleLarge = display(18, FontWeight.SemiBold, -0.2, 24),
  titleMedium = text(15, FontWeight.SemiBold, -0.1, 21),
  titleSmall = text(13, FontWeight.SemiBold, 0.0, 18),
  bodyLarge = text(15, FontWeight.Normal, 0.0, 22),
  bodyMedium = text(13.5f.toInt(), FontWeight.Normal, 0.05, 20),
  bodySmall = text(12, FontWeight.Normal, 0.1, 17),
  labelLarge = text(13, FontWeight.SemiBold, 0.2, 18),
  labelMedium = text(11.5f.toInt(), FontWeight.SemiBold, 0.3, 16),
  labelSmall = text(10.5f.toInt(), FontWeight.SemiBold, 0.4, 14),
)

val VaultShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

/** Spacing scale — 4dp base. */
object Space {
  val xs = 4.dp
  val sm = 8.dp
  val md = 12.dp
  val lg = 16.dp
  val xl = 20.dp
  val xxl = 28.dp
  val xxxl = 40.dp
  /** Standard horizontal screen gutter. */
  val gutter = 18.dp
}
