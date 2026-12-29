# Security

## Secrets

- Telegram API ID/hash: entered at runtime, encrypted at rest with Android
  Keystore (non-exportable AES, AES/GCM, fresh IV per write). Never plaintext
  in DataStore, SharedPreferences, Room, backups, logs, or crash reports.
- TDLib database encryption key: separate random key per credential profile,
  wrapped with Android Keystore. Not the API hash, not the 2FA password.
- SQLCipher Room passphrase: separate random value, Keystore-wrapped.
- Login codes and 2FA passwords: memory only, never persisted.

## Cryptography

- Credential ciphertext: AES/GCM/NoPadding, 256-bit key, 12-byte IV per write.
- Format version stored with ciphertext for rotation.
- SQLCipher encrypts the CloudVault metadata database.
- TDLib database encrypted with its own key.
- Exports are organizational metadata only; never sessions, credentials, or keys.
- If passphrase-protected export is implemented: standard KDF + authenticated
  encryption; otherwise labeled unencrypted with explicit confirmation.

## Data & network

- TDLib is the only Telegram transport. No REST, no Bot API, no custom client.
- App-private TDLib and CloudVault storage directories.
- No broad storage permissions; SAF for file selection/export.
- TDLib private directory never exposed via insecure HTTP.
- FileProvider only for controlled sharing of downloaded files.
- Sanitized filenames; path traversal prevented.
- Streaming I/O + disk-space checks.
- Streaming I/O + disk-space checks.

## Telemetry

- No analytics, advertising, tracking, or custom application server.
- No crash reports containing secrets; diagnostic exports redact phone numbers,
  codes, passwords, API hashes, private paths, captions.

## Auth

- `setTdlibParameters` only after `authorizationStateWaitTdlibParameters`.
- No auto-resubmit of codes/passwords; no infinite init loops.
- One active Telegram account/workspace (v1).
- Logout closes TDLib and waits for terminal state before new client.

## Limitations

- Private Telegram channels are **cloud chats, not Secret Chats** — not
  end-to-end encrypted.
- Telegram is **not** a guaranteed unlimited or permanent backup.
- Public/external channels are **not** reliable storage; they can disappear.
- App lock (biometric) is separate from Telegram 2FA.
