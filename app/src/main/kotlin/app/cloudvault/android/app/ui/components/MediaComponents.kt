package app.cloudvault.android.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.cloudvault.android.core.designsystem.component.MediaPlaceholder
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.theme.NumericStyle
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.MediaType
import java.util.Locale

/** Icon + palette for a media type. */
val MediaType.icon: ImageVector
  get() = when (this) {
    MediaType.PHOTO -> Icons.Filled.Image
    MediaType.VIDEO -> Icons.Filled.Movie
    MediaType.DOCUMENT -> Icons.Filled.Description
    MediaType.AUDIO -> Icons.Filled.Audiotrack
    MediaType.ARCHIVE -> Icons.Filled.Archive
    MediaType.ANIMATION -> Icons.Filled.Gif
    MediaType.VOICE -> Icons.Filled.Mic
    MediaType.VIDEO_NOTE -> Icons.Filled.Videocam
    MediaType.OTHER, MediaType.UNSUPPORTED -> Icons.Filled.Description
  }

val MediaType.accent: Color
  get() = when (this) {
    MediaType.PHOTO -> VaultColors.SignalBlue
    MediaType.VIDEO -> VaultColors.Crimson
    MediaType.AUDIO -> VaultColors.Violet
    MediaType.ARCHIVE -> VaultColors.Amber
    MediaType.ANIMATION -> VaultColors.Mint
    MediaType.VOICE -> VaultColors.Mint
    MediaType.VIDEO_NOTE -> VaultColors.Crimson
    else -> VaultColors.TextSecondary
  }

val MediaType.label: String
  get() = when (this) {
    MediaType.PHOTO -> "Photo"
    MediaType.VIDEO -> "Video"
    MediaType.DOCUMENT -> "Document"
    MediaType.AUDIO -> "Audio"
    MediaType.ARCHIVE -> "Archive"
    MediaType.ANIMATION -> "Animation"
    MediaType.VOICE -> "Voice"
    MediaType.VIDEO_NOTE -> "Video note"
    else -> "File"
  }

/** Human byte size, e.g. "4.2 MB". */
fun formatBytes(bytes: Long): String {
  if (bytes <= 0L) return "0 B"
  val units = listOf("B", "KB", "MB", "GB", "TB")
  var value = bytes.toDouble()
  var index = 0
  while (value >= 1024 && index < units.lastIndex) {
    value /= 1024
    index++
  }
  return if (index == 0) "${bytes} B" else String.format(Locale.US, "%.1f %s", value, units[index])
}

/** Short duration like "12:04" or "1:02:33". */
fun formatDuration(seconds: Long?): String? {
  if (seconds == null || seconds <= 0) return null
  val h = seconds / 3600
  val m = (seconds % 3600) / 60
  val s = seconds % 60
  return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
  else String.format(Locale.US, "%d:%02d", m, s)
}

/** Relative timestamp for feed metadata. */
fun formatRelative(timestamp: Long): String {
  if (timestamp <= 0L) return ""
  val delta = System.currentTimeMillis() - timestamp
  val minute = 60_000L
  val hour = 60 * minute
  val day = 24 * hour
  return when {
    delta < minute -> "Just now"
    delta < hour -> "${delta / minute}m ago"
    delta < day -> "${delta / hour}h ago"
    delta < 7 * day -> "${delta / day}d ago"
    delta < 30 * day -> "${delta / (7 * day)}w ago"
    delta < 365 * day -> "${delta / (30 * day)}mo ago"
    else -> "${delta / (365 * day)}y ago"
  }
}

/**
 * Large 16:9 media tile — the primary discovery card.
 * Photos and videos render as artwork; documents fall back to gradient + icon.
 */
@Composable
fun MediaTile(
  item: CloudItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  sourceTitle: String? = null,
  wide: Boolean = false,
) {
  Column(modifier = modifier.clickable(onClick = onClick)) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(RoundedCornerShape(18.dp)),
    ) {
      MediaPlaceholder(
        seed = item.id,
        modifier = Modifier.fillMaxSize(),
        icon = null,
      )
      if (item.mediaType == MediaType.PHOTO || item.mediaType == MediaType.VIDEO || item.mediaType == MediaType.ARCHIVE) {
        app.cloudvault.android.app.ui.components.LocalThumbnail(
          item = item,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        Icon(
          imageVector = item.mediaType.icon,
          contentDescription = null,
          tint = Color.White.copy(alpha = 0.92f),
          modifier = Modifier.align(Alignment.Center).size(34.dp),
        )
      }
      // Bottom scrim for legibility of badges.
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .align(Alignment.BottomCenter)
          .background(
            Brush.verticalGradient(
              listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
            ),
          ),
      )
      if (item.mediaType == MediaType.VIDEO || item.mediaType == MediaType.ANIMATION || item.mediaType == MediaType.ARCHIVE) {
        Box(
          modifier = Modifier
            .align(Alignment.Center)
            .size(46.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.Filled.PlayArrow,
            contentDescription = "Play",
            tint = Color.White,
            modifier = Modifier.size(26.dp),
          )
        }
        formatDuration(item.durationSeconds)?.let { duration ->
          Box(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(8.dp)
              .clip(RoundedCornerShape(7.dp))
              .background(Color.Black.copy(alpha = 0.72f))
              .padding(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Text(duration, style = NumericStyle, color = Color.White)
          }
        }
      }
      if (item.localFilePath != null) {
        Box(modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
          VaultBadge(text = "Offline", color = VaultColors.Mint, solid = false)
        }
      }
    }

    Spacer(Modifier.height(10.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(Brush.linearGradient(VaultColors.gradientFor(item.sourceId))),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = (sourceTitle ?: item.mediaType.label).take(1).uppercase(),
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.displayName.ifBlank { item.originalFileName },
          style = MaterialTheme.typography.titleSmall,
          color = VaultColors.TextPrimary,
          maxLines = if (wide) 2 else 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = listOfNotNull(
            sourceTitle,
            formatBytes(item.sizeBytes),
            formatRelative(item.messageDate).takeIf { it.isNotBlank() },
          ).joinToString(" · "),
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

/** Compact messenger-style file row. */
@Composable
fun FileRow(
  item: CloudItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = Space.lg, vertical = 11.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(44.dp)
        .clip(RoundedCornerShape(15.dp))
        .background(item.mediaType.accent.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        item.mediaType.icon,
        contentDescription = null,
        tint = item.mediaType.accent,
        modifier = Modifier.size(21.dp),
      )
    }
    Spacer(Modifier.width(Space.md))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        item.displayName.ifBlank { item.originalFileName },
        style = MaterialTheme.typography.bodyLarge,
        color = VaultColors.TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(2.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          subtitle ?: listOf(item.mediaType.label, formatBytes(item.sizeBytes)).joinToString(" · "),
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (trailing != null) {
      Spacer(Modifier.width(Space.sm))
      trailing()
    }
  }
}

/** Horizontal channel/source card used on the Channels tab. */
@Composable
fun ChannelCard(
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  badge: String? = null,
  badgeColor: Color = VaultColors.SignalBlue,
  seed: String = title,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(VaultColors.Velvet)
      .clickable(onClick = onClick)
      .padding(horizontal = Space.lg, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(46.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Brush.linearGradient(VaultColors.gradientFor(seed))),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        title.take(1).uppercase(),
        style = MaterialTheme.typography.titleMedium,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
    }
    Spacer(Modifier.width(Space.md))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = VaultColors.TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(3.dp))
      Text(
        subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = VaultColors.TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (badge != null) {
      Spacer(Modifier.width(Space.sm))
      VaultBadge(text = badge, color = badgeColor)
    }
  }
}

/** Two-column adaptive grid helper layout. */
@Composable
fun MediaGrid(
  items: List<CloudItem>,
  onItemClick: (CloudItem) -> Unit,
  modifier: Modifier = Modifier,
  sourceTitles: Map<String, String> = emptyMap(),
  columns: Int = 2,
) {
  val rows = items.chunked(columns.coerceAtLeast(1))
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
    rows.forEach { rowItems ->
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        rowItems.forEach { item ->
          Box(modifier = Modifier.weight(1f)) {
            MediaTile(
              item = item,
              onClick = { onItemClick(item) },
              sourceTitle = sourceTitles[item.sourceId],
            )
          }
        }
        repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
      }
    }
  }
}

/** Fallback gradient block for media that cannot be decoded. */
@Composable
fun BrokenMedia(seed: String, modifier: Modifier = Modifier) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    MediaPlaceholder(seed = seed, modifier = Modifier.fillMaxSize(), icon = Icons.Filled.BrokenImage)
  }
}
