package app.cloudvault.android.data.di

import android.content.Context
import app.cloudvault.android.core.common.AppDispatchers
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
import app.cloudvault.android.core.telegram.TdApiMappers
import app.cloudvault.android.data.backup.IndexBackupManager
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.repository.CloudItemRepository
import app.cloudvault.android.data.repository.FolderRepository
import app.cloudvault.android.data.cache.VaultCacheManager
import app.cloudvault.android.data.repository.SourceRepository
import app.cloudvault.android.data.repository.TelegramGatewayRepository
import app.cloudvault.android.data.sync.SourceSyncEngine
import app.cloudvault.android.data.transfer.FileStagingStore
import app.cloudvault.android.data.transfer.TransferCoordinator
import app.cloudvault.android.domain.AuthorizationUseCase
import app.cloudvault.android.domain.BackupUseCase
import app.cloudvault.android.domain.CloudItemUseCase
import app.cloudvault.android.domain.FolderUseCase
import app.cloudvault.android.domain.SourceUseCase
import app.cloudvault.android.domain.TransferUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

  private val appScope = CoroutineScope(SupervisorJob() + AppDispatchers.io)

  @Provides
  @Singleton
  fun dataCoroutineScope(): CoroutineScope = appScope

  @Provides
  @Singleton
  fun tdApiMappers(): TdApiMappers = TdApiMappers()

  @Provides
  @Singleton
  fun tdLibClientGateway(): TdLibClientGateway = TdLibClientGateway.getInstance()

  @Provides
  @Singleton
  fun authorizationUseCase(
    @ApplicationContext context: Context,
    scope: CoroutineScope,
    gateway: TdLibClientGateway,
    workspaceDao: WorkspaceDao,
    db: AppDatabase,
    mappers: TdApiMappers,
  ): AuthorizationUseCase = TelegramGatewayRepository(
    context = context,
    scope = scope,
    gateway = gateway,
    workspaceDao = workspaceDao,
    db = db,
    mappers = mappers,
  )

  @Provides
  @Singleton
  fun sourceSyncEngine(
    scope: CoroutineScope,
    db: AppDatabase,
    sourceDao: StorageSourceDao,
    cursorDao: SourceSyncCursorDao,
    itemDao: CloudItemDao,
    mappers: TdApiMappers,
    gateway: TdLibClientGateway,
  ): SourceSyncEngine = SourceSyncEngine(
    scope = scope,
    db = db,
    sourceDao = sourceDao,
    cursorDao = cursorDao,
    itemDao = itemDao,
    mappers = mappers,
    gateway = gateway,
  )

  @Provides
  @Singleton
  fun sourceUseCase(
    sourceDao: StorageSourceDao,
    syncCursorDao: SourceSyncCursorDao,
    workspaceDao: WorkspaceDao,
    syncEngine: SourceSyncEngine,
    db: AppDatabase,
  ): SourceUseCase = SourceRepository(
    sourceDao = sourceDao,
    syncCursorDao = syncCursorDao,
    workspaceDao = workspaceDao,
    syncEngine = syncEngine,
    db = db,
  )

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
    @ApplicationContext context: Context,
    scope: CoroutineScope,
    db: AppDatabase,
    transferDao: TransferDao,
    itemDao: CloudItemDao,
    sourceDao: StorageSourceDao,
    staging: FileStagingStore,
    cache: VaultCacheManager,
    gateway: TdLibClientGateway,
  ): TransferCoordinator = TransferCoordinator(
    context = context,
    scope = scope,
    db = db,
    transferDao = transferDao,
    itemDao = itemDao,
    sourceDao = sourceDao,
    staging = staging,
    cache = cache,
    gateway = gateway,
  )

  @Provides
  @Singleton
  fun transferUseCase(coordinator: TransferCoordinator): TransferUseCase = coordinator

  @Provides
  @Singleton
  fun indexBackupManager(
    scope: CoroutineScope,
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
    fileStore: FileStagingStore,
  ): BackupUseCase = IndexBackupManager(
    scope = scope,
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
    fileStore = fileStore,
  )
}
