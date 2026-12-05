package app.cloudvault.android.core.model

data class StorageSource(
  val sourceId: String,
  val kind: SourceKind,
  val title: String,
  val description: String?,
  val chatId: Long?,
  val username: String?,
  val inviteLink: String?,
  val syncMode: SyncMode,
  val createdAt: Long,
)
