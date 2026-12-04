package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonEmptyState
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonSection
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  onNavigateTo: (NavDestination) -> Unit,
  @Suppress("UNUSED_PARAMETER") onLogout: () -> Unit = {},
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("CloudVault") },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
      actions = {
        NeonIconButton(
          onClick = { onNavigateTo(NavDestination.Settings) },
          icon = Icons.Default.Settings,
          contentDescription = "Settings",
        )
      },
    )

    Text(
      text = "Welcome back",
      style = MaterialTheme.typography.titleLarge,
      color = ColorPalette.TextPrimary,
      fontWeight = FontWeight.Bold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "Your personal cloud storage backed by Telegram channels",
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
    )

    Spacer(modifier = Modifier.height(16.dp))

    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item { statCard("Storage Channels", "0", "Channels connected", ColorPalette.NeonCyan) }
      item { statCard("Indexed Items", "0", "Files indexed", ColorPalette.NeonMagenta) }
      item { statCard("Storage Used", "0 B", "Original bytes stored", ColorPalette.NeonAmber) }
      item { statCard("Transfers", "0", "Uploads/downloads", ColorPalette.NeonRed) }
    }

    Spacer(modifier = Modifier.height(24.dp))

    NeonSection(
      title = "Quick Actions",
      subtitle = "Start storing files in your Telegram-backed cloud.",
    )

    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 160.dp),
      modifier = Modifier.fillMaxWidth().height(220.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        quickAction("Connect Storage Channel", "Link a private Telegram channel", ColorPalette.NeonCyan) {
          onNavigateTo(NavDestination.SourceDetail())
        }
      }
      item {
        quickAction("Upload File", "Store an original file", ColorPalette.NeonMagenta) {
          onNavigateTo(NavDestination.Transfers)
        }
      }
      item {
        quickAction("Browse Library", "View indexed files", ColorPalette.NeonAmber) {
          onNavigateTo(NavDestination.Library)
        }
      }
      item {
        quickAction("Search", "Search indexed items", ColorPalette.NeonRed) {
          onNavigateTo(NavDestination.Search)
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    NeonSection(
      title = "Recent Transfers",
      subtitle = "No recent uploads or downloads.",
    )

    NeonEmptyState(
      icon = Icons.Default.CloudQueue,
      title = "No transfers yet",
      subtitle = "Upload a file to get started.",
      modifier = Modifier.weight(1f),
    )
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
        style = MaterialTheme.typography.displayMedium,
        color = ColorPalette.TextPrimary,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = ColorPalette.TextSecondary,
        fontWeight = FontWeight.Medium,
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
        fontWeight = FontWeight.Medium,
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
