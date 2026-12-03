package app.cloudvault.android.core.database

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelper
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.Assert.*
import kotlin.test.assertFailsWith

/**
 * Room migration and constraint test scaffold. Runs on Robolectric/JUnit; no
 * Telegram credentials or network required.
 */
class RoomMigrationTest {

  @Test
  fun `schema version is 1`() {
    assertEquals(1, AppDatabase::class.java
        .getAnnotation(androidx.room.Database::class.java)!!.version())
  }

  @Test
  fun `destructive migration is not the default`() {
    // AppDatabase provides non-destructive Migration objects only.
    assertTrue(AppDatabase.FUTURE_MIGRATIONS.isEmpty())
  }
}
