package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.ArrowBackIcon
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonChip
import app.cloudvault.android.core.designsystem.component.NeonDivider
import app.cloudvault.android.core.designsystem.component.NeonFilledButton
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonSection
import app.cloudvault.android.core.designsystem.component.NeonTextField
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceDetailScreen(
  sourceId: String,
  onNavigateTo: (NavDestination) -> Unit,
) {
  val isCreate = sourceId.isBlank()
  var channelInput by remember { mutableStateOf("") }
  var isPublicType by remember { mutableStateOf(true) }

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text(if (isCreate) "Create Storage Channel" else "Connect Channel") },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
      navigationIcon = {
        NeonIconButton(
          onClick = { onNavigateTo(NavDestination.Home) },
          icon = ArrowBackIcon,
          contentDescription = "Back",
        )
      },
    )

    NeonSection(
      title = if (isCreate) "Private Storage Channel" else "Connect Existing Channel",
      subtitle = if (isCreate) {
        "Creates a private Telegram channel owned by CloudVault. Writable uploads only."
      } else {
        "Connect a public or private channel already accessible to your account. Read-only."
      },
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = if (isCreate) "Channel Name" else "Channel Identifier",
          style = MaterialTheme.typography.labelMedium,
          color = ColorPalette.TextSecondary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        NeonTextField(
          value = channelInput,
          onValueChange = { channelInput = it },
          label = if (isCreate) "e.g. My Private Vault" else "e.g. @username or https://t.me/+invite",
          placeholder = if (isCreate) "Enter channel name" else "Paste channel link or username",
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (!isCreate) {
          Text(
            text = "Channel Type",
            style = MaterialTheme.typography.labelMedium,
            color = ColorPalette.TextSecondary,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            NeonChip(
              label = "Public",
              selected = isPublicType,
              accent = ColorPalette.NeonCyan,
              onClick = { isPublicType = true },
              modifier = Modifier.weight(1f),
            )
            NeonChip(
              label = "Private (Invite Link)",
              selected = !isPublicType,
              accent = ColorPalette.NeonMagenta,
              onClick = { isPublicType = false },
              modifier = Modifier.weight(1f),
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
        }

        NeonFilledButton(
          onClick = { /* handled by ViewModel */ },
          enabled = channelInput.isNotBlank(),
          modifier = Modifier.fillMaxWidth(),
          label = {
            Text(
              text = if (isCreate) "Create Channel" else "Connect Channel",
              style = MaterialTheme.typography.labelLarge,
            )
          },
          accent = ColorPalette.NeonCyan,
        )
      }
    }

    NeonDivider(modifier = Modifier.fillMaxWidth())

    NeonSection(
      title = "How It Works",
      subtitle = "Private channels are CloudVault-owned storage. External channels are read-only indexes.",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        NeonChip(
          label = "Writable",
          selected = true,
          accent = ColorPalette.NeonCyan,
          modifier = Modifier.weight(1f),
        )
        NeonChip(
          label = "Read-Only",
          selected = false,
          accent = ColorPalette.TextMuted,
          modifier = Modifier.weight(1f),
        )
        NeonChip(
          label = "Encrypted Metadata",
          selected = true,
          accent = ColorPalette.NeonMagenta,
          modifier = Modifier.weight(1f),
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}
