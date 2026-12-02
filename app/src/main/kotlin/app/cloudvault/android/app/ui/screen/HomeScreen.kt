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
fun HomeScreen(
  onNavigateTo: (NavDestination) -> Unit,
  onLogout: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("CloudVault") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
      ),
      actions = {
        IconButton(onClick = { onNavigateTo(NavDestination.Settings) }) {
          Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.Settings,
            contentDescription = "Settings",
          )
        }
      },
    )
    Text("Storage Sources", style = MaterialTheme.typography.titleLarge)
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "Create a private storage channel or connect an existing channel " +
        "available to your Telegram account.",
      style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(
      onClick = { onNavigateTo(NavDestination.Sources) },
      modifier = Modifier.fillMaxWidth(0.6f),
    ) {
      Text("Manage Sources")
    }
    Spacer(modifier = Modifier.height(24.dp))
    Button(onClick = { onLogout() }) {
      Text("Log Out & Erase Local Data")
    }
  }
}
