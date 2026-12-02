package app.cloudvault.android.core.common

/**
 * Injectable clock so tests can control time without blocking on real delays.
 */
interface Clock {
  val now: Long
  val uptime: Long
}

class SystemClock : Clock {
  override val now: Long get() = System.currentTimeMillis()
  override val uptime: Long get() = System.currentTimeMillis()
}
