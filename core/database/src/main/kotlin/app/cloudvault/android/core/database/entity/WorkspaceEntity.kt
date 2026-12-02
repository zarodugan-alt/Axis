package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workspace")
data class WorkspaceEntity(
  @PrimaryKey val localWorkspaceId: String,
  @ColumnInfo(name = "telegram_user_id") val telegramUserId: Long,
  @ColumnInfo(name = "credential_profile_id") val credentialProfileId: String?,
  @ColumnInfo(name = "display_name") val displayName: String?,
  @ColumnInfo(name = "created_at") val createdAt: Long,
  @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
