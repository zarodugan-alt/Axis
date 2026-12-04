package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonEmptyState
import app.cloudvault.android.core.designsystem.component.NeonFilledButton
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceListScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  val sources = remember { emptyList<SourceItem>() }

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("Storage Channels") },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
    )

    Text(
      text = "Private Telegram channels used for storage",
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
    )

    Spacer(modifier = Modifier.height(16.dp))

    if (sources.isEmpty()) {
      NeonEmptyState(
        icon = Icons.Default.CloudOff,
        title = "No storage channels",
        subtitle = "Connect a private Telegram channel to start storing files.",
        modifier = Modifier.weight(1f),
        action = {
          NeonFilledButton(
            onClick = { onNavigateTo(NavDestination.SourceDetail()) },
            label = {
              Text(
                text = "Connect Channel",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonCyan,
          )
        },
      )
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(sources) { source ->
          sourceRow(
            name = source.name,
            itemCount = source.itemCount,
            status = source.status,
            onClick = { onNavigateTo(NavDestination.SourceDetail()) },
          )
        }
      }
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
      verticalAlignment = Alignment.CenterVertically,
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
          fontWeight = FontWeight.Medium,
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
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
