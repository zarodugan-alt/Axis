package app.cloudvault.android.data

import app.cloudvault.android.data.source.ChannelIdentifierParser
import app.cloudvault.android.domain.SourceIdentifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelIdentifierParserTest {

  @Test
  fun `bare and at-prefixed usernames parse`() {
    assertEquals(
      SourceIdentifier.Username("mychannel"),
      ChannelIdentifierParser.parse("@mychannel"),
    )
    assertEquals(
      SourceIdentifier.Username("mychannel"),
      ChannelIdentifierParser.parse("mychannel"),
    )
  }

  @Test
  fun `t me links parse to usernames`() {
    assertEquals(
      SourceIdentifier.Username("cloudvault"),
      ChannelIdentifierParser.parse("https://t.me/cloudvault"),
    )
    assertEquals(
      SourceIdentifier.Username("cloudvault"),
      ChannelIdentifierParser.parse("t.me/cloudvault?start=1"),
    )
  }

  @Test
  fun `invite links parse as invites`() {
    val invite = ChannelIdentifierParser.parse("https://t.me/+AbCdEf123")
    assertTrue(invite is SourceIdentifier.InviteLink)
    assertEquals("https://t.me/+AbCdEf123", (invite as SourceIdentifier.InviteLink).link)

    val joinchat = ChannelIdentifierParser.parse("t.me/joinchat/AAAAAE")
    assertTrue(joinchat is SourceIdentifier.InviteLink)
  }

  @Test
  fun `invalid input is rejected`() {
    assertTrue(ChannelIdentifierParser.parse("") is SourceIdentifier.Invalid)
    assertTrue(ChannelIdentifierParser.parse("   ") is SourceIdentifier.Invalid)
    assertTrue(ChannelIdentifierParser.parse("not a channel") is SourceIdentifier.Invalid)
    assertTrue(ChannelIdentifierParser.parse("https://example.com/foo") is SourceIdentifier.Invalid)
    assertTrue(ChannelIdentifierParser.parse("@ab") is SourceIdentifier.Invalid)
  }
}
