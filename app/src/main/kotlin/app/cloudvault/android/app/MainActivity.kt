package app.cloudvault.android.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.cloudvault.android.app.navigation.AppNavigator
import app.cloudvault.android.app.ui.screen.AppLockGate
import app.cloudvault.android.app.ui.screen.CrashReport
import app.cloudvault.android.app.ui.screen.CrashScreen
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import app.cloudvault.android.core.designsystem.theme.VaultColors
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single activity host.
 *
 * Crash strategy: Compose forbids try/catch around composable invocations, so a
 * failure inside the first composition cannot be swallowed at the call site.
 * Instead [CrashHandler] records the throwable from the process-wide handler and
 * the *next* launch renders it through [CrashScreen]. That converts a silent
 * process death into a readable, copyable report.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Read the report before clearing it: this is the only channel a sideloaded
    // build has for explaining why it died last time.
    val previousCrash = CrashHandler.lastCrash(this)
    CrashHandler.clear(this)

    setContent {
      // The vault is a dark-first product surface.
      CloudVaultTheme(darkTheme = true) {
        Surface(
          modifier = Modifier.fillMaxSize().background(VaultColors.Canvas),
          color = VaultColors.Canvas,
        ) {
          VaultRoot(previousCrash = previousCrash)
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    // Reaching a resumed activity means startup succeeded, so the retry latch
    // for crash recovery can be released.
    CrashHandler.markHealthy(this)
  }
}

@Composable
private fun VaultRoot(previousCrash: CrashReport?) {
  var dismissedPrevious by remember { mutableStateOf(false) }
  val report = previousCrash.takeIf { !dismissedPrevious }

  if (report != null) {
    CrashScreen(
      report = report,
      onRestart = { dismissedPrevious = true },
    )
    return
  }

  AppLockGate(content = { AppNavigator() })
}