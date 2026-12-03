package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.*
import app.cloudvault.android.core.designsystem.theme.ColorPalette
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme

@Composable
fun ItemDetailScreen(
  itemId: String,
  onNavigateTo: (NavDestination) -> Unit,
) {
  val item = remember { emptyList<app.cloudvault.android.core.model.CloudItem>().firstOrNull() }

  Column(
    modifier = Modifier.fillMaxSize(),
  ) {
    TopAppBar(
      title = { Text(item?.displayName ?: "File") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
      navigationIcon = {
        NeonIconButton(
          onClick = { onNavigateTo(NavDestination.Library) },
          icon = ArrowBackIcon,
          contentDescription = "Back",
        )
      },
      actions = {
        NeonIconButton(
          onClick = { /* download */ },
          icon = androidx.compose.material.icons.Icons.Default.Download,
          contentDescription = "Download",
        )
        NeonIconButton(
          onClick = { /* share/export */ },
          icon = androidx.compose.material.icons.Icons.Default.Share,
          contentDescription = "Export/Share",
        )
      },
    )

    if (item == null) {
      NeonEmptyState(
        icon = androidx.compose.material.icons.Icons.Default.Help,
        title = "File Not Found",
        subtitle = "The requested item is no longer available.",
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Hero thumbnail
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(
              ColorPalette.SurfaceElevated,
              shape = RoundedCornerShape(16.dp),
            ),
        ) {
          when (item.mediaType) {
            app.cloudvault.android.core.model.MediaType.PHOTO -> Icon(
              imageVector = androidx.compose.material.icons.Icons.Default.Image,
              contentDescription = null,
              tint = ColorPalette.NeonCyan,
              modifier = Modifier.size(48.dp),
            )
            app.cloudvault.android.core.model.MediaType.VIDEO -> Icon(
              imageVector = androidx.compose.material.icons.Icons.Default.Videocam,
              contentDescription = null,
              tint = ColorPalette.NeonMagenta,
              modifier = Modifier.size(48.dp),
            )
            app.cloudvault.android.core.model.MediaType.AUDIO -> Icon(
              imageVector = androidx.compose.material.icons.Icons.Default.Audiotrack,
              contentDescription = null,
              tint = ColorPalette.NeonAmber,
              modifier = Modifier.size(48.dp),
            )
            else -> Icon(
              imageVector = androidx.compose.material.icons.Icons.Default.Description,
              contentDescription = null,
              tint = ColorPalette.TextSecondary,
              modifier = Modifier.size(48.dp),
            )
          }
        }

        NeonCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(20.dp)) {
            NeonSection(
              title = "File Details",
              modifier = Modifier.fillMaxWidth(),
            )

            detailRow("Name", item.displayName, ColorPalette.NeonCyan)
            detailRow("Extension", item.extension?.uppercase() ?: "—", ColorPalette.NeonMagenta)
            detailRow("Size", formatSize(item.sizeBytes), ColorPalette.NeonAmber)
            detailRow("MIME Type", item.mimeType, ColorPalette.TextSecondary)
            detailRow("Availability", item.availability.name.capitalize(), availabilityColor(item.availability))
            detailRow("Message ID", item.telegramMessageId.toString(), ColorPalette.TextSecondary)
            detailRow("Source ID", item.sourceId, ColorPalette.TextSecondary)

            if (item.caption.isNotBlank()) {
              NeonSection(
                title = "Caption",
                modifier = Modifier.fillMaxWidth(),
              )
              Text(
                text = item.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = ColorPalette.TextPrimary,
              )
            }

            if (item.sha256.isNotBlank()) {
              NeonSection(
                title = "SHA-256 Integrity",
                modifier = Modifier.fillMaxWidth(),
              )
              Text(
                text = item.sha256,
                style = MaterialTheme.typography.bodySmall,
                color = ColorPalette.TextSecondary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NeonFilledButton(
            onClick = { /* download */ },
            enabled = item.availability == app.cloudvault.android.core.model.ItemAvailability.AVAILABLE,
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = if (item.localFilePath != null) "Open File" else "Download",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonCyan,
          )
          NeonButton(
            onClick = { /* share */ },
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = "Export/Share",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonMagenta,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Folder/tag membership
        NeonSection(
          title = "Organization",
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          NeonChip(
            label = "No Folder",
            selected = false,
            accent = ColorPalette.TextMuted,
            modifier = Modifier.weight(1f),
          )
          NeonChip(
            label = "No Tags",
            selected = false,
            accent = ColorPalette.TextMuted,
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}

private fun detailRow(label: String, value: String, accent: Color) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = ColorPalette.TextMuted,
      modifier = Modifier.width(120.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextPrimary,
      modifier = Modifier.weight(1f),
    )
  }
}

private fun availabilityColor(av: app.cloudvault.android.core.model.ItemAvailability): Color {
  return when (av) {
    app.cloudvault.android.core.model.ItemAvailability.AVAILABLE -> ColorPalette.NeonCyan
    app.cloudvault.android.core.model.ItemAvailability.PENDING -> ColorPalette.NeonAmber
    app.cloudvault.android.core.model.ItemAvailability.MISSING -> ColorPalette.NeonRed
    app.cloudvault.android.core.model.ItemAvailability.DELETED -> ColorPalette.TextMuted
    app.cloudvault.android.core.model.ItemAvailability.UNSUPPORTED -> ColorPalette.TextMuted
  }
}

private fun formatSize(bytes: Long): String {
  if (bytes < 1024) return "$bytes B"
  val exp = (Math.log(bytes.toDouble()) / Math.log(1024.0)).toInt()
  val pre = arrayOf("B", "KB", "MB", "GB", "TB")
  return String.format("%.1f %s", bytes.toDouble() / Math.pow(1024, exp), pre[exp])
}
