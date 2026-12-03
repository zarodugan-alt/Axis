package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.*
import app.cloudvault.android.core.designsystem.theme.ColorPalette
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
    // Neon glow behind logo
    NeonGlow(
      modifier = Modifier.size(120.dp),
      color = ColorPalette.Glow,
      size = 120.dp,
    )

    Box(
      modifier = Modifier
        .size(64.dp)
        .background(
          ColorPalette.NeonCyan,
          shape = RoundedCornerShape(16.dp),
        ),
        contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = androidx.compose.material.icons.Icons.Default.Cloud,
        contentDescription = null,
        tint = Color.Black,
        modifier = Modifier.size(32.dp),
      )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
      text = "CloudVault",
      style = MaterialTheme.typography.displayLarge,
      color = ColorPalette.TextPrimary,
      fontWeight = androidx.compose.ui.text.FontWeight.Bold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "Personal cloud storage backed by Telegram channels",
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
      textAlign = androidx.compose.ui.text.TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(40.dp))

    val hasCredentials = false // replaced by ViewModel observation

    if (hasCredentials) {
      NeonFilledButton(
        onClick = { onNavigateTo(NavDestination.Authorization) },
        modifier = Modifier.width(200.dp),
        label = {
          Text(
            text = "Restore Session",
            style = MaterialTheme.typography.labelLarge,
          )
        },
        accent = ColorPalette.NeonCyan,
      )
    } else {
      NeonFilledButton(
        onClick = { onNavigateTo(NavDestination.CredentialSetup) },
        modifier = Modifier.width(200.dp),
        label = {
          Text(
            text = "Set Up API Credentials",
            style = MaterialTheme.typography.labelLarge,
          )
        },
        accent = ColorPalette.NeonCyan,
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    NeonButton(
      onClick = { /* about */ },
      modifier = Modifier.width(200.dp),
      label = {
        Text(
          text = "About CloudVault",
          style = MaterialTheme.typography.labelMedium,
        )
      },
      accent = ColorPalette.TextMuted,
    )
  }
}
