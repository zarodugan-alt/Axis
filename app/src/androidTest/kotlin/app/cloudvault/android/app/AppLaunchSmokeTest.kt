package app.cloudvault.android.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

/** Starts the production launcher Activity, Hilt graph, navigation, and first Compose screen. */
class AppLaunchSmokeTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun launcherActivityRendersBootstrapScreen() {
    composeRule.onNodeWithText("CloudVault").assertIsDisplayed()
  }
}
