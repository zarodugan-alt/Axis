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
import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.model.TransferDirection
import app.cloudvault.android.core.model.TransferState

@Composable
fun TransfersScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  val transfers = remember { emptyList<Transfer>() }
  val selectedTab by remember { mutableStateOf(0) }

  Column(
    modifier = Modifier.fillMaxSize(),
  ) {
    TopAppBar(
      title = { Text("Transfers") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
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

    // Tab selector
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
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

    Spacer(modifier = Modifier.height(16.dp))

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
        icon = if (selectedTab == 1) androidx.compose.material.icons.Icons.Default.CloudUpload
               else if (selectedTab == 2) androidx.compose.material.icons.Icons.Default.CloudDownload
               else androidx.compose.material.icons.Icons.Default.HourglassEmpty,
        title = if (selectedTab == 1) "No Uploads" else if (selectedTab == 2) "No Downloads" else "No Transfers",
        subtitle = if (selectedTab == 1) "Upload files from your device to CloudVault storage."
                   else if (selectedTab == 2) "Download files from CloudVault to your device."
                   else "Transfer activity will appear here.",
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
                  imageVector = if (transfer.direction == TransferDirection.UPLOAD)
                    androidx.compose.material.icons.Icons.Default.CloudUpload
                  else
                    androidx.compose.material.icons.Icons.Default.CloudDownload,
                  contentDescription = null,
                  tint = if (transfer.direction == TransferDirection.UPLOAD)
                    ColorPalette.NeonMagenta else ColorPalette.NeonAmber,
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
                    text = "${transfer.direction.name.capitalize()}  •  ${formatSize(transfer.sizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorPalette.TextSecondary,
                  )
                }
                Text(
                  text = transfer.state.name.capitalize(),
                  style = MaterialTheme.typography.labelMedium,
                  color = stateColor(transfer.state),
                  fontWeight = androidx.compose.ui.text.FontWeight.Bold,
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              NeonProgress(
                progress = if (transfer.sizeBytes > 0) transfer.transferredBytes.toFloat() / transfer.sizeBytes else 0f,
                modifier = Modifier.fillMaxWidth(),
                accent = stateColor(transfer.state),
              )

              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "${(if (transfer.sizeBytes > 0) (transfer.transferredBytes.toFloat() / transfer.sizeBytes * 100).toInt() else 0)}%",
                  style = MaterialTheme.typography.bodySmall,
                  color = ColorPalette.TextMuted,
                )
                Spacer(modifier = Modifier.weight(1f))
                if (transfer.state == TransferState.UPLOADING || transfer.state == TransferState.DOWNLOADING) {
                  NeonButton(
                    onClick = { /* cancel */ },
                    modifier = Modifier.size(0.dp),
                    label = { Text("Cancel", style = MaterialTheme.typography.labelMedium) },
                    accent = ColorPalette.NeonRed,
                  )
                }
              }

              transfer.error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Error,
                    contentDescription = null,
                    tint = ColorPalette.NeonRed,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = it,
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

private fun stateColor(state: TransferState): Color {
  return when (state) {
    TransferState.COMPLETED -> ColorPalette.NeonCyan
    TransferState.UPLOADING, TransferState.DOWNLOADING -> ColorPalette.NeonMagenta
    TransferState.QUEUED, TransferState.RECONCILING -> ColorPalette.NeonAmber
    TransferState.FAILED, TransferState.CANCELLED -> ColorPalette.NeonRed
    TransferState.PAUSED -> ColorPalette.TextMuted
    else -> ColorPalette.TextSecondary
  }
}

private fun formatSize(bytes: Long): String {
  if (bytes < 1024) return "$bytes B"
  val exp = (Math.log(bytes.toDouble()) / Math.log(1024.0)).toInt()
  val pre = arrayOf("B", "KB", "MB", "GB", "TB")
  return String.format("%.1f %s", bytes.toDouble() / Math.pow(1024, exp), pre[exp])
}
