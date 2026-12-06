package app.cloudvault.android.app

import android.content.Context
import android.os.Build
import android.util.Log
import app.cloudvault.android.app.ui.screen.CrashReport
import app.cloudvault.android.app.ui.screen.buildCrashReport
import org.json.JSONObject
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Last-resort crash capture.
 *
 * The previous handler is always preserved and called, so the process still dies
 * normally for anything the user is meant to fix by updating the app. What this
 * adds is a durable record: the *next* launch can render the stack the app died
 * with, which is the only feedback channel available for a sideloaded APK.
 */
object CrashHandler {

  private const val TAG = "CloudVaultCrash"
  private const val FILE_NAME = "last_crash.json"

  /** Marks a launch that has already attempted crash recovery, to stop loops. */
  private const val RECOVERY_ATTEMPTED = "crash_recovery_attempted"

  @Volatile private var installed = false

  fun install(context: Context) {
    if (installed) return
    installed = true
    val appContext = context.applicationContext
    val previous = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
      runCatching { persist(appContext, thread.name, throwable) }
      Log.e(TAG, "Uncaught exception on ${thread.name}", throwable)
      previous?.uncaughtException(thread, throwable)
    }
  }

  private fun persist(context: Context, threadName: String, throwable: Throwable) {
    val report = buildCrashReport(throwable, where = "thread $threadName")
    val json = JSONObject().apply {
      put("where", report.where)
      put("summary", report.summary)
      put("stack", report.stack)
      put("device", report.device)
      put("timestamp", System.currentTimeMillis())
    }
    File(context.filesDir, FILE_NAME).writeText(json.toString())
  }

  /** Returns the last recorded crash, if any, without consuming it. */
  fun lastCrash(context: Context): CrashReport? = runCatching {
    val file = File(context.filesDir, FILE_NAME)
    if (!file.exists()) return@runCatching null
    val json = JSONObject(file.readText())
    CrashReport(
      where = json.optString("where"),
      summary = json.optString("summary"),
      stack = json.optString("stack"),
      device = json.optString("device"),
    )
  }.getOrNull()

  fun clear(context: Context) {
    runCatching { File(context.filesDir, FILE_NAME).delete() }
  }

  /**
   * True when this launch is already a retry after a crash. The second failure is
   * treated as a hard startup error rather than attempting recovery again.
   */
  fun consumeRecoveryAttempt(context: Context): Boolean {
    val prefs = context.getSharedPreferences("crash_recovery", Context.MODE_PRIVATE)
    val alreadyTried = prefs.getBoolean(RECOVERY_ATTEMPTED, false)
    prefs.edit().putBoolean(RECOVERY_ATTEMPTED, true).apply()
    return alreadyTried
  }

  /** Called once the app has reached a healthy screen, clearing the retry latch. */
  fun markHealthy(context: Context) {
    val prefs = context.getSharedPreferences("crash_recovery", Context.MODE_PRIVATE)
    prefs.edit().putBoolean(RECOVERY_ATTEMPTED, false).apply()
  }

  fun deviceFingerprint(): String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) " +
    "${Build.MANUFACTURER} ${Build.MODEL} ${Build.SUPPORTED_ABIS.firstOrNull().orEmpty()}"

  /** Short form of a stack trace, for logs. */
  internal fun shortStack(throwable: Throwable): String {
    val writer = StringWriter()
    throwable.printStackTrace(PrintWriter(writer))
    return writer.toString()
  }
}
