# Sync and Transfers

## History indexing

TDLib history (`getChatHistory`) is reverse-chronological and may return fewer
messages than the requested limit. CloudVault:

- Pages backward using a persisted `oldestIndexedMessageId` cursor.
- Saves each batch and its cursor in **one Room transaction**.
- Uses idempotent upserts keyed on Telegram chat/message identity.
- Supports pause, cancellation, retry, resume.
- Never loads the entire channel into memory.
- Detects repeated cursors to prevent infinite loops.
- Does not treat a transient empty response as definitive end-of-history
  without verification/retry.

Incremental sync consumes `updateNewMessage` and reconciles from persisted
checkpoints after restart/reconnect, with overlap/gap checks.

## Message mapping

Supported content: photo, video, document, audio, animation, voice, video note.
Classification: MIME + extension → PHOTO/VIDEO/DOCUMENT/AUDIO/ARCHIVE/
ANIMATION/VOICE/VIDEO_NOTE/OTHER/UNSUPPORTED. Album grouping retains individual
message identity. Edits refresh caption/file while preserving folders/tags.
Deletion marks the item unavailable but preserves organizational metadata.

## Uploads

Default mode: original file (document sending, no recompression/transcode).
Pipeline:

1. SAF file selection (multiple).
2. Durable QUEUED transfer record **before** file I/O.
3. Metadata via ContentResolver; staging disk-space check.
4. Stream-copy to app-private staging (never whole file in memory).
5. Sanitized original filename/extension; incremental SHA-256.
6. `InputFileLocal` with staged path; `InputMessageDocument`.
7. `sendMessage` to the selected private storage channel.
8. Persist outgoing (temporary) message ID immediately.
9. Observe `updateFile` for genuine upload bytes.
10. `updateMessageSendSucceeded` → replace temp ID with final message ID.
11. Upsert CloudItem + folder assignment transactionally.
12. Mark COMPLETED only after Telegram success + local persistence.
13. Remove staging only when safe.
14. `updateMessageSendFailed` → no false success.

## Crash-safe reconciliation

- `appUploadId` marker `cv1:<uuid>` added to captions in owned storage channels
  only (respects caption limit).
- On restart, inspect persisted outgoing messages; reconcile using temp message
  IDs, appUploadId, checksum, destination.
- **Never blindly resend** after process death.
- Repeated reconciliation is idempotent (tested with fakes).
- No upload markers in external/public sources.

## Queue

- Default one active upload; small bounded queue.
- Cancellation only via a TDLib-documented flow (no fake pause if unsupported).
- Retry transient errors with bounded exponential backoff + jitter.
- No automatic retry of permanent permission/auth/file errors.
- Honor Telegram flood-wait/retry timing.

## Downloads

- `downloadFile` + `updateFile` for progress (no continuous polling).
- `cancelDownloadFile`; `getFile`/`getRemoteFile` to refresh stale references.
- Reuse TDLib partial/local file state; validate expected size; SHA-256 verify
  for app-uploaded content.
- Export: stream to SAF-selected destination; no TDLib private directory over
  HTTP; FileProvider for controlled sharing.
- Playback: Media3 on completed downloads (download-to-play). Progressive
  range-aware playback is a separate advanced milestone, honestly feature-gated.

## Transfers states

QUEUED, STAGING, WAITING_FOR_NETWORK, UPLOADING, DOWNLOADING, FINALIZING,
PAUSED, STOPPING, COMPLETED, FAILED, CANCELLED, RECONCILING.
