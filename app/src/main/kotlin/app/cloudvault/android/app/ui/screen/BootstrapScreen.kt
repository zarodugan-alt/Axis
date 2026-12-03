package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme

@Composable
fun BootstrapScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = "CloudVault",
      style = MaterialTheme.typography.displayLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "Personal cloud storage backed by Telegram channels",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(32.dp))
    val hasCredentials = false // replaced by ViewModel observation
    if (hasCredentials) {
      Button(onClick = { onNavigateTo(NavDestination.Authorization) }) {
        Text("Restore Session")
      }
    } else {
      Button(onClick = { onNavigateTo(NavDestination.CredentialSetup) }) {
        Text("Set Up API Credentials")
      }
    }
  }
}
