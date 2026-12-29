package app.cloudvault.android.data.source

import app.cloudvault.android.domain.SourceIdentifier

/**
 * Pure parser for user-entered channel identifiers.
 *
 * Accepts `@username`, bare usernames, `t.me/<username>`, `https://t.me/<username>`
 * and invite links (`t.me/+hash`, `t.me/joinchat/hash`). Returns
 * [SourceIdentifier.Invalid] for anything else so the UI can show a real error
 * instead of attempting a doomed network call.
 */
object ChannelIdentifierParser {

  fun parse(identifier: String): SourceIdentifier {
    val trimmed = identifier.trim()
    if (trimmed.isEmpty()) return SourceIdentifier.Invalid

    val lower = trimmed.lowercase()
    val isInvite = lower.startsWith("https://t.me/+") ||
      lower.startsWith("https://t.me/joinchat/") ||
      lower.startsWith("t.me/+") ||
      lower.startsWith("t.me/joinchat/") ||
      lower.startsWith("https://telegram.me/+") ||
      lower.startsWith("https://telegram.me/joinchat/")

    if (isInvite) {
      val withScheme = if (lower.startsWith("http")) trimmed else "https://$trimmed"
      return SourceIdentifier.InviteLink(withScheme)
    }

    val looksLikeLink = lower.startsWith("https://t.me/") ||
      lower.startsWith("t.me/") ||
      lower.startsWith("https://telegram.me/") ||
      lower.startsWith("telegram.me/")

    if (looksLikeLink) {
      val handle = trimmed.substringAfterLast('/').substringBefore('?').trim().removePrefix("@")
      return if (isValidUsername(handle)) {
        SourceIdentifier.Username(handle)
      } else {
        SourceIdentifier.Invalid
      }
    }

    val handle = trimmed.removePrefix("@").trim()
    return if (isValidUsername(handle)) {
      SourceIdentifier.Username(handle)
    } else {
      SourceIdentifier.Invalid
    }
  }

  private fun isValidUsername(handle: String): Boolean =
    handle.isNotEmpty() &&
      handle.length in 3..64 &&
      handle.all { it.isLetterOrDigit() || it == '_' }
}
