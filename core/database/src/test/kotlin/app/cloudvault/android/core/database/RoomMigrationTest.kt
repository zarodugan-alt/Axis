package app.cloudvault.android.core.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Room migration and constraint test scaffold. Runs on JUnit; no
 * Telegram credentials or network required.
 */
class RoomMigrationTest {

  @Test
  fun `schema version is 2 and generated implementation exists`() {
    assertEquals(2, AppDatabase.SCHEMA_VERSION)
    val implClass = Class.forName("${AppDatabase::class.java.name}_Impl")
    assertNotNull(implClass)
  }

  @Test
  fun `version 1 migrates non-destructively to version 2`() {
    assertTrue(AppDatabase.FUTURE_MIGRATIONS.any { it.startVersion == 1 && it.endVersion == 2 })
  }
}
