package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.*
import app.cloudvault.android.core.designsystem.theme.ColorPalette
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme

@Composable
fun HomeScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("CloudVault") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
    )

    Text(
      text = "Welcome back",
      style = MaterialTheme.typography.titleLarge,
      color = ColorPalette.TextPrimary,
      fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "Your personal cloud storage backed by Telegram channels",
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Stats row
    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      statCard("Storage Channels", "0", "Channels connected", ColorPalette.NeonCyan)
      statCard("Indexed Items", "0", "Files indexed", ColorPalette.NeonMagenta)
      statCard("Storage Used", "0 B", "Original bytes stored", ColorPalette.NeonAmber)
      statCard("Transfers", "0", "Uploads/downloads", ColorPalette.NeonRed)
    }

    Spacer(modifier = Modifier.height(24.dp))

    NeonSection(
      title = "Quick Actions",
      subtitle = "Start storing files in your Telegram-backed cloud.",
    )

    LazyVerticalGrid(
      columns = GridCells.Adaptive(minColumnSize = 160.dp),
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      quickAction("Connect Storage Channel", "Link a private Telegram channel", ColorPalette.NeonCyan) {
        onNavigateTo(NavDestination.SourceDetail)
      }
      quickAction("Upload File", "Store an original file", ColorPalette.NeonMagenta) {
        /* upload */
      }
      quickAction("Browse Library", "View indexed files", ColorPalette.NeonAmber) {
        onNavigateTo(NavDestination.Library)
      }
      quickAction("Search", "Search indexed items", ColorPalette.NeonRed) {
        onNavigateTo(NavDestination.Search)
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    NeonSection(
      title = "Recent Transfers",
      subtitle = "No recent uploads or downloads.",
    )

    NeonEmptyState(
      icon = androidx.compose.material.icons.Icons.Default.CloudQueue,
      title = "No transfers yet",
      subtitle = "Upload a file to get started.",
    )

    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun statCard(
  title: String,
  value: String,
  subtitle: String,
  accent: Color,
) {
  NeonCard(modifier = Modifier.width(140.dp)) {
    Column(modifier = Modifier.padding(16.dp)) {
      Box(
        modifier = Modifier
          .size(32.dp)
          .background(accent.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)),
          contentAlignment = Alignment.Center,
      ) {
        Box(modifier = Modifier.size(4.dp).background(accent, shape = RoundedCornerShape(2.dp)))
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.displaySmall,
        color = ColorPalette.TextPrimary,
        fontWeight = androidx.compose.ui.text.FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = ColorPalette.TextSecondary,
        fontWeight = androidx.compose.ui.text.FontWeight.Medium,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = ColorPalette.TextMuted,
      )
    }
  }
}

@Composable
private fun quickAction(
  title: String,
  subtitle: String,
  accent: Color,
  onClick: () -> Unit,
) {
  NeonCard(
    modifier = Modifier.fillMaxWidth(),
    onClick = onClick,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .background(accent.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)),
          contentAlignment = Alignment.Center,
      ) {
        Box(modifier = Modifier.size(4.dp).background(accent, shape = RoundedCornerShape(2.dp)))
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = ColorPalette.TextPrimary,
        fontWeight = androidx.compose.ui.text.FontWeight.Medium,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = ColorPalette.TextSecondary,
      )
    }
  }
}
