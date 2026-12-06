package app.cloudvault.android.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

/** Exercises the real launcher Activity and Hilt application graph on-device. */
class AppLaunchSmokeTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun launcherActivityOpensAndRendersBootstrapScreen() {
    composeRule.onNodeWithText("CloudVault").assertIsDisplayed()
  }
}
