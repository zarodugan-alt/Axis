package app.cloudvault.android.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Named dispatcher providers so IO-bound work never runs on composition or
 * the main thread, and is easy to replace in tests.
 */
object AppDispatchers {
  /** For Room, file I/O, SAF, streaming, and TDLib request mapping. */
  val io: CoroutineDispatcher = Dispatchers.IO
  /** For Compose UI state emission. */
  val main: CoroutineDispatcher = Dispatchers.Main
  /**
   * Offloads a block to IO and returns. Use at repository boundaries, never
   * inside composables.
   */
  suspend fun <T> withIO(block: suspend () -> T): T = withContext(io) { block() }
}
