package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.ArrowBackIcon
import app.cloudvault.android.core.designsystem.component.NeonButton
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonChip
import app.cloudvault.android.core.designsystem.component.NeonEmptyState
import app.cloudvault.android.core.designsystem.component.NeonFilledButton
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonSection
import app.cloudvault.android.core.designsystem.theme.ColorPalette
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
  @Suppress("UNUSED_PARAMETER") itemId: String,
  onNavigateTo: (NavDestination) -> Unit,
) {
  val item = remember { emptyList<CloudItem>().firstOrNull() }

  Column(
    modifier = Modifier.fillMaxSize(),
  ) {
    TopAppBar(
      title = { Text(item?.displayName ?: "File") },
      colors = TopAppBarDefaults.topAppBarColors(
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
          icon = Icons.Default.Download,
          contentDescription = "Download",
        )
        NeonIconButton(
          onClick = { /* share/export */ },
          icon = Icons.Default.Share,
          contentDescription = "Export/Share",
        )
      },
    )

    if (item == null) {
      NeonEmptyState(
        icon = Icons.AutoMirrored.Filled.Help,
        title = "File Not Found",
        subtitle = "The requested item is no longer available.",
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(
              ColorPalette.SurfaceElevated,
              shape = RoundedCornerShape(16.dp),
            ),
          contentAlignment = Alignment.Center,
        ) {
          when (item.mediaType) {
            MediaType.PHOTO -> Icon(
              imageVector = Icons.Default.Image,
              contentDescription = null,
              tint = ColorPalette.NeonCyan,
              modifier = Modifier.size(48.dp),
            )
            MediaType.VIDEO -> Icon(
              imageVector = Icons.Default.Videocam,
              contentDescription = null,
              tint = ColorPalette.NeonMagenta,
              modifier = Modifier.size(48.dp),
            )
            MediaType.AUDIO -> Icon(
              imageVector = Icons.Default.Audiotrack,
              contentDescription = null,
              tint = ColorPalette.NeonAmber,
              modifier = Modifier.size(48.dp),
            )
            else -> Icon(
              imageVector = Icons.Default.Description,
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
            detailRow(
              "Extension",
              item.extension.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT) ?: "—",
              ColorPalette.NeonMagenta,
            )
            detailRow("Size", formatSize(item.sizeBytes), ColorPalette.NeonAmber)
            detailRow("MIME Type", item.mimeType, ColorPalette.TextSecondary)
            detailRow(
              "Availability",
              item.availability.name.toTitleCase(),
              availabilityColor(item.availability),
            )
            detailRow("Message ID", item.telegramMessageId.toString(), ColorPalette.TextSecondary)
            detailRow("Source ID", item.sourceId, ColorPalette.TextSecondary)

            val caption = item.caption
            if (!caption.isNullOrBlank()) {
              Spacer(modifier = Modifier.height(12.dp))
              NeonSection(
                title = "Caption",
                modifier = Modifier.fillMaxWidth(),
              )
              Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium,
                color = ColorPalette.TextPrimary,
              )
            }

            val sha = item.sha256
            if (!sha.isNullOrBlank()) {
              Spacer(modifier = Modifier.height(12.dp))
              NeonSection(
                title = "SHA-256 Integrity",
                modifier = Modifier.fillMaxWidth(),
              )
              Text(
                text = sha,
                style = MaterialTheme.typography.bodySmall,
                color = ColorPalette.TextSecondary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NeonFilledButton(
            onClick = { /* download */ },
            enabled = item.availability == ItemAvailability.AVAILABLE,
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

        Spacer(modifier = Modifier.height(8.dp))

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

@Composable
private fun detailRow(
  label: String,
  value: String,
  @Suppress("UNUSED_PARAMETER") accent: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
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

private fun availabilityColor(av: ItemAvailability): Color = when (av) {
  ItemAvailability.AVAILABLE -> ColorPalette.NeonCyan
  ItemAvailability.PENDING -> ColorPalette.NeonAmber
  ItemAvailability.MISSING -> ColorPalette.NeonRed
  ItemAvailability.DELETED -> ColorPalette.TextMuted
  ItemAvailability.UNSUPPORTED -> ColorPalette.TextMuted
}

private fun String.toTitleCase(): String =
  lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }

private fun formatSize(bytes: Long): String {
  if (bytes < 1024L) return "$bytes B"
  val pre = arrayOf("B", "KB", "MB", "GB", "TB")
  val exp = (ln(bytes.toDouble()) / ln(1024.0)).toInt().coerceIn(0, pre.lastIndex)
  return String.format(Locale.US, "%.1f %s", bytes.toDouble() / 1024.0.pow(exp), pre[exp])
}
