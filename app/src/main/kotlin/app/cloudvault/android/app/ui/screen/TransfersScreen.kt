package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.ui.components.formatRelative
import app.cloudvault.android.app.viewmodel.TransfersViewModel
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultCard
import app.cloudvault.android.core.designsystem.component.VaultEmptyState
import app.cloudvault.android.core.designsystem.component.VaultProgress
import app.cloudvault.android.core.designsystem.theme.NumericStyle
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.model.TransferDirection
import app.cloudvault.android.core.model.TransferState

/** Transfers: live durable upload/download queue with retry + cancel. */
@Composable
fun TransfersScreen(
  modifier: Modifier = Modifier,
  viewModel: TransfersViewModel = hiltViewModel(),
) {
  val transfers by viewModel.transfers.collectAsState()

  val active = transfers.filter { it.state.isActive() }
  val finished = transfers.filterNot { it.state.isActive() }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
    contentPadding = PaddingValues(Space.gutter, 14.dp, Space.gutter, 130.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (transfers.isEmpty()) {
      item(key = "empty") {
        VaultEmptyState(
          icon = Icons.Filled.SwapVert,
          title = "No transfers yet",
          subtitle = "Uploads and downloads appear here with live progress and retry controls.",
        )
      }
    }

    if (active.isNotEmpty()) {
      item(key = "activeHeader") {
        Text(
          "In progress",
          style = MaterialTheme.typography.titleMedium,
          color = VaultColors.TextPrimary,
        )
      }
      items(active, key = { it.id }) { transfer ->
        TransferCard(
          transfer = transfer,
          onCancel = { viewModel.cancel(transfer.id) },
          onRetry = { viewModel.retry(transfer.id) },
        )
      }
    }

    if (finished.isNotEmpty()) {
      item(key = "historyHeader") {
        Spacer(Modifier.height(6.dp))
        Text(
          "History",
          style = MaterialTheme.typography.titleMedium,
          color = VaultColors.TextPrimary,
        )
      }
      items(finished, key = { it.id }) { transfer ->
        TransferCard(
          transfer = transfer,
          onCancel = { viewModel.cancel(transfer.id) },
          onRetry = { viewModel.retry(transfer.id) },
        )
      }
    }
  }
}

private fun TransferState.isActive(): Boolean = when (this) {
  TransferState.QUEUED,
  TransferState.STAGING,
  TransferState.UPLOADING,
  TransferState.DOWNLOADING,
  TransferState.FINALIZING,
  TransferState.RECONCILING,
  TransferState.WAITING_FOR_NETWORK -> true
  else -> false
}

@Composable
private fun TransferCard(
  transfer: Transfer,
  onCancel: () -> Unit,
  onRetry: () -> Unit,
) {
  val fraction = if (transfer.sizeBytes > 0L) {
    (transfer.transferredBytes.toFloat() / transfer.sizeBytes.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }
  val accent = when (transfer.direction) {
    TransferDirection.UPLOAD -> VaultColors.SignalBlue
    TransferDirection.DOWNLOAD -> VaultColors.Mint
  }
  VaultCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            if (transfer.direction == TransferDirection.UPLOAD) Icons.Filled.CloudUpload else Icons.Filled.CloudDownload,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(19.dp),
          )
        }
        Spacer(Modifier.width(Space.md))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            transfer.originalFileName.ifBlank { "Untitled transfer" },
            style = MaterialTheme.typography.bodyLarge,
            color = VaultColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(3.dp))
          Text(
            listOfNotNull(
              transfer.direction.name.lowercase().replaceFirstChar { it.uppercase() },
              formatBytes(transfer.sizeBytes),
              formatRelative(transfer.updatedAt).takeIf { it.isNotBlank() },
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextMuted,
          )
        }
        Spacer(Modifier.width(6.dp))
        when (transfer.state) {
          TransferState.COMPLETED -> VaultBadge(text = "Done", color = VaultColors.Mint)
          TransferState.FAILED -> VaultBadge(text = "Failed", color = MaterialTheme.colorScheme.error)
          TransferState.CANCELLED -> VaultBadge(text = "Cancelled", color = VaultColors.TextMuted)
          else -> VaultBadge(text = transfer.state.name.lowercase().replaceFirstChar { it.uppercase() }, color = accent)
        }
      }

      if (transfer.state.isActive()) {
        Spacer(Modifier.height(12.dp))
        VaultProgress(progress = fraction, gradient = listOf(accent, VaultColors.Violet))
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            "${(fraction * 100).toInt()}%",
            style = NumericStyle,
            color = VaultColors.TextSecondary,
          )
          Spacer(Modifier.weight(1f))
          TextButton(onClick = onCancel) { Text("Cancel", color = VaultColors.TextMuted) }
        }
      }

      if (transfer.state == TransferState.FAILED || transfer.state == TransferState.CANCELLED) {
        transfer.error?.let { error ->
          Spacer(Modifier.height(8.dp))
          Text(
            error,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            maxLines = 2,
          )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          TextButton(onClick = onRetry) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = VaultColors.SignalBlue)
            Spacer(Modifier.width(6.dp))
            Text("Retry", color = VaultColors.SignalBlue)
          }
          Spacer(Modifier.weight(1f))
          TextButton(onClick = onCancel) {
            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(14.dp), tint = VaultColors.TextMuted)
            Spacer(Modifier.width(6.dp))
            Text("Dismiss", color = VaultColors.TextMuted)
          }
        }
      }
    }
  }
}
