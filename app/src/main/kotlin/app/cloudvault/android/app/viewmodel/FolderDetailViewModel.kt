package app.cloudvault.android.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.Folder
import app.cloudvault.android.domain.CloudItemUseCase
import app.cloudvault.android.domain.FolderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Folder contents + breadcrumb path. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FolderDetailViewModel @Inject constructor(
  private val folderUseCase: FolderUseCase,
  private val cloudItemUseCase: CloudItemUseCase,
) : ViewModel() {

  private val folderId = MutableStateFlow("")

  val items: StateFlow<List<CloudItem>> = folderId
    .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else cloudItemUseCase.folderItems(id) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val folder: StateFlow<Folder?> = folderUseCase.folders()
    .map { list -> list.firstOrNull { it.id == folderId.value } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  private val _breadcrumbs = MutableStateFlow<List<Folder>>(emptyList())
  val breadcrumbs: StateFlow<List<Folder>> = _breadcrumbs.asStateFlow()

  fun bind(id: String) {
    if (folderId.value == id) return
    folderId.value = id
    viewModelScope.launch {
      _breadcrumbs.value = runCatching { folderUseCase.breadcrumbs(id) }.getOrDefault(emptyList())
    }
  }
}
