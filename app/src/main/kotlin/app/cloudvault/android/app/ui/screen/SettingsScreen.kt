package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.ArrowBackIcon
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonFilledButton
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonSection
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  onNavigateTo: (NavDestination) -> Unit,
  onLogout: () -> Unit = {},
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("Settings") },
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
      title = "Account",
      subtitle = "Telegram credentials and session.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        settingsRow(
          icon = Icons.Default.Api,
          title = "API Credentials",
          subtitle = "Manage Telegram API ID and hash",
          accent = ColorPalette.NeonCyan,
          onClick = { onNavigateTo(NavDestination.Credentials) },
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = ColorPalette.GridLine,
        )
        settingsRow(
          icon = Icons.AutoMirrored.Filled.Login,
          title = "Authorization",
          subtitle = "Log in to Telegram and manage session",
          accent = ColorPalette.NeonMagenta,
          onClick = { onNavigateTo(NavDestination.Authorization) },
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    NeonSection(
      title = "Security",
      subtitle = "App lock and encryption.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        settingsRow(
          icon = Icons.Default.Fingerprint,
          title = "App Lock",
          subtitle = "Biometric lock and auto-lock timeout",
          accent = ColorPalette.NeonAmber,
          onClick = { onNavigateTo(NavDestination.Security) },
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = ColorPalette.GridLine,
        )
        settingsRow(
          icon = Icons.Default.VpnKey,
          title = "Encryption",
          subtitle = "Android Keystore, AES-256-GCM, fresh IVs",
          accent = ColorPalette.NeonCyan,
          onClick = { onNavigateTo(NavDestination.Security) },
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    NeonSection(
      title = "Data",
      subtitle = "Export, restore, and erase local data.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        settingsRow(
          icon = Icons.Default.UploadFile,
          title = "Export / Restore",
          subtitle = "Export or restore organizational index",
          accent = ColorPalette.NeonMagenta,
          onClick = { onNavigateTo(NavDestination.Backup) },
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = ColorPalette.GridLine,
        )
        settingsRow(
          icon = Icons.Default.Delete,
          title = "Erase Local Data",
          subtitle = "Clear all local databases and cached files",
          accent = ColorPalette.NeonRed,
          onClick = { /* erase data via ViewModel */ },
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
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

    Spacer(modifier = Modifier.height(8.dp))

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

@Composable
private fun settingsRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accent: Color,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(32.dp)
        .background(accent.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(18.dp),
      )
    }
    Spacer(modifier = Modifier.width(16.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = ColorPalette.TextPrimary,
        fontWeight = FontWeight.Medium,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = ColorPalette.TextSecondary,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
      contentDescription = null,
      tint = ColorPalette.TextMuted,
      modifier = Modifier.size(20.dp),
    )
  }
}
