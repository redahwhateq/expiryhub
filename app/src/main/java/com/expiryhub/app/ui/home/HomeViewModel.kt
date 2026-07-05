package com.expiryhub.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expiryhub.app.domain.model.*
import com.expiryhub.app.domain.repository.ExpiryRepository
import com.expiryhub.app.domain.usecase.*
import com.expiryhub.app.data.settings.UserPreferences
import com.expiryhub.app.notification.NearExpiryScheduler
import com.expiryhub.app.data.photo.PhotoStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(val loading: Boolean = true, val items: List<ExpiryItem> = emptyList(),
    val query: ItemQuery = ItemQuery(), val expired: Int = 0, val soon: Int = 0, val active: Int = 0,
    val datePattern: String = "dd MMM yyyy", val error: String? = null)

@HiltViewModel
class HomeViewModel @Inject constructor(private val observeFilteredItems: ObserveFilteredItems,
    private val repository: ExpiryRepository, preferences: UserPreferences,
    private val nearExpiryScheduler: NearExpiryScheduler, private val photoStorage: PhotoStorage) : ViewModel() {
    private val query = MutableStateFlow(ItemQuery())
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val state = combine(query, preferences.settings) { q, settings -> q to settings.datePattern }.flatMapLatest { (q, datePattern) -> observeFilteredItems(q).map { items ->
        HomeUiState(false, items, q, items.count { it.status() == ItemStatus.EXPIRED },
            items.count { it.status() == ItemStatus.EXPIRING_SOON }, items.count { it.status() == ItemStatus.ACTIVE }, datePattern) }
        .catch { emit(HomeUiState(loading = false, query = q, datePattern = datePattern, error = it.message)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
    fun search(value: String) { query.update { it.copy(text = value) } }
    fun category(value: Category?) { query.update { it.copy(category = value) } }
    fun status(value: ItemStatus?) { query.update { it.copy(status = value) } }
    fun sort(value: ItemSort) { query.update { it.copy(sort = value) } }
    fun delete(item: ExpiryItem) = viewModelScope.launch { repository.delete(item); nearExpiryScheduler.cancel(item.id); photoStorage.delete(item.photoPath) }
}
