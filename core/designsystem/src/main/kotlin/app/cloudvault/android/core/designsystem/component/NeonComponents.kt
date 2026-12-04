package app.cloudvault.android.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.theme.ColorPalette

/** Neon card — elevated surface with subtle glow border. */
@Composable
fun NeonCard(
  modifier: Modifier = Modifier,
  elevation: Dp = 2.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val cardModifier = modifier
    .clipToBounds()
    .background(
      ColorPalette.Surface,
      shape = RoundedCornerShape(12.dp),
    )
    .border(1.dp, ColorPalette.GridLine, RoundedCornerShape(12.dp))
    .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base }

  Card(
    modifier = cardModifier,
    elevation = CardDefaults.cardElevation(defaultElevation = elevation),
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
        shape = RoundedCornerShape(12.dp),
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
        RoundedCornerShape(8.dp),
      ),
    colors = colors,
    shape = RoundedCornerShape(8.dp),
    content = { label() },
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
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  visualTransformation: VisualTransformation? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
) {
  val textFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ColorPalette.NeonCyan,
    unfocusedBorderColor = ColorPalette.TextMuted,
    focusedLabelColor = ColorPalette.NeonCyan,
    unfocusedLabelColor = ColorPalette.TextSecondary,
    focusedTextColor = ColorPalette.TextPrimary,
    unfocusedTextColor = ColorPalette.TextPrimary,
    focusedPlaceholderColor = ColorPalette.TextMuted,
    unfocusedPlaceholderColor = ColorPalette.TextMuted,
    cursorColor = ColorPalette.NeonCyan,
    focusedContainerColor = ColorPalette.Surface,
    unfocusedContainerColor = ColorPalette.Surface,
  )
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder) }) else null,
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    modifier = modifier
      .border(1.dp, ColorPalette.GridLine, RoundedCornerShape(8.dp))
      .background(ColorPalette.Surface, shape = RoundedCornerShape(8.dp)),
    enabled = enabled,
    singleLine = singleLine,
    keyboardOptions = keyboardOptions,
    visualTransformation = visualTransformation ?: VisualTransformation.None,
    colors = textFieldColors,
    shape = RoundedCornerShape(8.dp),
  )
}

/** Neon icon button. */
@Composable
fun NeonIconButton(
  onClick: () -> Unit,
  icon: ImageVector,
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
        fontWeight = FontWeight.Bold,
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
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  action: (@Composable () -> Unit)? = null,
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
          brush = Brush.radialGradient(
            colors = listOf(
              ColorPalette.NeonCyan.copy(alpha = 0.15f),
              ColorPalette.NeonCyan.copy(alpha = 0.0f),
            ),
          ),
          shape = RoundedCornerShape(40.dp),
        ),
      contentAlignment = Alignment.Center,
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
      textAlign = TextAlign.Center,
    )
    if (action != null) {
      Spacer(modifier = Modifier.height(20.dp))
      action()
    }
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
  val colors = FilterChipDefaults.filterChipColors(
    selectedContainerColor = accent,
    selectedLabelColor = Color.Black,
    containerColor = Color.Transparent,
    labelColor = accent,
  )
  FilterChip(
    selected = selected,
    onClick = { onClick?.invoke() },
    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
    modifier = modifier,
    colors = colors,
    shape = RoundedCornerShape(16.dp),
    border = FilterChipDefaults.filterChipBorder(
      enabled = true,
      selected = selected,
      borderColor = accent,
      selectedBorderColor = accent,
      borderWidth = 1.dp,
      selectedBorderWidth = 0.dp,
    ),
  )
}

/** Progress bar — neon linear progress. */
@Composable
fun NeonProgress(
  progress: Float,
  modifier: Modifier = Modifier,
  accent: Color = ColorPalette.NeonCyan,
) {
  val clamped = progress.coerceIn(0f, 1f)
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(4.dp)
      .background(ColorPalette.TextMuted.copy(alpha = 0.3f), shape = RoundedCornerShape(2.dp)),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(clamped)
        .fillMaxHeight()
        .background(
          brush = Brush.horizontalGradient(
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
        brush = Brush.radialGradient(
          colors = listOf(color, color.copy(alpha = 0.0f)),
        ),
      ),
  )
}

/** Copy of Icons.AutoMirrored.Filled.ArrowBack - local alias. */
val ArrowBackIcon = Icons.AutoMirrored.Filled.ArrowBack
