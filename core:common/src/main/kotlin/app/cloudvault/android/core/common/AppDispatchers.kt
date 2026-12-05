package app.cloudvault.android.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

object AppDispatchers {
  val io: CoroutineDispatcher = Dispatchers.IO
  val main: CoroutineDispatcher = Dispatchers.Main.immediate
  val default: CoroutineDispatcher = Dispatchers.Default
}
