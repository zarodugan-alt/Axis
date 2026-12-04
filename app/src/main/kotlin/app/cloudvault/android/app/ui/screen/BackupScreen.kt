package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import app.cloudvault.android.core.designsystem.component.ArrowBackIcon
import app.cloudvault.android.core.designsystem.component.NeonButton
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonSection
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("Export / Restore") },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
      navigationIcon = {
        NeonIconButton(
          onClick = { onNavigateTo(NavDestination.Settings) },
          icon = ArrowBackIcon,
          contentDescription = "Back",
        )
      },
    )

    NeonSection(
      title = "Export / Restore Index",
      subtitle = "Export organizational metadata (folders, tags, item listings). Sessions, credentials, and keys are never exported.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "Export Index",
          style = MaterialTheme.typography.titleMedium,
          color = ColorPalette.TextPrimary,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Creates a versioned JSON snapshot of your organizational structure — folders, tags, file listings, and availability. No secrets, sessions, or API credentials are included.",
          style = MaterialTheme.typography.bodyMedium,
          color = ColorPalette.TextSecondary,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NeonButton(
            onClick = { /* export via ViewModel */ },
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = "Export to File",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonCyan,
          )
          NeonButton(
            onClick = { /* choose SAF */ },
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = "Choose Location",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonMagenta,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "Restore Index",
          style = MaterialTheme.typography.titleMedium,
          color = ColorPalette.TextPrimary,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Import a previously exported index to restore folders, tags, and item listings on this device.",
          style = MaterialTheme.typography.bodyMedium,
          color = ColorPalette.TextSecondary,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          NeonButton(
            onClick = { /* import via ViewModel */ },
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = "Import from File",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonCyan,
          )
          NeonButton(
            onClick = { /* choose SAF */ },
            modifier = Modifier.weight(1f),
            label = {
              Text(
                text = "Choose Location",
                style = MaterialTheme.typography.labelLarge,
              )
            },
            accent = ColorPalette.NeonMagenta,
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "Restore merges organizational metadata only. It does not download files or access Telegram.",
          style = MaterialTheme.typography.bodySmall,
          color = ColorPalette.TextMuted,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    NeonSection(
      title = "What Is / Isn't Exported",
      subtitle = "CloudVault never exports Telegram sessions, API credentials, encryption keys, or file contents.",
    )

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      exportRow("✓ Exported", "Folder structure and names", ColorPalette.NeonCyan)
      exportRow("✓ Exported", "Tag names and colors", ColorPalette.NeonCyan)
      exportRow("✓ Exported", "File listings (names, sizes, captions)", ColorPalette.NeonCyan)
      exportRow("✓ Exported", "Availability status per item", ColorPalette.NeonCyan)
      exportRow("✗ Never", "Telegram API ID / hash", ColorPalette.NeonRed)
      exportRow("✗ Never", "Login session or auth data", ColorPalette.NeonRed)
      exportRow("✗ Never", "Encryption keys", ColorPalette.NeonRed)
      exportRow("✗ Never", "Phone number, codes, 2FA password", ColorPalette.NeonRed)
      exportRow("✗ Never", "File contents or media", ColorPalette.NeonRed)
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun exportRow(status: String, item: String, color: Color) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = status,
      style = MaterialTheme.typography.bodySmall,
      color = color,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.width(70.dp),
    )
    Text(
      text = item,
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextPrimary,
      modifier = Modifier.weight(1f),
    )
  }
}
