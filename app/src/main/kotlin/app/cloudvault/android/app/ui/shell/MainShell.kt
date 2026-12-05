package app.cloudvault.android.app.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.viewmodel.TransfersViewModel
import app.cloudvault.android.core.designsystem.component.VaultAvatar
import app.cloudvault.android.core.designsystem.component.VaultProgress
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.model.TransferDirection
import app.cloudvault.android.core.model.TransferState
import androidx.hilt.navigation.compose.hiltViewModel

/** Bottom navigation destinations of the shell. */
enum class ShellTab(val label: String, val icon: ImageVector, val outlined: ImageVector) {
  FEED("Feed", Icons.Filled.Home, Icons.Outlined.Cloud),
  CHANNELS("Channels", Icons.Filled.Tv, Icons.Outlined.Cloud),
  LIBRARY("Library", Icons.Filled.Folder, Icons.Outlined.Cloud),
  TRANSFERS("Transfers", Icons.Filled.SwapVert, Icons.Outlined.Cloud),
  SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
}

/**
 * Top bar: brand mark, instant search pill, upload action, sync status.
 * Feels like a media platform header with messenger-grade density.
 */
@Composable
fun VaultTopBar(
  syncLabel: String,
  syncOnline: Boolean,
  onSearch: () -> Unit,
  onUpload: () -> Unit,
  onAvatar: () -> Unit,
  modifier: Modifier = Modifier,
  accountLabel: String = "You",
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(VaultColors.Canvas)
      .statusBarsPadding()
      .padding(horizontal = Space.gutter, vertical = 10.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable(onClick = onAvatar),
      ) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(VaultColors.SignalBlue, VaultColors.Violet))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.Filled.CloudUpload,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(17.dp),
          )
        }
        Spacer(Modifier.width(9.dp))
        Text(
          "CloudVault",
          style = MaterialTheme.typography.titleMedium,
          color = VaultColors.TextPrimary,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(Modifier.width(Space.md))
      // Search pill
      Row(
        modifier = Modifier
          .weight(1f)
          .height(38.dp)
          .clip(RoundedCornerShape(50))
          .background(VaultColors.Velvet)
          .border(1.dp, VaultColors.Hairline, RoundedCornerShape(50))
          .clickable(onClick = onSearch)
          .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          Icons.Filled.Search,
          contentDescription = null,
          tint = VaultColors.TextMuted,
          modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          "Search your vault",
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextMuted,
        )
      }
      Spacer(Modifier.width(10.dp))
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(50))
          .background(VaultColors.SignalBlue.copy(alpha = 0.16f))
          .clickable(onClick = onUpload),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          Icons.Filled.Add,
          contentDescription = "Upload",
          tint = VaultColors.SignalBlue,
          modifier = Modifier.size(21.dp),
        )
      }
      Spacer(Modifier.width(8.dp))
      VaultAvatar(name = accountLabel, size = 36.dp)
    }
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(if (syncOnline) VaultColors.Mint else VaultColors.Amber),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        syncLabel,
        style = MaterialTheme.typography.labelSmall,
        color = VaultColors.TextMuted,
      )
    }
  }
}

/** Bottom navigation bar: 5 tabs + central upload FAB. */
@Composable
fun VaultBottomBar(
  selected: ShellTab,
  onSelect: (ShellTab) -> Unit,
  onUpload: () -> Unit,
  modifier: Modifier = Modifier,
  badgeCount: Int = 0,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(VaultColors.Canvas)
      .navigationBarsPadding(),
  ) {
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
        .height(1.dp)
        .background(VaultColors.Hairline),
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      ShellTab.entries.forEach { tab ->
        NavItem(
          tab = tab,
          selected = tab == selected,
          badge = if (tab == ShellTab.TRANSFERS) badgeCount else 0,
          onClick = { onSelect(tab) },
          modifier = Modifier.weight(1f),
        )
      }
    }
    // Floating upload action above the bar, aligned to the right.
    Box(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(end = 4.dp)
        .size(0.dp),
    )
  }
}

@Composable
private fun NavItem(
  tab: ShellTab,
  selected: Boolean,
  badge: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tint = if (selected) VaultColors.TextPrimary else VaultColors.TextMuted
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 7.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(contentAlignment = Alignment.TopEnd) {
      Icon(
        imageVector = tab.icon,
        contentDescription = tab.label,
        tint = tint,
        modifier = Modifier.size(22.dp),
      )
      if (badge > 0) {
        Box(
          modifier = Modifier
            .offsetBadge()
            .clip(CircleShape)
            .background(VaultColors.SignalBlue)
            .padding(horizontal = 5.dp, vertical = 1.dp),
        ) {
          Text(
            if (badge > 99) "99+" else badge.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF04121A),
          )
        }
      }
    }
    Spacer(Modifier.height(4.dp))
    Text(
      tab.label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      maxLines = 1,
    )
  }
}

private fun Modifier.offsetBadge(): Modifier = this.padding(start = 12.dp)

/** Floating transfer ribbon that appears while transfers are running. */
@Composable
fun MiniTransferBar(
  transfers: List<Transfer>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val active = transfers.filter {
    it.state == TransferState.UPLOADING ||
      it.state == TransferState.DOWNLOADING ||
      it.state == TransferState.STAGING ||
      it.state == TransferState.QUEUED
  }
  AnimatedVisibility(
    visible = active.isNotEmpty(),
    enter = slideInVertically(tween(220)) { it } + fadeIn(),
    exit = slideOutVertically(tween(180)) { it } + fadeOut(),
    modifier = modifier,
  ) {
    val current = active.first()
    val fraction = if (current.sizeBytes > 0L) {
      (current.transferredBytes.toFloat() / current.sizeBytes.toFloat()).coerceIn(0f, 1f)
    } else {
      0f
    }
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = Space.gutter)
        .clip(RoundedCornerShape(18.dp))
        .background(VaultColors.Slate)
        .border(1.dp, VaultColors.HairlineStrong, RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(CircleShape)
          .background(VaultColors.SignalBlue.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          if (current.direction == TransferDirection.UPLOAD) Icons.Filled.CloudUpload else Icons.Filled.SwapVert,
          contentDescription = null,
          tint = VaultColors.SignalBlue,
          modifier = Modifier.size(17.dp),
        )
      }
      Spacer(Modifier.width(11.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          current.originalFileName.ifBlank { "Transfer" },
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextPrimary,
          maxLines = 1,
        )
        Spacer(Modifier.height(5.dp))
        VaultProgress(progress = fraction, height = 3.dp)
      }
      Spacer(Modifier.width(12.dp))
      Text(
        if (current.sizeBytes > 0L) formatBytes(current.sizeBytes) else "",
        style = MaterialTheme.typography.labelSmall,
        color = VaultColors.TextMuted,
      )
    }
  }
}

/** Convenience wrapper that observes transfers for the mini bar. */
@Composable
fun ShellTransferRibbon(
  onOpenTransfers: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: TransfersViewModel = hiltViewModel(),
) {
  val transfers by viewModel.transfers.collectAsState()
  MiniTransferBar(transfers = transfers, onClick = onOpenTransfers, modifier = modifier)
}

/** Backdrop for modal sheets. */
@Composable
fun SheetScrim(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.55f))
      .clickable(onClick = onDismiss),
  )
}

/** Header used inside bottom sheets. */
@Composable
fun SheetHeader(title: String, onClose: () -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 6.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      title,
      style = MaterialTheme.typography.titleMedium,
      color = VaultColors.TextPrimary,
      modifier = Modifier.weight(1f).padding(start = 12.dp),
    )
    IconButton(onClick = onClose) {
      Icon(
        Icons.Filled.Close,
        contentDescription = "Close",
        tint = VaultColors.TextSecondary,
      )
    }
  }
}
