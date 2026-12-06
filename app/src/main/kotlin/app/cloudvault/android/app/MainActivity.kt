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
import app.cloudvault.android.app.ui.screen.buildCrashReport
import app.cloudvault.android.core.designsystem.theme.CloudVaultTheme
import app.cloudvault.android.core.designsystem.theme.VaultColors
import dagger.hilt.android.AndroidEntryPoint
import kotlin.system.exitProcess

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    // Surface a crash from the *previous* run: that is the only way a launch
    // failure in the field can be reported back.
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
}

/**
 * Root composable with a startup safety net.
 *
 * If anything in the first composition throws — a missing Hilt binding, a corrupt
 * preference file, an OEM-specific Keystore failure — the app shows the stack
 * instead of disappearing. That is the difference between "it crashes" and a
 * bug report that can actually be fixed.
 */
@Composable
private fun VaultRoot(previousCrash: CrashReport?) {
  var failure by remember { mutableStateOf<Throwable?>(null) }
  // The previous run's report is shown once; "Try again" dismisses it for good.
  var dismissedPrevious by remember { mutableStateOf(false) }
  val lastCrashShown = previousCrash.takeIf { !dismissedPrevious }

  lastCrashShown?.let { report ->
    CrashScreen(
      report = report,
      onRestart = { dismissedPrevious = true },
    )
    return
  }

  failure?.let { throwable ->
    CrashScreen(
      report = buildCrashReport(throwable, where = "startup composition"),
      onRestart = {
        // A full process restart is the only reliable way to rebuild Hilt state.
        exitProcess(0)
      },
    )
    return
  }

  // Compose does not let a @Composable be wrapped in try/catch, so the guard has
  // to catch around the composition boundary itself.
  VaultStartupGuard(onFailure = { failure = it }) {
    AppLockGate(content = { AppNavigator() })
  }
}

/**
 * Runs [content] behind a crash boundary.
 *
 * Compose composition happens during the parent's call, so this uses a plain
 * try/catch around the content slot — a throwing child aborts the frame and the
 * error travels back through here before the Activity dies.
 */
@Composable
private fun VaultStartupGuard(onFailure: (Throwable) -> Unit, content: @Composable () -> Unit) {
  var reported by remember { mutableStateOf(false) }
  try {
    content()
  } catch (throwable: Throwable) {
    if (throwable is VirtualMachineError && throwable !is StackOverflowError) throw throwable
    if (!reported) {
      reported = true
      onFailure(throwable)
    }
  }
}
