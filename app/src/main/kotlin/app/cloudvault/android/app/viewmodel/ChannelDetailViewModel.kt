package app.cloudvault.android.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.core.model.SyncMode
import app.cloudvault.android.domain.CloudItemUseCase
import app.cloudvault.android.domain.SourceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Channel page state: source metadata + its indexed items + filters. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ChannelDetailViewModel @Inject constructor(
  private val sourceUseCase: SourceUseCase,
  private val cloudItemUseCase: CloudItemUseCase,
) : ViewModel() {

  private val sourceId = MutableStateFlow<String?>(null)

  val source: StateFlow<StorageSource?> = sourceId.flatMapLatest { id ->
    if (id == null) MutableStateFlow(null) else sourceUseCase.source(id)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  val items: StateFlow<List<CloudItem>> = sourceId.flatMapLatest { id ->
    if (id == null) MutableStateFlow(emptyList()) else cloudItemUseCase.sourceItems(id)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private val _filter = MutableStateFlow(FeedFilter.ALL)
  val filter: StateFlow<FeedFilter> = _filter.asStateFlow()

  private var bound: String? = null

  fun bind(id: String) {
    if (bound == id) return
    bound = id
    sourceId.value = id
  }

  fun setFilter(value: FeedFilter) {
    _filter.value = value
  }

  fun syncNow() {
    val id = bound ?: return
    viewModelScope.launch { sourceUseCase.indexSource(id) }
  }

  fun backfill() {
    val id = bound ?: return
    viewModelScope.launch { sourceUseCase.backfillSource(id) }
  }

  fun setSyncMode(mode: SyncMode) {
    val id = bound ?: return
    viewModelScope.launch { sourceUseCase.setSyncMode(id, mode) }
  }
}
