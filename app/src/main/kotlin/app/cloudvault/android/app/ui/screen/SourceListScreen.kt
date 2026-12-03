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
fun SourceListScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    TopAppBar(
      title = { Text("Storage Sources") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
      ),
      navigationIcon = {
        IconButton(onClick = { /* navigate back */ }) {
          Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
            contentDescription = "Back",
          )
        }
      },
    )
    Text(
      text = "Owned storage channels are writable; external channels are read-only.",
      style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(
      onClick = { onNavigateTo(NavDestination.SourceDetail("")) },
      modifier = Modifier.fillMaxWidth(0.7f),
    ) {
      Text("Create Private Storage Channel")
    }
    Button(
      onClick = { /* connect existing */ },
      modifier = Modifier.fillMaxWidth(0.7f),
    ) {
      Text("Connect Existing Channel")
    }
  }
}
