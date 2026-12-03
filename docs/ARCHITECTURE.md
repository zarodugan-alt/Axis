# Architecture

CloudVault uses a layered, modular architecture. TDLib is the only Telegram
transport and is confined to `:data` and `:core:telegram`.

## Modules

| Module | Responsibility | May import TDLib? |
|--------|---------------|-------------------|
| `:app` | Compose UI, navigation, ViewModels, Hilt app | No (via ViewModels only) |
| `:domain` | Use cases (pure Kotlin, no Android) | No |
| `:data` | Repositories, TDLib gateway, Room DAOs, WorkManager | Yes |
| `:core:model` | App-owned models (CloudItem, StorageSource, Folder, Transfer, AuthorizationState…) | No |
| `:core:common` | DI modules, dispatchers, clock | No |
| `:core:designsystem` | Theme, components, tokens | No |
| `:core:database` | Room database, migrations, FTS, SQLCipher | No |
| `:core:settings` | DataStore, encrypted credential store | No |
| `:core:telegram` | TDLib → app model mappers, authorization coordinator | Yes |
| `:tdlib-bindings` | Generated TdApi.java + libtdjni.so | N/A (is TDLib) |

## Dependency rule

- `:domain` and `:core:model` **must not** import TDLib classes.
- Composables and ViewModels **must not** import `TdApi`.
- TDLib models are converted to app-owned models in `:core:telegram` or `:data`.
- One TDLib client per workspace (never per request).
- No static mutable singletons for repository state.
- No blocking work during composition.
- Release wiring uses the real Telegram gateway; fakes only in tests/previews.

## Data flow

```
Compose screen → ViewModel → domain use case → repository interface
                                                      ↓
                                             data implementation (Room / TDLib gateway / SAF)
                                                      ↓
                                             TDLib updates → update router → Room → Flow/Paging → ViewModel → UI
```

## Core components

1. `TelegramCredentialsStore` — encrypted credential storage
2. `TdLibClientGateway` — one TDLib client, cancellable suspend requests, response correlation
3. `TdLibUpdateRouter` — ordered update dispatch
4. `TelegramAuthorizationCoordinator` — TDLib authorization state machine
5. `TelegramChatCache` — chat/supergroup/file caches from updates
6. `TelegramSourceRepository` — source CRUD + connection
7. `TelegramMessageRepository` — message indexing
8. `SourceSyncEngine` — incremental sync + historical backfill
9. `CloudItemRepository` — items, folders, tags
10. `FolderRepository` — CloudVault folders (metadata only)
11. `TransferCoordinator` — upload/download state machine
12. `DownloadRepository` — downloads
13. `ThumbnailRepository` — thumbnails
14. `MediaPlaybackRepository` — Media3 playback
15. `IndexBackupManager` — export/restore
16. `DiagnosticLogRedactor` — secret redaction

## Folder invariants

- CloudVault folders are **not** Telegram chat folders.
- No cycles (validated transactionally).
- Unique normalized names among siblings.
- Removing an item from a folder does **not** delete the Telegram message.
- Disconnecting a source does **not** leave/delete the Telegram channel.

## UI rule

- Composables/ViewModels do not call TDLib directly.
- Release screens are never backed by fake Telegram data.
