package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.*
import app.cloudvault.android.core.designsystem.theme.ColorPalette
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme

@Composable
fun SourceListScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("Storage Channels") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
    )

    Text(
      text = "Private Telegram channels used for storage",
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
    )

    Spacer(modifier = Modifier.height(16.dp))

    LazyColumn(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(emptyList()) { source ->
        sourceRow(
          name = source.name,
          itemCount = source.itemCount,
          status = source.status,
          onClick = { onNavigateTo(NavDestination.SourceDetail) },
        )
      }
    }

    if (true) { // replaced by ViewModel observation of empty state
      NeonEmptyState(
        icon = androidx.compose.material.icons.Icons.Default.CloudOff,
        title = "No storage channels",
        subtitle = "Connect a private Telegram channel to start storing files.",
        action = NeonFilledButton(
          onClick = { onNavigateTo(NavDestination.SourceDetail) },
          label = {
            Text(
              text = "Connect Channel",
              style = MaterialTheme.typography.labelLarge,
            )
          },
          accent = ColorPalette.NeonCyan,
        ),
      )
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

private data class SourceItem(
  val name: String,
  val itemCount: Int,
  val status: String,
)

@Composable
private fun sourceRow(
  name: String,
  itemCount: Int,
  status: String,
  onClick: () -> Unit,
) {
  NeonCard(
    modifier = Modifier.fillMaxWidth(),
    onClick = onClick,
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .background(ColorPalette.NeonCyan.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)),
          contentAlignment = Alignment.Center,
      ) {
        Box(modifier = Modifier.size(4.dp).background(ColorPalette.NeonCyan, shape = RoundedCornerShape(2.dp)))
      }
      Spacer(modifier = Modifier.width(16.dp))
      Column {
        Text(
          text = name,
          style = MaterialTheme.typography.bodyMedium,
          color = ColorPalette.TextPrimary,
          fontWeight = androidx.compose.ui.text.FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "$itemCount items • $status",
          style = MaterialTheme.typography.bodySmall,
          color = ColorPalette.TextSecondary,
        )
      }
      Spacer(modifier = Modifier.weight(1f))
      Text(
        text = status,
        style = MaterialTheme.typography.bodySmall,
        color = ColorPalette.NeonMagenta,
        fontWeight = androidx.compose.ui.text.FontWeight.Bold,
      )
    }
  }
}
