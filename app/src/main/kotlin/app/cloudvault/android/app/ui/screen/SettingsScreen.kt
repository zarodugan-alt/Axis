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
fun SettingsScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    TopAppBar(
      title = { Text("Settings") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
      ),
      navigationIcon = {
        IconButton(onClick = { /* back */ }) {
          Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
            contentDescription = "Back",
          )
        }
      },
    )
    ListItem(
      text = { Text("Telegram API Credentials") },
      leadingContent = {
        Icon(
          imageVector = androidx.compose.material.icons.Icons.Default.Api,
          contentDescription = null,
        )
      },
      onClick = { onNavigateTo(NavDestination.Credentials) },
    )
    ListItem(
      text = { Text("App Lock (Biometric)") },
      leadingContent = {
        Icon(
          imageVector = androidx.compose.material.icons.Icons.Default.Fingerprint,
          contentDescription = null,
        )
      },
      onClick = { onNavigateTo(NavDestination.Security) },
    )
    ListItem(
      text = { Text("Export / Restore Index") },
      leadingContent = {
        Icon(
          imageVector = androidx.compose.material.icons.Icons.Default.Backup,
          contentDescription = null,
        )
      },
      onClick = { onNavigateTo(NavDestination.Backup) },
    )
    ListItem(
      text = { Text("Log Out & Erase Local Data") },
      leadingContent = {
        Icon(
          imageVector = androidx.compose.material.icons.Icons.Default.Logout,
          contentDescription = null,
        )
      },
      colors = ListItemDefaults.colors(
        containerColor = MaterialTheme.colorScheme.errorContainer
      ),
      onClick = { /* confirm then logout */ },
    )
  }
}
