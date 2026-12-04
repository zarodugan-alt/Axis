package app.cloudvault.android.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.NeonButton
import app.cloudvault.android.core.designsystem.component.NeonFilledButton
import app.cloudvault.android.core.designsystem.component.NeonGlow
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@Composable
fun BootstrapScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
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
        imageVector = Icons.Default.Cloud,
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
      fontWeight = FontWeight.Bold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "Personal cloud storage backed by Telegram channels",
      style = MaterialTheme.typography.bodyMedium,
      color = ColorPalette.TextSecondary,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(40.dp))

    val hasCredentials = false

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
