package app.cloudvault.android.data.di

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.FolderDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.database.dao.ItemTagDao
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.dao.TagDao
import app.cloudvault.android.core.database.dao.TransferDao
import app.cloudvault.android.core.database.dao.WorkspaceDao
import app.cloudvault.android.data.backup.IndexBackupManager
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.repository.CloudItemRepository
import app.cloudvault.android.data.repository.FolderRepository
import app.cloudvault.android.data.repository.SourceRepository
import app.cloudvault.android.data.repository.TelegramGatewayRepository
import app.cloudvault.android.data.repository.TransferRepository
import app.cloudvault.android.data.sync.SourceSyncEngine
import app.cloudvault.android.data.transfer.TransferCoordinator
import app.cloudvault.android.domain.AuthorizationUseCase
import app.cloudvault.android.domain.BackupUseCase
import app.cloudvault.android.domain.CloudItemUseCase
import app.cloudvault.android.domain.FolderUseCase
import app.cloudvault.android.domain.SourceUseCase
import app.cloudvault.android.domain.TransferUseCase
import app.cloudvault.android.core.telegram.TdApiMappers
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

  private val syncScope = CoroutineScope(SupervisorJob())
  private val transferScope = CoroutineScope(SupervisorJob())
  private val backupScope = CoroutineScope(SupervisorJob())

  @Provides
  @Singleton
  fun tdlLibGateway(): TdLibClientGateway = TdLibClientGateway.getInstance()

  @Provides
  @Singleton
  fun authorizationUseCase(
    gateway: TdLibClientGateway,
  ): AuthorizationUseCase = TelegramGatewayRepository(gateway)

  @Provides
  @Singleton
  fun sourceSyncEngine(
    db: AppDatabase,
    sourceDao: StorageSourceDao,
    cursorDao: SourceSyncCursorDao,
    itemDao: CloudItemDao,
  ): SourceSyncEngine = SourceSyncEngine(
    scope = syncScope,
    db = db,
    sourceDao = sourceDao,
    cursorDao = cursorDao,
    itemDao = itemDao,
    mappers = TdApiMappers,
  )

  @Provides
  @Singleton
  fun sourceUseCase(
    sourceDao: StorageSourceDao,
    syncCursorDao: SourceSyncCursorDao,
    db: AppDatabase,
  ): SourceUseCase = SourceRepository(sourceDao, syncCursorDao, db)

  @Provides
  @Singleton
  fun cloudItemUseCase(
    cloudItemDao: CloudItemDao,
    folderItemDao: FolderItemDao,
    tagDao: TagDao,
    itemTagDao: ItemTagDao,
    db: AppDatabase,
  ): CloudItemUseCase = CloudItemRepository(cloudItemDao, folderItemDao, tagDao, itemTagDao, db)

  @Provides
  @Singleton
  fun folderUseCase(
    folderDao: FolderDao,
    folderItemDao: FolderItemDao,
    db: AppDatabase,
  ): FolderUseCase = FolderRepository(folderDao, folderItemDao, db)

  @Provides
  @Singleton
  fun transferCoordinator(
    db: AppDatabase,
    transferDao: TransferDao,
  ): TransferCoordinator = TransferCoordinator(
    scope = transferScope,
    db = db,
    transferDao = transferDao,
  )

  @Provides
  @Singleton
  fun transferUseCase(coordinator: TransferCoordinator): TransferUseCase = coordinator

  @Provides
  @Singleton
  fun indexBackupManager(
    db: AppDatabase,
    workspaceDao: WorkspaceDao,
    sourceDao: StorageSourceDao,
    itemDao: CloudItemDao,
    folderDao: FolderDao,
    folderItemDao: FolderItemDao,
    tagDao: TagDao,
    itemTagDao: ItemTagDao,
    transferDao: TransferDao,
    cursorDao: SourceSyncCursorDao,
  ): BackupUseCase = IndexBackupManager(
    scope = backupScope,
    db = db,
    workspaceDao = workspaceDao,
    sourceDao = sourceDao,
    itemDao = itemDao,
    folderDao = folderDao,
    folderItemDao = folderItemDao,
    tagDao = tagDao,
    itemTagDao = itemTagDao,
    transferDao = transferDao,
    cursorDao = cursorDao,
  )

  @Provides
  @Singleton
  fun workspaceDao(db: AppDatabase): WorkspaceDao = db.workspaceDao()
  @Provides
  @Singleton
  fun storageSourceDao(db: AppDatabase): StorageSourceDao = db.storageSourceDao()
  @Provides
  @Singleton
  fun cloudItemDao(db: AppDatabase): CloudItemDao = db.cloudItemDao()
  @Provides
  @Singleton
  fun folderDao(db: AppDatabase): FolderDao = db.folderDao()
  @Provides
  @Singleton
  fun folderItemDao(db: AppDatabase): FolderItemDao = db.folderItemDao()
  @Provides
  @Singleton
  fun tagDao(db: AppDatabase): TagDao = db.tagDao()
  @Provides
  @Singleton
  fun itemTagDao(db: AppDatabase): ItemTagDao = db.itemTagDao()
  @Provides
  @Singleton
  fun transferDao(db: AppDatabase): TransferDao = db.transferDao()
  @Provides
  @Singleton
  fun sourceSyncCursorDao(db: AppDatabase): SourceSyncCursorDao = db.sourceSyncCursorDao()
}
