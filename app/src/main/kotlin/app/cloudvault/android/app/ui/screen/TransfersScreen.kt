package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.ArrowBackIcon
import app.cloudvault.android.core.designsystem.component.NeonButton
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonChip
import app.cloudvault.android.core.designsystem.component.NeonEmptyState
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonProgress
import app.cloudvault.android.core.designsystem.theme.ColorPalette
import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.model.TransferDirection
import app.cloudvault.android.core.model.TransferState
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransfersScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  val transfers = remember { emptyList<Transfer>() }
  var selectedTab by remember { mutableIntStateOf(0) }

  Column(
    modifier = Modifier.fillMaxSize(),
  ) {
    TopAppBar(
      title = { Text("Transfers") },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
      navigationIcon = {
        NeonIconButton(
          onClick = { onNavigateTo(NavDestination.Home) },
          icon = ArrowBackIcon,
          contentDescription = "Back",
        )
      },
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      NeonChip(
        label = "All (${transfers.size})",
        selected = selectedTab == 0,
        accent = ColorPalette.NeonCyan,
        onClick = { selectedTab = 0 },
        modifier = Modifier.weight(1f),
      )
      NeonChip(
        label = "Uploads",
        selected = selectedTab == 1,
        accent = ColorPalette.NeonMagenta,
        onClick = { selectedTab = 1 },
        modifier = Modifier.weight(1f),
      )
      NeonChip(
        label = "Downloads",
        selected = selectedTab == 2,
        accent = ColorPalette.NeonAmber,
        onClick = { selectedTab = 2 },
        modifier = Modifier.weight(1f),
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    val filtered = transfers.filter {
      when (selectedTab) {
        0 -> true
        1 -> it.direction == TransferDirection.UPLOAD
        2 -> it.direction == TransferDirection.DOWNLOAD
        else -> true
      }
    }

    if (filtered.isEmpty()) {
      NeonEmptyState(
        icon = when (selectedTab) {
          1 -> Icons.Default.CloudUpload
          2 -> Icons.Default.CloudDownload
          else -> Icons.Default.HourglassEmpty
        },
        title = when (selectedTab) {
          1 -> "No Uploads"
          2 -> "No Downloads"
          else -> "No Transfers"
        },
        subtitle = when (selectedTab) {
          1 -> "Upload files from your device to CloudVault storage."
          2 -> "Download files from CloudVault to your device."
          else -> "Transfer activity will appear here."
        },
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(0.dp),
      ) {
        items(filtered, key = { it.id }) { transfer ->
          NeonCard(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 6.dp),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = if (transfer.direction == TransferDirection.UPLOAD) {
                    Icons.Default.CloudUpload
                  } else {
                    Icons.Default.CloudDownload
                  },
                  contentDescription = null,
                  tint = if (transfer.direction == TransferDirection.UPLOAD) {
                    ColorPalette.NeonMagenta
                  } else {
                    ColorPalette.NeonAmber
                  },
                  modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = transfer.originalFileName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ColorPalette.TextPrimary,
                    maxLines = 1,
                  )
                  Text(
                    text = "${transfer.direction.name.toTitleCase()}  •  ${formatSize(transfer.sizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorPalette.TextSecondary,
                  )
                }
                Text(
                  text = transfer.state.name.toTitleCase(),
                  style = MaterialTheme.typography.labelMedium,
                  color = stateColor(transfer.state),
                  fontWeight = FontWeight.Bold,
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              NeonProgress(
                progress = if (transfer.sizeBytes > 0L) {
                  transfer.transferredBytes.toFloat() / transfer.sizeBytes
                } else {
                  0f
                },
                modifier = Modifier.fillMaxWidth(),
                accent = stateColor(transfer.state),
              )

              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                val pct = if (transfer.sizeBytes > 0L) {
                  (transfer.transferredBytes.toFloat() / transfer.sizeBytes * 100).toInt()
                } else {
                  0
                }
                Text(
                  text = "$pct%",
                  style = MaterialTheme.typography.bodySmall,
                  color = ColorPalette.TextMuted,
                )
                Spacer(modifier = Modifier.weight(1f))
                if (transfer.state == TransferState.UPLOADING || transfer.state == TransferState.DOWNLOADING) {
                  NeonButton(
                    onClick = { /* cancel */ },
                    label = { Text("Cancel", style = MaterialTheme.typography.labelMedium) },
                    accent = ColorPalette.NeonRed,
                  )
                }
              }

              transfer.error?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    tint = ColorPalette.NeonRed,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorPalette.NeonRed,
                    maxLines = 2,
                  )
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

private fun stateColor(state: TransferState): Color = when (state) {
  TransferState.COMPLETED -> ColorPalette.NeonCyan
  TransferState.UPLOADING, TransferState.DOWNLOADING -> ColorPalette.NeonMagenta
  TransferState.QUEUED, TransferState.RECONCILING -> ColorPalette.NeonAmber
  TransferState.FAILED, TransferState.CANCELLED -> ColorPalette.NeonRed
  TransferState.PAUSED -> ColorPalette.TextMuted
  else -> ColorPalette.TextSecondary
}

private fun String.toTitleCase(): String =
  lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }

private fun formatSize(bytes: Long): String {
  if (bytes < 1024L) return "$bytes B"
  val pre = arrayOf("B", "KB", "MB", "GB", "TB")
  val exp = (ln(bytes.toDouble()) / ln(1024.0)).toInt().coerceIn(0, pre.lastIndex)
  return String.format(Locale.US, "%.1f %s", bytes.toDouble() / 1024.0.pow(exp), pre[exp])
}
