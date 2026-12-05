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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.viewmodel.SettingsViewModel
import app.cloudvault.android.core.designsystem.component.VaultChip
import app.cloudvault.android.core.designsystem.component.VaultGroup
import app.cloudvault.android.core.designsystem.component.VaultSectionHeader
import app.cloudvault.android.core.designsystem.component.VaultSeparator
import app.cloudvault.android.core.designsystem.component.VaultToggleRow
import app.cloudvault.android.core.designsystem.component.VaultTopBar
import app.cloudvault.android.core.designsystem.component.VaultListRow
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors

/** Security center: app lock, session posture, data controls. */
@Composable
fun SecurityScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: SettingsViewModel = hiltViewModel(),
) {
  val security by viewModel.security.collectAsState()
  var confirmErase by remember { mutableStateOf(false) }
  val lockOptions = listOf(0L to "Immediately", 30L to "30 sec", 300L to "5 min", 3600L to "1 hour")

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
    contentPadding = PaddingValues(bottom = 40.dp),
  ) {
    item(key = "top") {
      VaultTopBar(title = "Security center", onBack = onBack)
    }
    item(key = "hero") {
      Column(
        modifier = Modifier
          .padding(horizontal = Space.gutter)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(Brush.linearGradient(listOf(VaultColors.Mint.copy(alpha = 0.22f), VaultColors.SignalBlue.copy(alpha = 0.18f))))
          .padding(18.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.Security, contentDescription = null, tint = VaultColors.Mint, modifier = Modifier.size(24.dp))
          Spacer(Modifier.width(10.dp))
          Text(
            "Your vault is encrypted at rest",
            style = MaterialTheme.typography.titleSmall,
            color = VaultColors.TextPrimary,
          )
        }
        Spacer(Modifier.height(8.dp))
        Text(
          "The local index uses SQLCipher with a device-bound key. Telegram credentials and the TDLib database key are wrapped by Android Keystore (AES-256-GCM).",
          style = MaterialTheme.typography.bodySmall,
          color = VaultColors.TextSecondary,
        )
      }
      Spacer(Modifier.height(16.dp))
    }

    item(key = "lockHeader") {
      VaultSectionHeader(
        title = "App lock",
        subtitle = "Separate from Telegram two-step verification",
        modifier = Modifier.padding(horizontal = Space.gutter),
      )
      Spacer(Modifier.height(8.dp))
    }

    item(key = "lockGroup") {
      VaultGroup(modifier = Modifier.padding(horizontal = Space.gutter)) {
        VaultToggleRow(
          icon = Icons.Filled.Fingerprint,
          title = "Biometric unlock",
          subtitle = if (security.hasCredentials) "Fingerprint or face on launch" else "Connect Telegram first",
          checked = security.biometricEnabled,
          enabled = security.hasCredentials,
          onCheckedChange = viewModel::setBiometricEnabled,
        )
        VaultSeparator()
        Column(modifier = Modifier.padding(horizontal = Space.lg, vertical = 12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Timer, contentDescription = null, tint = VaultColors.SignalBlue, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text("Auto-lock after", style = MaterialTheme.typography.bodyLarge, color = VaultColors.TextPrimary)
          }
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            lockOptions.forEach { (seconds, label) ->
              VaultChip(
                label = label,
                selected = security.autoLockTimeoutSeconds == seconds,
                onClick = { viewModel.setAutoLock(seconds) },
              )
            }
          }
        }
      }
      Spacer(Modifier.height(16.dp))
    }

    item(key = "sessionHeader") {
      VaultSectionHeader(
        title = "Session",
        subtitle = "What is stored on this device",
        modifier = Modifier.padding(horizontal = Space.gutter),
      )
      Spacer(Modifier.height(8.dp))
    }

    item(key = "sessionGroup") {
      VaultGroup(modifier = Modifier.padding(horizontal = Space.gutter)) {
        VaultListRow(
          icon = Icons.Filled.Lock,
          title = "Stored credentials",
          subtitle = if (security.hasCredentials) "API ID + hash, Keystore encrypted" else "None stored",
          iconTint = if (security.hasCredentials) VaultColors.Mint else VaultColors.Amber,
          trailing = {
            Text(
              if (security.hasCredentials) "Secure" else "Not set",
              style = MaterialTheme.typography.labelSmall,
              color = VaultColors.TextMuted,
            )
          },
        )
        VaultSeparator()
        VaultListRow(
          icon = Icons.Filled.Fingerprint,
          title = "Login codes & passwords",
          subtitle = "Never stored — used once and discarded",
          iconTint = VaultColors.Mint,
        )
      }
      Spacer(Modifier.height(16.dp))
    }

    item(key = "dangerHeader") {
      VaultSectionHeader(
        title = "Data controls",
        modifier = Modifier.padding(horizontal = Space.gutter),
      )
      Spacer(Modifier.height(8.dp))
    }

    item(key = "dangerGroup") {
      VaultGroup(modifier = Modifier.padding(horizontal = Space.gutter)) {
        VaultListRow(
          icon = Icons.Filled.DeleteForever,
          title = "Erase all local data",
          subtitle = "Index, session, staged files, credentials",
          iconTint = MaterialTheme.colorScheme.error,
          onClick = { confirmErase = true },
        )
      }
    }
  }

  if (confirmErase) {
    AlertDialog(
      onDismissRequest = { confirmErase = false },
      title = { Text("Erase everything local?") },
      text = { Text("Telegram messages and channel files stay in the cloud. This device will be reset to a blank vault.") },
      confirmButton = {
        TextButton(onClick = {
          viewModel.eraseLocalData()
          confirmErase = false
        }) { Text("Erase", color = MaterialTheme.colorScheme.error) }
      },
      dismissButton = { TextButton(onClick = { confirmErase = false }) { Text("Cancel") } },
    )
  }
}
