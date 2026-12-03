# Data Model

CloudVault's organizational metadata is stored in a SQLCipher-encrypted Room
database. Telegram identifiers (`Long`) are used for chat/message IDs; TDLib
numeric file IDs are refreshable runtime identifiers, not permanent keys.

## Entities

### WorkspaceEntity
One active workspace (v1). Links a Telegram user ID to a credential profile.

| Column | Type | Notes |
|--------|------|-------|
| localWorkspaceId | String PK | |
| telegramUserId | Long | |
| credentialProfileId | String | nullable |
| displayName | String | nullable |
| createdAt / updatedAt | Long | |

### StorageSourceEntity
A connected Telegram channel (owned storage or external source).

| Column | Type | Notes |
|--------|------|-------|
| localSourceId | String PK | |
| workspaceId | String FK | |
| telegramChatId | Long | unique within workspace |
| title / normalizedTitle | String | |
| kind | String | OWNED_STORAGE / EXTERNAL_SOURCE |
| username / description | String | nullable |
| photoFileId | Long | nullable |
| isConnected / isWritable | Boolean | |
| hasProtectedContent | Boolean | |
| syncMode | String | INCREMENTAL_ONLY / FULL_HISTORY / PAUSED |
| lastSuccessfulSync / lastError | Long / String | sanitized error only |
| createdAt / updatedAt | Long | |

### SourceSyncCursorEntity
Persisted sync cursor per source for resumable indexing.

| Column | Type | Notes |
|--------|------|-------|
| sourceId | String PK | |
| newestMessageCheckpoint | Long | |
| oldestIndexedMessageId | Long | nullable |
| historicalBackfillCursor | Long | nullable |
| backfillComplete | Boolean | |
| lastIncrementalSync / lastSuccessfulBatch | Long | nullable |
| gapInfo | String | nullable |
| indexingState | String | |
| updatedAt | Long | |

### CloudItemEntity
An indexed file/message.

| Column | Type | Notes |
|--------|------|-------|
| localItemId | String PK | |
| workspaceId / sourceId | String | FKs |
| telegramChatId / telegramMessageId | Long | unique together |
| mediaAlbumId | String | nullable |
| itemKind | String | MediaType |
| originalFileName / displayName / extension | String | |
| mimeType / sizeBytes | String / Long | |
| caption | String | nullable |
| messageDate / editDate | Long | |
| durationSeconds / width / height | Long / Int | nullable |
| tdlibFileId | Long | refreshable runtime ID, not PK |
| remoteFileId / remoteUniqueId | String | nullable |
| thumbnailFileId | Long | nullable |
| localFilePath / thumbnailCachePath | String | nullable |
| appUploadId | String | cv1:<uuid> for owned channels |
| sha256 | String | nullable |
| availability | String | AVAILABLE/PENDING/MISSING/DELETED/UNSUPPORTED |
| createdAt / updatedAt / lastVerifiedAt | Long | |

### FolderEntity / FolderItemEntity
CloudVault-only folders (metadata, not Telegram chat folders).

- FolderEntity: id, workspaceId, parentId (nullable), name, normalizedName,
  color, icon, sortOrder, isSystem, defaultUploadSourceId, timestamps.
- FolderItemEntity: folderId + itemId (composite PK), addedAt.

### TagEntity / ItemTagEntity
Tags and item-tag membership.

### TransferEntity
Durable upload/download records for crash-safe reconciliation.

| Column | Type | Notes |
|--------|------|-------|
| localTransferId | String PK | |
| direction | String | UPLOAD / DOWNLOAD |
| state | String | QUEUED…RECONCILING |
| stagingPath / sourceUri / destinationUri | String | nullable |
| sizeBytes / transferredBytes / sha256 | Long / Long / String | |
| destinationChatId / outgoingMessageId / finalMessageId | Long / Int / Long | |
| tdlibFileId / appUploadId | Long / String | |
| attempts / retryAfter / error | Int / Long / String | sanitized |
| timestamps | Long | |

### FTS (cloud_item_fts)
Full-text search over originalFileName, displayName, caption, sourceTitle, tags.

## Migrations

Schema version 1 is initial. Future versions add non-destructive `Migration`
objects in `AppDatabase`; destructive migration is not the normal mechanism.
Migration tests are required for every schema version.

## Folder invariants

- No cycles (validated transactionally by walking ancestors).
- Unique normalized names among siblings.
- Nested folders + breadcrumbs supported.
- Removing an item from a folder does not delete the Telegram message.
- Disconnecting a source does not leave/delete the Telegram channel.
