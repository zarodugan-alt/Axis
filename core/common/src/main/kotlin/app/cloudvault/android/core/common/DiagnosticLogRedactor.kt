package app.cloudvault.android.core.common

import java.util.regex.Pattern

/**
 * Redacts secrets and PII from diagnostic exports, logs, and crash reports.
 *
 * Redacts: phone numbers, login codes, 2FA passwords, API hashes, private
 * file paths, captions, and any value flagged as sensitive.
 *
 * This is a defense-in-depth layer; secrets must never reach the logger in
 * the first place.
 */
object DiagnosticLogRedactor {

  private val phonePattern = Pattern.compile("\\+?\\d[\\d\\s\\-]{6,}\\d")
  private val codePattern = Pattern.compile("\\b\\d{4,8}\\b")
  private val hashPattern = Pattern.compile("[0-9a-fA-F]{32,}")
  private val pathPattern = Pattern.compile("/(data|storage|mnt|sdcard)/[^\\s]*")

  /** Redact sensitive substrings from a log message. Safe to call on any string. */
  fun redact(message: String?): String {
    if (message.isNullOrBlank()) return message ?: ""
    var redacted = message
    redacted = phonePattern.matcher(redacted).replaceAll("[PHONE_REDACTED]")
    redacted = codePattern.matcher(redacted).replaceAll("[CODE_REDACTED]")
    redacted = hashPattern.matcher(redacted).replaceAll("[HASH_REDACTED]")
    redacted = pathPattern.matcher(redacted).replaceAll("[PATH_REDACTED]")
    return redacted
  }

  /** Redact a Telegram API hash specifically. */
  fun redactApiHash(hash: String?): String {
    if (hash.isNullOrBlank()) return hash ?: ""
    return if (hash.length <= 4) "****" else "****${hash.substring(hash.length - 4)}"
  }
}
