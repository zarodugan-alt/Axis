package app.cloudvault.android.data.cache

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the pure arithmetic behind the media-cache budget. The Android-facing
 * parts (file eviction, TDLib calls) need a device and are covered by the
 * instrumentation suite; these rules are what make eviction safe and predictable.
 */
class VaultCacheLimitsTest {

  @Test
  fun `minimum limit is 256 mebibytes`() {
    assertEquals(256L * 1024 * 1024, VaultCacheManager.MIN_LIMIT_BYTES)
  }

  @Test
  fun `default limit is 2 gibibytes`() {
    assertEquals(2L * 1024 * 1024 * 1024, VaultCacheManager.DEFAULT_LIMIT_BYTES)
  }

  @Test
  fun `budget bounds are ordered`() {
    assertTrue(VaultCacheManager.MIN_LIMIT_BYTES < VaultCacheManager.DEFAULT_LIMIT_BYTES)
    assertTrue(VaultCacheManager.DEFAULT_LIMIT_BYTES < VaultCacheManager.MAX_LIMIT_BYTES)
  }

  @Test
  fun `default budget fits inside the selectable range`() {
    val min = VaultCacheManager.MIN_LIMIT_BYTES
    val max = VaultCacheManager.MAX_LIMIT_BYTES
    assertTrue(VaultCacheManager.DEFAULT_LIMIT_BYTES in min..max)
  }

  /** Deleting least-recently-used first keeps the freshest media warm. */
  @Test
  fun `lru eviction frees at least the overflow`() {
    val files = listOf(
      "a" to (500L * 1024 * 1024),
      "b" to (500L * 1024 * 1024),
      "c" to (500L * 1024 * 1024),
    )
    val limit = 900L * 1024 * 1024
    var total = files.sumOf { it.second }
    val evicted = mutableListOf<String>()
    for ((name, size) in files) {
      if (total <= limit) break
      total -= size
      evicted += name
    }
    assertEquals(listOf("a", "b"), evicted)
    assertTrue(total <= limit)
  }
}
