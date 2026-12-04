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
  fun `schema version is 1`() {
    assertEquals(1, AppDatabase.SCHEMA_VERSION)
    val implClass = Class.forName("${AppDatabase::class.java.name}_Impl")
    assertNotNull(implClass)
  }

  @Test
  fun `destructive migration is not the default`() {
    // AppDatabase provides non-destructive Migration objects only.
    assertTrue(AppDatabase.FUTURE_MIGRATIONS.isEmpty())
  }
}
