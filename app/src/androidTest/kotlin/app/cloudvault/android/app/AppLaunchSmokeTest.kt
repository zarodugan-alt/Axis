package app.cloudvault.android.app

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Exercises the real launcher Activity and Hilt application graph on-device. */
class AppLaunchSmokeTest {

  @Test
  fun launcherActivityOpensAndRemainsResumed() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      scenario.onActivity { activity ->
        assertEquals(Lifecycle.State.RESUMED, activity.lifecycle.currentState)
        assertFalse("Launcher Activity must not finish on startup", activity.isFinishing)
      }
    }
  }
}
