package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.cloudvault.android.app.viewmodel.AuthViewModel
import app.cloudvault.android.app.viewmodel.SettingsViewModel
import app.cloudvault.android.core.designsystem.component.VaultButton
import app.cloudvault.android.core.designsystem.component.VaultCard
import app.cloudvault.android.core.designsystem.component.VaultGroup
import app.cloudvault.android.core.designsystem.component.VaultListRow
import app.cloudvault.android.core.designsystem.component.VaultSectionHeader
import app.cloudvault.android.core.designsystem.component.VaultTopBar
import app.cloudvault.android.core.designsystem.theme.Space
import app.cloudvault.android.core.designsystem.theme.VaultColors
import app.cloudvault.android.core.model.AuthorizationState

/** Credentials management: shows masked hash, allows re-entry and sign-out. */
@Composable
fun CredentialsScreen(
  onBack: () -> Unit,
  onEditCredentials: () -> Unit,
  onLoggedOut: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: AuthViewModel = hiltViewModel(),
  settingsViewModel: SettingsViewModel = hiltViewModel(),
) {
  val masked by viewModel.maskedHash.collectAsState()
  val auth by settingsViewModel.authState.collectAsState()
  androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.bootstrap() }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(VaultColors.Canvas),
    contentPadding = PaddingValues(bottom = 40.dp),
  ) {
    item { VaultTopBar(title = "API credentials", onBack = onBack) }

    item {
      Column(modifier = Modifier.padding(horizontal = Space.gutter)) {
        VaultCard(modifier = Modifier.fillMaxSize()) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              "Stored credential",
              style = MaterialTheme.typography.labelSmall,
              color = VaultColors.TextMuted,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              masked ?: "No credentials stored",
              style = MaterialTheme.typography.titleMedium,
              color = VaultColors.TextPrimary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
              if (auth is AuthorizationState.Ready) "Active session connected" else "No active Telegram session",
              style = MaterialTheme.typography.bodySmall,
              color = VaultColors.TextSecondary,
            )
          }
        }
        Spacer(Modifier.height(16.dp))
        VaultSectionHeader(title = "Manage")
        Spacer(Modifier.height(8.dp))
        VaultGroup {
          VaultListRow(
            icon = Icons.Filled.Key,
            title = "Replace credentials",
            subtitle = "Enter a new API ID and hash",
            onClick = onEditCredentials,
          )
          VaultListRow(
            icon = Icons.Filled.Lock,
            title = "Sign out",
            subtitle = "End the Telegram session on this device",
            onClick = {
              settingsViewModel.logout()
              onLoggedOut()
            },
          )
        }
        Spacer(Modifier.height(16.dp))
        VaultButton(
          label = "Edit credentials",
          onClick = onEditCredentials,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }
}
