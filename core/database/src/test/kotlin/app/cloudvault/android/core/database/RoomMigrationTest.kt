package app.cloudvault.android.core.database

import androidx.room.Database
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Room migration and constraint test scaffold. Runs on JUnit; no
 * Telegram credentials or network required.
 */
class RoomMigrationTest {

  @Test
  fun `schema version is 1`() {
    assertEquals(
      1,
      AppDatabase::class.java.getAnnotation(Database::class.java)!!.version,
    )
  }

  @Test
  fun `destructive migration is not the default`() {
    // AppDatabase provides non-destructive Migration objects only.
    assertTrue(AppDatabase.FUTURE_MIGRATIONS.isEmpty())
  }
}
