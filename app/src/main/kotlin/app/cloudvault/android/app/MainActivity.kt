package app.cloudvault.android.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import app.cloudvault.android.app.navigation.AppNavigator
import app.cloudvault.android.app.ui.screen.AppLockGate
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import app.cloudvault.android.core.designsystem.theme.VaultColors
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      // The vault is a dark-first product surface.
      CloudVaultTheme(darkTheme = true) {
        Surface(
          modifier = Modifier.fillMaxSize().background(VaultColors.Canvas),
          color = VaultColors.Canvas,
        ) {
          AppLockGate(content = { AppNavigator() })
        }
      }
    }
  }
}
