package app.cloudvault.android.app

import androidx.test.platform.app.InstrumentationRegistry
import app.cloudvault.android.core.database.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Verifies the packaged SQLCipher JNI library is available to Room at runtime. */
class SqlCipherDatabaseSmokeTest {

  @Test
  fun roomCanOpenEncryptedDatabaseAndExecuteQuery() {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    val database = AppDatabase.getInstance(context)

    database.openHelper.writableDatabase.query("SELECT 1").use { cursor ->
      assertTrue("SQLCipher query should return a row", cursor.moveToFirst())
      assertEquals(1, cursor.getInt(0))
    }
  }
}
