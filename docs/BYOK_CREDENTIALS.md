# BYOK Credentials (Telegram API ID / Hash)

"BYOK" = Bring Your Own Keys. CloudVault does **not** ship a Telegram API ID or
API hash. You supply your own at runtime.

## Obtaining credentials

1. Go to https://my.telegram.org
2. Log in with your Telegram account (phone + code).
3. Go to "API development tools".
4. Create a new application → record the `api_id` (integer) and `api_hash`.

These are **your** credentials. CloudVault uses them only through official
TDLib to talk to Telegram's servers. CloudVault never sees your Telegram
password and never sends your credentials to any server other than Telegram via
TDLib.

## Runtime settings flow

```
Settings
  → Telegram connection
      → API credentials
      → Authorization / session
      → Connection state
      → Current Telegram account
      → Change credentials
      → Log out
      → Erase local session data
```

### First run

1. Short explanation of Telegram API credentials and user authorization.
2. Fields for API ID and API hash.
3. Local validation:
   - trim whitespace
   - positive API ID within TDLib's accepted range
   - non-empty API hash
   - no network call for validation (actual validation happens via TDLib init)
4. "Save on this device" (encrypted) / "Use for this process only" options.
5. TDLib is not initialized until credentials exist.

### Credential storage

- Encrypted before writing to app-private storage.
- Android Keystore, non-exportable AES key, AES/GCM.
- Fresh IV/nonce per encryption.
- Ciphertext + IV + format version stored — never plaintext.
- Plaintext secrets never in DataStore, SharedPreferences, Room, or backups.
- Non-secret DataStore may hold only a credential-profile ID and non-sensitive UI state.

### TDLib initialization

`setTdlibParameters` is called **only** after TDLib emits
`authorizationStateWaitTdlibParameters`. Parameters include runtime api_id /
api_hash, a separate random TDLib database encryption key (not your API hash or
2FA password), private database/files directories, `use_test_dc = false`, and
device/app identifiers.

### Changing credentials

- API credentials are read-only while an active authorized session uses them.
- "Change credentials" explains the client must be closed/reinitialized.
- If logged in, explicit confirmation required before logout.
- TDLib logout/close sequence waits for the terminal authorization state before
  creating another client.
- New credential-profile-specific TDLib directory; never point a new config at
  an incompatible existing database.
- Previous local workspace is never silently deleted.

### If the login code does not arrive

Telegram chooses how to deliver each login code. It commonly sends the code as a
message inside Telegram to an already signed-in device rather than as an SMS.
Check Telegram's verified service chat on any active session first. The sign-in
screen now shows the delivery method reported by TDLib and, when Telegram makes
another method available, offers a resend button after its server-provided
wait. SMS, voice-call, and email delivery are only available when Telegram
selects them; the app cannot force Telegram to send an SMS or bypass Telegram's
rate limits.

Enter the phone number in full international format, including `+` and the
country calling code. Verify that the API ID and hash are from the same app
created at my.telegram.org. Never share the API hash, verification code, or
Telegram two-step password when asking for support.

### Masking

- API hash masked everywhere in UI (only last 4 chars shown).
- Login codes and 2FA passwords never displayed after entry.
- Never stored in Room/DataStore.

## Placeholders (docs/local.properties.example)

```
TELEGRAM_API_ID=123456
TELEGRAM_API_HASH=replace_with_your_own_hash
```

## What is NOT done

- No REST endpoint for testing API credentials.
- No Bot API token.
- No automatic resubmission of codes/passwords.
- No client created per request.
