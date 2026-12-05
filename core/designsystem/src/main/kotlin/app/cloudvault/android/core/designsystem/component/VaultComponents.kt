package app.cloudvault.android.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors

/** Soft elevated card with hairline border. The default surface of the app. */
@Composable
fun VaultCard(
  modifier: Modifier = Modifier,
  shape: RoundedCornerShape = RoundedCornerShape(22.dp),
  color: Color = VaultColors.Velvet,
  borderColor: Color = VaultColors.Hairline,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(
    modifier = modifier
      .clip(shape)
      .background(color)
      .border(1.dp, borderColor, shape)
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    content = content,
  )
}

/** Primary filled action (signal blue). */
@Composable
fun VaultButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  loading: Boolean = false,
  icon: ImageVector? = null,
  accent: Color = MaterialTheme.colorScheme.primary,
  contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
  Button(
    onClick = onClick,
    enabled = enabled && !loading,
    modifier = modifier.height(50.dp),
    shape = RoundedCornerShape(16.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = accent,
      contentColor = contentColor,
      disabledContainerColor = VaultColors.Slate,
      disabledContentColor = VaultColors.TextMuted,
    ),
    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 22.dp),
  ) {
    if (loading) {
      CircularProgressIndicator(
        modifier = Modifier.size(18.dp),
        strokeWidth = 2.dp,
        color = contentColor,
      )
      Spacer(Modifier.width(10.dp))
    } else if (icon != null) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(10.dp))
    }
    Text(label, style = MaterialTheme.typography.labelLarge)
  }
}

/** Secondary quiet action. */
@Composable
fun VaultTextButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
  tint: Color = MaterialTheme.colorScheme.primary,
) {
  TextButton(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = tint)
      Spacer(Modifier.width(8.dp))
    }
    Text(label, style = MaterialTheme.typography.labelLarge, color = tint)
  }
}

@Composable
fun VaultTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  placeholder: String = "",
  enabled: Boolean = true,
  singleLine: Boolean = true,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder) }) else null,
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    enabled = enabled,
    singleLine = singleLine,
    keyboardOptions = keyboardOptions,
    visualTransformation = visualTransformation,
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = MaterialTheme.colorScheme.primary,
      unfocusedBorderColor = VaultColors.HairlineStrong,
      focusedLabelColor = MaterialTheme.colorScheme.primary,
      unfocusedLabelColor = VaultColors.TextSecondary,
      focusedTextColor = VaultColors.TextPrimary,
      unfocusedTextColor = VaultColors.TextPrimary,
      focusedContainerColor = VaultColors.Velvet,
      unfocusedContainerColor = VaultColors.Velvet,
      cursorColor = MaterialTheme.colorScheme.primary,
      focusedPlaceholderColor = VaultColors.TextMuted,
      unfocusedPlaceholderColor = VaultColors.TextMuted,
    ),
  )
}

/** Pill filter chip used for the category rail. */
@Composable
fun VaultChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) {
  val container by animateColorAsState(
    if (selected) VaultColors.TextPrimary else VaultColors.Slate,
    label = "chipContainer",
  )
  val content by animateColorAsState(
    if (selected) Color(0xFF0E0E10) else VaultColors.TextSecondary,
    label = "chipContent",
  )
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(container)
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(6.dp))
    }
    Text(
      label,
      style = MaterialTheme.typography.labelMedium,
      color = content,
      maxLines = 1,
    )
  }
}

/** Small labelled section header with optional trailing action. */
@Composable
fun VaultSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  trailing: (@Composable RowScope.() -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        color = VaultColors.TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (subtitle != null) {
        Spacer(Modifier.height(2.dp))
        Text(
          subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
        )
      }
    }
    trailing?.invoke(this)
  }
}

/** Circular monogram used for channels/accounts, with gradient artwork. */
@Composable
fun VaultAvatar(
  name: String,
  modifier: Modifier = Modifier,
  size: Dp = 42.dp,
  seed: String = name,
) {
  val palette = VaultColors.gradientFor(seed.ifEmpty { name })
  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(Brush.linearGradient(palette)),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initialsFor(name),
      style = MaterialTheme.typography.titleMedium,
      color = Color.White,
      fontWeight = FontWeight.Bold,
    )
  }
}

internal fun initialsFor(name: String): String {
  val parts = name.trim().split(" ", ".", "_", "-").filter { it.isNotBlank() }
  return when {
    parts.isEmpty() -> "?"
    parts.size == 1 -> parts[0].take(1).uppercase()
    else -> (parts[0].take(1) + parts[1].take(1)).uppercase()
  }
}

/** Neutral empty-state block. */
@Composable
fun VaultEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  accent: Color = MaterialTheme.colorScheme.primary,
  action: (@Composable () -> Unit)? = null,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = Space.xxl, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier
        .size(76.dp)
        .clip(RoundedCornerShape(26.dp))
        .background(
          Brush.radialGradient(
            listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.04f)),
          ),
        ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
    }
    Spacer(Modifier.height(18.dp))
    Text(
      title,
      style = MaterialTheme.typography.titleMedium,
      color = VaultColors.TextPrimary,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = VaultColors.TextMuted,
      textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
    if (action != null) {
      Spacer(Modifier.height(20.dp))
      action()
    }
  }
}

/** Linear progress line with gradient fill. */
@Composable
fun VaultProgress(
  progress: Float,
  modifier: Modifier = Modifier,
  height: Dp = 5.dp,
  gradient: List<Color> = listOf(VaultColors.SignalBlue, VaultColors.Violet),
) {
  val clamped by animateFloatAsState(progress.coerceIn(0f, 1f), label = "progress")
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(height)
      .clip(RoundedCornerShape(50))
      .background(VaultColors.HairlineStrong),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(clamped)
        .height(height)
        .clip(RoundedCornerShape(50))
        .background(Brush.horizontalGradient(gradient)),
    )
  }
}

/** Settings-style row with icon, title, subtitle and trailing slot. */
@Composable
fun VaultListRow(
  icon: ImageVector,
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  iconTint: Color = MaterialTheme.colorScheme.primary,
  onClick: (() -> Unit)? = null,
  trailing: (@Composable RowScope.() -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(horizontal = Space.lg, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(13.dp))
        .background(iconTint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
    }
    Spacer(Modifier.width(Space.md))
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.bodyLarge, color = VaultColors.TextPrimary)
      if (subtitle != null) {
        Spacer(Modifier.height(2.dp))
        Text(
          subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    trailing?.invoke(this)
  }
}

/** Toggle row bound to a boolean setting. */
@Composable
fun VaultToggleRow(
  icon: ImageVector,
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  enabled: Boolean = true,
) {
  VaultListRow(
    icon = icon,
    title = title,
    subtitle = subtitle,
    modifier = modifier,
    onClick = if (enabled) ({ onCheckedChange(!checked) }) else null,
    trailing = {
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = MaterialTheme.colorScheme.primary,
          uncheckedThumbColor = VaultColors.TextMuted,
          uncheckedTrackColor = VaultColors.Slate,
          uncheckedBorderColor = VaultColors.HairlineStrong,
        ),
      )
    },
  )
}

/** Top app bar used by inner screens: back arrow, title, optional actions. */
@Composable
fun VaultTopBar(
  title: String,
  onBack: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  actions: (@Composable RowScope.() -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (onBack != null) {
      IconButton(onClick = onBack) {
        Icon(
          Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = VaultColors.TextPrimary,
        )
      }
    } else {
      Spacer(Modifier.width(6.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        color = VaultColors.TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (subtitle != null) {
        Text(
          subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    actions?.invoke(this)
  }
}

/** Translucent pill that groups inline actions, messenger style. */
@Composable
fun VaultPill(
  modifier: Modifier = Modifier,
  content: @Composable RowScope.() -> Unit,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(VaultColors.Slate.copy(alpha = 0.9f))
      .border(1.dp, VaultColors.Hairline, RoundedCornerShape(50))
      .padding(horizontal = 6.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    content = content,
  )
}

/** Small tinted status badge. */
@Composable
fun VaultBadge(
  text: String,
  color: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier,
  solid: Boolean = false,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(if (solid) color else color.copy(alpha = 0.16f))
      .padding(horizontal = 9.dp, vertical = 3.dp),
  ) {
    Text(
      text,
      style = MaterialTheme.typography.labelSmall,
      color = if (solid) Color(0xFF0E0E10) else color,
      maxLines = 1,
    )
  }
}

/** Dotted/gradient media placeholder used behind thumbnails. */
@Composable
fun MediaPlaceholder(
  seed: String,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) {
  val palette = VaultColors.gradientFor(seed)
  Box(
    modifier = modifier
      .background(Brush.linearGradient(palette))
      .drawBehind {
        drawCircle(
          color = Color.White.copy(alpha = 0.12f),
          radius = size.minDimension * 0.55f,
          center = Offset(size.width * 0.85f, size.height * 0.15f),
        )
        drawCircle(
          color = Color.Black.copy(alpha = 0.10f),
          radius = size.minDimension * 0.45f,
          center = Offset(size.width * 0.1f, size.height * 0.95f),
        )
      },
    contentAlignment = Alignment.Center,
  ) {
    if (icon != null) {
      Icon(
        icon,
        contentDescription = null,
        tint = Color.White.copy(alpha = 0.92f),
        modifier = Modifier.size(28.dp),
      )
    }
  }
}

/** Clean, dismissible error banner. */
@Composable
fun VaultBanner(
  message: String,
  modifier: Modifier = Modifier,
  tone: Color = MaterialTheme.colorScheme.error,
  onDismiss: (() -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(tone.copy(alpha = 0.14f))
      .border(1.dp, tone.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      message,
      style = MaterialTheme.typography.bodySmall,
      color = LocalContentColor.current,
      modifier = Modifier.weight(1f),
    )
    if (onDismiss != null) {
      IconButton(onClick = onDismiss, modifier = Modifier.size(26.dp)) {
        Icon(
          Icons.Filled.Close,
          contentDescription = "Dismiss",
          tint = VaultColors.TextSecondary,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

/** Screen scaffold background with a soft top glow. */
@Composable
fun VaultScreenBackground(
  modifier: Modifier = Modifier,
  glow: Color = MaterialTheme.colorScheme.primary,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          0f to glow.copy(alpha = 0.10f),
          0.28f to Color.Transparent,
          1f to Color.Transparent,
        ),
      ),
  ) {
    content()
  }
}

/** Loading state with neutral copy. */
@Composable
fun VaultLoading(modifier: Modifier = Modifier, label: String? = null) {
  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    CircularProgressIndicator(
      color = MaterialTheme.colorScheme.primary,
      strokeWidth = 2.5.dp,
      modifier = Modifier.size(30.dp),
    )
    if (label != null) {
      Spacer(Modifier.height(14.dp))
      Text(label, style = MaterialTheme.typography.bodySmall, color = VaultColors.TextMuted)
    }
  }
}

/** Tappable pill row item for horizontally scrolling rails. */
@Composable
fun RailItem(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) = VaultChip(label = label, selected = selected, onClick = onClick, modifier = modifier, icon = icon)

/** Section container that visually groups rows, messenger style. */
@Composable
fun VaultGroup(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .background(VaultColors.Velvet)
      .border(1.dp, VaultColors.Hairline, RoundedCornerShape(22.dp)),
    content = content,
  )
}

/** Hairline separator inside groups. */
@Composable
fun VaultSeparator(modifier: Modifier = Modifier, startInset: Dp = 66.dp) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(start = startInset)
      .height(1.dp)
      .background(VaultColors.Hairline),
  )
}

/** Rounded surface that hosts photos/videos. */
@Composable
fun VaultThumb(
  modifier: Modifier = Modifier,
  shape: RoundedCornerShape = RoundedCornerShape(18.dp),
  content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
  Surface(
    modifier = modifier.clip(shape),
    color = VaultColors.Slate,
    shape = shape,
    content = content,
  )
}
