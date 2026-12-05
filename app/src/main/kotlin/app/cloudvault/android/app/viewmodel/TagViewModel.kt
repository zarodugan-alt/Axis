package app.cloudvault.android.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.Tag
import app.cloudvault.android.domain.CloudItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Items for a single tag, plus the tag metadata. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TagViewModel @Inject constructor(
  private val cloudItemUseCase: CloudItemUseCase,
) : ViewModel() {

  private val tagId = MutableStateFlow("")

  val items: StateFlow<List<CloudItem>> = tagId
    .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else cloudItemUseCase.tagItems(id) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val tag: StateFlow<Tag?> = cloudItemUseCase.allTags()
    .map { tags -> tags.firstOrNull { it.id == tagId.value } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  fun bind(id: String) {
    tagId.value = id
  }
}
