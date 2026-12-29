package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.ui.common.rememberCreateDocument
import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.viewmodel.SettingsViewModel
import app.cloudvault.android.core.designsystem.component.VaultAvatar
import app.cloudvault.android.core.designsystem.component.VaultBadge
import app.cloudvault.android.core.designsystem.component.VaultGroup
import app.cloudvault.android.core.designsystem.component.VaultListRow
import app.cloudvault.android.core.designsystem.component.VaultSectionHeader
import app.cloudvault.android.core.designsystem.component.VaultSeparator
import app.cloudvault.android.core.designsystem.component.VaultToggleRow
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.AuthorizationState

/** Settings hub: account, storage, security, backup, about. */
@Composable
fun SettingsScreen(
  onEditCredentials: () -> Unit,
  onOpenSecurity: () -> Unit,
  onOpenTransfers: () -> Unit,
  onLoggedOut: () -> Unit,
  onManageChannels: () -> Unit = {},
  modifier: Modifier = Modifier,
  viewModel: SettingsViewModel = hiltViewModel(),
) {
  val auth by viewModel.authState.collectAsState()
  val security by viewModel.security.collectAsState()
  val usage by viewModel.storageUsage.collectAsState()
  val itemCount by viewModel.itemCount.collectAsState()
  val channelCount by viewModel.channelCount.collectAsState()
  val slideshowInterval by viewModel.zipSlideshowIntervalSeconds.collectAsState()
  val cacheUsage by viewModel.cacheUsage.collectAsState()
  val cacheLimit by viewModel.cacheLimit.collectAsState()
  val message by viewModel.message.collectAsState()

  var confirmErase by remember { mutableStateOf(false) }

  val exportLauncher = rememberCreateDocument(mimeType = "application/json") { uri ->
    viewModel.export(uri.toString())
  }

  val user = (auth as? AuthorizationState.Ready)?.telegramUser
  val accountName = listOfNotNull(user?.firstName, user?.lastName)
    .joinToString(" ")
    .ifBlank { "Telegram account" }
  val accountDetail = when (val state = auth) {
    is AuthorizationState.Ready ->
      listOfNotNull(state.telegramUser.username?.let { "@$it" }, state.telegramUser.phoneNumber)
        .joinToString(" · ")
        .ifBlank { "Telegram connected" }
    AuthorizationState.MissingApiCredentials -> "Add Telegram API credentials to sync"
    else -> state.javaClass.simpleName.replace("AuthorizationState", "")
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
    contentPadding = PaddingValues(Space.gutter, 14.dp, Space.gutter, 130.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item(key = "account") {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(
            Brush.linearGradient(
              listOf(VaultColors.SignalBlue.copy(alpha = 0.22f), VaultColors.Violet.copy(alpha = 0.18f)),
            ),
          )
          .padding(18.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          VaultAvatar(name = accountName, size = 54.dp, seed = accountName)
          Spacer(Modifier.padding(7.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              accountName,
              style = MaterialTheme.typography.titleMedium,
              color = VaultColors.TextPrimary,
            )
            Spacer(Modifier.height(3.dp))
            Text(
              accountDetail,
              style = MaterialTheme.typography.bodySmall,
              color = VaultColors.TextSecondary,
            )
          }
          VaultBadge(
            text = if (auth is AuthorizationState.Ready) "Connected" else "Not connected",
            color = if (auth is AuthorizationState.Ready) VaultColors.Mint else VaultColors.Amber,
          )
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatPill("Items", itemCount.toString(), Modifier.weight(1f))
          StatPill("Size", formatBytes(usage), Modifier.weight(1f))
          StatPill("Channels", channelCount.toString(), Modifier.weight(1f))
        }
      }
    }

    item(key = "storageHeader") {
      VaultSectionHeader(title = "Storage & sync")
    }

    item(key = "storageGroup") {
      VaultGroup {
        VaultListRow(
          icon = Icons.Filled.Link,
          title = "Manage channels",
          subtitle = "$channelCount channels · use channels as file folders",
          onClick = onManageChannels,
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.CloudSync,
          title = "Transfer queue",
          subtitle = "Live uploads and downloads",
          onClick = onOpenTransfers,
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.Key,
          title = "Telegram API credentials",
          subtitle = "Stored encrypted with Android Keystore",
          onClick = onEditCredentials,
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.Save,
          title = "Export index",
          subtitle = "Back up folders, tags and metadata as JSON",
          onClick = { exportLauncher.launch("cloudvault-index-${System.currentTimeMillis()}.json") },
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.Storage,
          title = "Indexed file sizes",
          subtitle = "${formatBytes(usage)} across $itemCount Telegram files",
          iconTint = VaultColors.Mint,
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.Memory,
          title = "Media cache on this device",
          subtitle = "${formatBytes(cacheUsage)} used · up to ${formatBytes(cacheLimit)}. " +
            "Streamed media is evicted automatically; saved files are never touched.",
          iconTint = VaultColors.Amber,
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.DeleteSweep,
          title = "Clear media cache",
          subtitle = "Frees device space — nothing is removed from Telegram",
          onClick = viewModel::clearCache,
        )
      }
    }

    item(key = "slideshowHeader") {
      VaultSectionHeader(title = "ZIP slideshow", subtitle = "Choose how quickly archive images advance")
    }
    item(key = "slideshowSettings") {
      VaultGroup {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
          Text(
            "Auto-advance interval",
            style = MaterialTheme.typography.bodyLarge,
            color = VaultColors.TextPrimary,
          )
          Text(
            "The first image in each ZIP becomes its cover. Slideshow previews are extracted on demand.",
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextMuted,
          )
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(2L, 3L, 4L, 5L, 8L).forEach { seconds ->
              TextButton(onClick = { viewModel.setZipSlideshowIntervalSeconds(seconds) }) {
                Text(
                  "${seconds}s",
                  color = if (slideshowInterval == seconds) VaultColors.SignalBlue else VaultColors.TextMuted,
                )
              }
            }
          }
        }
      }
    }

    item(key = "securityHeader") { VaultSectionHeader(title = "Security") }

    item(key = "securityGroup") {
      VaultGroup {
        VaultToggleRow(
          icon = Icons.Filled.Fingerprint,
          title = "Biometric app lock",
          subtitle = if (security.hasCredentials) {
            "Ask for fingerprint or face on launch"
          } else {
            "Available after Telegram is connected"
          },
          checked = security.biometricEnabled,
          enabled = security.hasCredentials,
          onCheckedChange = viewModel::setBiometricEnabled,
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.AdminPanelSettings,
          title = "Security center",
          subtitle = "Session, local encryption, data controls",
          onClick = onOpenSecurity,
        )
      }
    }

    item(key = "aboutHeader") { VaultSectionHeader(title = "About") }

    item(key = "aboutGroup") {
      VaultGroup {
        VaultListRow(
          icon = Icons.Filled.Info,
          title = "CloudVault",
          subtitle = "Version 1.0.0 · TDLib 1.8.63",
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.Movie,
          title = "Design language",
          subtitle = "Channel-first files with fluid media browsing",
          iconTint = VaultColors.Violet,
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.Link,
          title = "Telegram API",
          subtitle = "my.telegram.org/apps",
          iconTint = VaultColors.SignalBlue,
          onClick = onEditCredentials,
        )
      }
    }

    item(key = "dangerHeader") { VaultSectionHeader(title = "Account") }

    item(key = "dangerGroup") {
      VaultGroup {
        VaultListRow(
          icon = Icons.Filled.Logout,
          title = "Log out of Telegram",
          subtitle = "Disconnects Telegram; channel messages are unchanged",
          onClick = {
            viewModel.logout()
            onLoggedOut()
          },
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.DeleteForever,
          title = "Erase all local data",
          subtitle = "Removes session, index, staged files and credentials",
          iconTint = MaterialTheme.colorScheme.error,
          onClick = { confirmErase = true },
        )
      }
    }

    if (message != null) {
      item(key = "message") {
        Column {
          Text(
            message.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = VaultColors.TextSecondary,
          )
          TextButton(onClick = viewModel::clearMessage) { Text("Dismiss") }
        }
      }
    }
  }

  if (confirmErase) {
    AlertDialog(
      onDismissRequest = { confirmErase = false },
      title = { Text("Erase local data?") },
      text = {
        Text(
          "This deletes the encrypted index, staged files, TDLib session and stored API credentials from this device. Messages in Telegram are not deleted.",
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.eraseLocalData()
            confirmErase = false
          },
        ) { Text("Erase") }
      },
      dismissButton = { TextButton(onClick = { confirmErase = false }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(Color.Black.copy(alpha = 0.22f))
      .padding(vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      value,
      style = MaterialTheme.typography.titleMedium,
      color = VaultColors.TextPrimary,
      fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(2.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = VaultColors.TextMuted)
  }
}
