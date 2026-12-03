package app.cloudvault.android.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.LinearGradient
import androidx.compose.ui.graphics.drawscope.RadialGradient
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.theme.ColorPalette

/** Neon card — elevated surface with subtle glow border. */
@Composable
fun NeonCard(
  modifier: Modifier = Modifier,
  elevation: Float = 2.dp,
  content: @Composable () -> Unit,
) {
  Card(
    modifier = modifier
      .clipToBounds()
      .background(
        ColorPalette.Surface,
        shape = RoundedCornerShape(12.dp)
      )
      .border(1.dp, ColorPalette.GridLine, RoundedCornerShape(12.dp)),
    elevation = elevation,
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
      containerColor = ColorPalette.Surface,
    ),
    content = content,
  )
}

/** Neon surface panel — for section containers. */
@Composable
fun NeonSurface(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier
      .background(
        ColorPalette.Charcoal,
        shape = RoundedCornerShape(12.dp)
      )
      .border(1.dp, ColorPalette.GridLine, RoundedCornerShape(12.dp)),
    shape = RoundedCornerShape(12.dp),
    color = ColorPalette.Charcoal,
    content = content,
  )
}

/** Tech button — neon outlined with glow on press. */
@Composable
fun NeonButton(
  onClick: () -> Unit,
  enabled: Boolean = true,
  modifier: Modifier = Modifier,
  label: @Composable () -> Unit = { Text("Neon Button") },
  accent: Color = ColorPalette.NeonCyan,
) {
  val colors = ButtonDefaults.buttonColors(
    containerColor = if (enabled) Color.Transparent else ColorPalette.TextMuted,
    contentColor = if (enabled) accent else ColorPalette.TextMuted,
    disabledContainerColor = ColorPalette.TextMuted.copy(alpha = 0.2f),
    disabledContentColor = ColorPalette.TextMuted.copy(alpha = 0.3f),
  )
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier
      .border(
        if (enabled) 1.5.dp else 0.dp,
        accent,
        RoundedCornerShape(8.dp)
      ),
    colors = colors,
    shape = RoundedCornerShape(8.dp),
    content = content = { label() },
  )
}

/** Tech filled button — solid neon fill. */
@Composable
fun NeonFilledButton(
  onClick: () -> Unit,
  enabled: Boolean = true,
  modifier: Modifier = Modifier,
  label: @Composable () -> Unit = { Text("Neon Button") },
  accent: Color = ColorPalette.NeonCyan,
) {
  val colors = ButtonDefaults.buttonColors(
    containerColor = if (enabled) accent else ColorPalette.TextMuted,
    contentColor = if (enabled) Color.Black else ColorPalette.TextMuted.copy(alpha = 0.5f),
  )
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier,
    colors = colors,
    shape = RoundedCornerShape(8.dp),
    content = { label() },
  )
}

/** Neon text field — outlined with cyan focus. */
@Composable
fun NeonTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String = "",
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  singleLine: Boolean = true,
  keyboardOptions: androidx.compose.foundation.text.KeyboardOptions =
    androidx.compose.foundation.text.KeyboardOptions(),
  visualTransformation: androidx.compose.foundation.text.VisualTransformation? = null,
) {
  val textFieldColors = TextFieldDefaults.textFieldColors(
    focusedIndicatorColor = ColorPalette.NeonCyan,
    unfocusedIndicatorColor = ColorPalette.TextMuted,
    focusedLabelColor = ColorPalette.NeonCyan,
    unfocusedLabelColor = ColorPalette.TextSecondary,
    textColor = ColorPalette.TextPrimary,
    placeholderColor = ColorPalette.TextMuted,
    cursorColor = ColorPalette.NeonCyan,
  )
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) else null },
    modifier = modifier
      .border(1.dp, ColorPalette.GridLine, RoundedCornerShape(8.dp))
      .background(ColorPalette.Surface, shape = RoundedCornerShape(8.dp)),
    enabled = enabled,
    singleLine = singleLine,
    keyboardOptions = keyboardOptions,
    visualTransformation = visualTransformation,
    colors = textFieldColors,
    shape = RoundedCornerShape(8.dp),
  )
}

/** Neon icon button. */
@Composable
fun NeonIconButton(
  onClick: () -> Unit,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  modifier: Modifier = Modifier,
  accent: Color = ColorPalette.NeonCyan,
) {
  val colors = IconButtonDefaults.iconButtonColors(
    containerColor = Color.Transparent,
    contentColor = accent,
    disabledContainerColor = ColorPalette.TextMuted.copy(alpha = 0.1f),
    disabledContentColor = ColorPalette.TextMuted.copy(alpha = 0.3f),
  )
  IconButton(
    onClick = onClick,
    modifier = modifier,
    colors = colors,
    content = {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
      )
    },
  )
}

/** Section header with neon accent line. */
@Composable
fun NeonSection(
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .width(4.dp)
          .height(20.dp)
          .background(ColorPalette.NeonCyan, shape = RoundedCornerShape(2.dp)),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = ColorPalette.TextPrimary,
        fontWeight = androidx.compose.ui.text.FontWeight.Bold,
      )
    }
    subtitle?.let {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = it,
        style = MaterialTheme.typography.bodySmall,
        color = ColorPalette.TextMuted,
      )
    }
    Spacer(modifier = Modifier.height(12.dp))
  }
}

/** Divider with subtle grid line. */
@Composable
fun NeonDivider(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(1.dp)
      .background(ColorPalette.GridLine),
  )
}

/** Empty state with tech styling. */
@Composable
fun NeonEmptyState(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier
        .size(80.dp)
        .background(
          brush = androidx.compose.ui.graphics.Brush.radialGradient(
            colors = listOf(
              ColorPalette.NeonCyan.copy(alpha = 0.15f),
              ColorPalette.NeonCyan.copy(alpha = 0.0f),
            ),
            center = Alignment.Center,
          ),
          shape = RoundedCornerShape(40.dp),
        ),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = ColorPalette.NeonCyan,
        modifier = Modifier.size(32.dp),
      )
    }
    Spacer(modifier = Modifier.height(20.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = ColorPalette.TextPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
      textAlign = androidx.compose.ui.text.TextAlign.Center,
    )
  }
}

/** Pill chip — neon outline or filled. */
@Composable
fun NeonChip(
  label: String,
  selected: Boolean = false,
  accent: Color = ColorPalette.NeonCyan,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = if (selected) {
    ChipDefaults.colors(
      containerColor = accent,
      contentColor = Color.Black,
    )
  } else {
    ChipDefaults.colors(
      containerColor = Color.Transparent,
      contentColor = accent,
    )
  }
  Chip(
    modifier = modifier
      .border(
        if (!selected) 1.dp else 0.dp,
        accent,
        RoundedCornerShape(16.dp),
      ),
    colors = colors,
    shape = RoundedCornerShape(16.dp),
    onClick = onClick,
    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
  )
}

/** Progress bar — neon linear progress. */
@Composable
fun NeonProgress(
  progress: Float, // 0 to 1
  modifier: Modifier = Modifier,
  accent: Color = ColorPalette.NeonCyan,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(4.dp)
      .background(ColorPalette.TextMuted.copy(alpha = 0.3f), shape = RoundedCornerShape(2.dp)),
  ) {
    Box(
      modifier = Modifier
        .width(if (progress > 1f) 1f else progress * Constraints.maxWidth)
        .matchParentHeight()
        .background(
          brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
            colors = listOf(accent, accent.copy(alpha = 0.6f)),
          ),
          shape = RoundedCornerShape(2.dp),
        ),
    )
  }
}

/** Glow box — subtle neon glow behind content. */
@Composable
fun NeonGlow(
  modifier: Modifier = Modifier,
  color: Color = ColorPalette.Glow,
  size: Dp = 40.dp,
) {
  Box(
    modifier = modifier
      .size(size)
      .background(
        brush = androidx.compose.ui.graphics.Brush.radialGradient(
          colors = listOf(color, color.copy(alpha = 0.0f)),
          center = Alignment.Center,
        ),
      ),
  )
}

/** Copy of Icons.Default for ArrowBack - local alias. */
val ArrowBackIcon = Icons.Default.ArrowBack
