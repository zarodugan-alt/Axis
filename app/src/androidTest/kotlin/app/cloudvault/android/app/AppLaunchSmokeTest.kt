package app.cloudvault.android.app

import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

/** Starts the production launcher Activity, Hilt graph, navigation, and first Compose screen. */
class AppLaunchSmokeTest {

  @Test
  fun launcherActivityStartsAndRendersContentView() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      InstrumentationRegistry.getInstrumentation().waitForIdleSync()
      scenario.onActivity { activity ->
        assertEquals(Lifecycle.State.RESUMED, activity.lifecycle.currentState)
        assertFalse("Launcher Activity must not finish on startup", activity.isFinishing)
        assertNotNull(activity.findViewById<View>(android.R.id.content))
      }
    }
  }
}
