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
fun SettingsScreen(
  onNavigateTo: (NavDestination) -> Unit,
  onLogout: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("Settings") },
      colors = TopAppBarDefaults.smallTopAppBarColors(
        containerColor = ColorPalette.Charcoal,
      ),
    )

    NeonSection(
      title = "Account",
      subtitle = "Telegram credentials and session.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        settingsRow(
          icon = androidx.compose.material.icons.Icons.Default.Api,
          title = "API Credentials",
          subtitle = "Manage Telegram API ID and hash",
          accent = ColorPalette.NeonCyan,
          onClick = { onNavigateTo(NavDestination.Credentials) },
        )
        Divider()
        settingsRow(
          icon = androidx.compose.material.icons.Icons.Default.Login,
          title = "Authorization",
          subtitle = "Log in to Telegram and manage session",
          accent = ColorPalette.NeonMagenta,
          onClick = { onNavigateTo(NavDestination.Authorization) },
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    NeonSection(
      title = "Security",
      subtitle = "App lock and encryption.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        settingsRow(
          icon = androidx.compose.material.icons.Icons.Default.Fingerprint,
          title = "App Lock",
          subtitle = "Biometric lock and auto-lock timeout",
          accent = ColorPalette.NeonAmber,
          onClick = { onNavigateTo(NavDestination.Security) },
        )
        Divider()
        settingsRow(
          icon = androidx.compose.material.icons.Icons.Default.VpnKey,
          title = "Encryption",
          subtitle = "Android Keystore, AES-256-GCM, fresh IVs",
          accent = ColorPalette.NeonCyan,
          onClick = { onNavigateTo(NavDestination.Security) },
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    NeonSection(
      title = "Data",
      subtitle = "Export, restore, and erase local data.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        settingsRow(
          icon = androidx.compose.material.icons.Icons.Default.UploadFile,
          title = "Export / Restore",
          subtitle = "Export or restore organizational index",
          accent = ColorPalette.NeonMagenta,
          onClick = { onNavigateTo(NavDestination.Backup) },
        )
        Divider()
        settingsRow(
          icon = androidx.compose.material.icons.Icons.Default.Delete,
          title = "Erase Local Data",
          subtitle = "Clear all local databases and cached files",
          accent = ColorPalette.NeonRed,
          onClick = { /* erase data via ViewModel */ },
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
          Text(
            text = "Version 1.0",
            style = MaterialTheme.typography.bodyMedium,
            color = ColorPalette.TextSecondary,
          )
          Spacer(modifier = Modifier.weight(1f))
          Text(
            text = "CloudVault — Telegram-backed storage",
            style = MaterialTheme.typography.bodySmall,
            color = ColorPalette.TextMuted,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    NeonFilledButton(
      onClick = { onLogout() },
      modifier = Modifier.fillMaxWidth(),
      label = {
        Text(
          text = "Log Out",
          style = MaterialTheme.typography.labelLarge,
        )
      },
      accent = ColorPalette.NeonRed,
    )
  }
}

private fun settingsRow(
  icon: androidx.compose.material3.Icon,
  title: String,
  subtitle: String,
  accent: Color,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    onClick = onClick,
    clickable = true,
  ) {
    Box(
      modifier = Modifier
        .size(32.dp)
        .background(accent.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
      icon
    }
    Spacer(modifier = Modifier.width(16.dp))
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = ColorPalette.TextPrimary,
        fontWeight = androidx.compose.ui.text.FontWeight.Medium,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = ColorPalette.TextSecondary,
      )
    }
    Spacer(modifier = Modifier.weight(1f))
    Icon(
      imageVector = androidx.compose.material.icons.Icons.Default.ArrowForward,
      contentDescription = null,
      tint = ColorPalette.TextMuted,
      modifier = Modifier.size(20.dp),
    )
  }
}
