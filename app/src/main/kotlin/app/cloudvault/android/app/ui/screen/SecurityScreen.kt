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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.cloudvault.android.app.navigation.NavDestination
import app.cloudvault.android.core.designsystem.component.ArrowBackIcon
import app.cloudvault.android.core.designsystem.component.NeonCard
import app.cloudvault.android.core.designsystem.component.NeonIconButton
import app.cloudvault.android.core.designsystem.component.NeonSection
import app.cloudvault.android.core.designsystem.theme.ColorPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityScreen(
  onNavigateTo: (NavDestination) -> Unit,
) {
  var biometricEnabled by remember { mutableStateOf(false) }
  val lockTimeout by remember { mutableStateOf("Immediate") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TopAppBar(
      title = { Text("App Lock") },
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
      title = "Biometric Lock",
      subtitle = "Lock CloudVault with fingerprint or face authentication. Credentials and keys are never exposed without unlock.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Enable App Lock",
            style = MaterialTheme.typography.bodyMedium,
            color = ColorPalette.TextPrimary,
            modifier = Modifier.weight(1f),
          )
          Switch(
            checked = biometricEnabled,
            onCheckedChange = { biometricEnabled = it },
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.Black,
              checkedTrackColor = ColorPalette.NeonCyan,
              uncheckedThumbColor = Color.White,
              uncheckedTrackColor = ColorPalette.TextMuted,
            ),
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "When enabled, CloudVault requires biometric authentication on app launch and when returning from background.",
          style = MaterialTheme.typography.bodySmall,
          color = ColorPalette.TextSecondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    NeonSection(
      title = "Auto-Lock Timeout",
      subtitle = "Lock the app after the app has been in the background for this duration.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Auto-lock after",
            style = MaterialTheme.typography.bodyMedium,
            color = ColorPalette.TextPrimary,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = lockTimeout,
            style = MaterialTheme.typography.bodyMedium,
            color = ColorPalette.NeonCyan,
            fontWeight = FontWeight.Bold,
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "Choose when CloudVault automatically locks and requires re-authentication.",
          style = MaterialTheme.typography.bodySmall,
          color = ColorPalette.TextSecondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    NeonSection(
      title = "Security Status",
      subtitle = "Android Keystore keys are non-exportable. Credentials are encrypted with AES-256-GCM and fresh IVs.",
    )

    NeonCard(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(12.dp)
              .background(ColorPalette.NeonCyan, shape = RoundedCornerShape(6.dp)),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "Encryption Ready",
            style = MaterialTheme.typography.bodyMedium,
            color = ColorPalette.TextPrimary,
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          securityRow("Android Keystore", "Non-exportable key, hardware-backed", true)
          securityRow("AES-256-GCM", "Authenticated encryption with fresh IV per write", true)
          securityRow("Credential Storage", "Encrypted ciphertext in DataStore, no plaintext", true)
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun securityRow(title: String, detail: String, ok: Boolean) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .background(
          if (ok) ColorPalette.NeonCyan else ColorPalette.NeonRed,
          shape = RoundedCornerShape(4.dp),
        ),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall,
        color = ColorPalette.TextPrimary,
        fontWeight = FontWeight.Medium,
      )
      Text(
        text = detail,
        style = MaterialTheme.typography.bodySmall,
        color = ColorPalette.TextSecondary,
      )
    }
  }
}
