package com.expiryhub.app.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.expiryhub.app.data.photo.PhotoStorage
import com.expiryhub.app.domain.model.*
import com.expiryhub.app.domain.repository.ExpiryRepository
import com.expiryhub.app.notification.NearExpiryScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject

data class EditUiState(val id: String = UUID.randomUUID().toString(), val name: String = "",
    val category: Category = Category.FOOD, val customCategory: String = "", val expiry: LocalDate = LocalDate.now().plusDays(7),
    val expiryTime: LocalTime? = null,
    val photoPath: String? = null, val note: String = "", val quantity: String = "", val createdAt: Long = Instant.now().toEpochMilli(),
    val loading: Boolean = false, val saved: Boolean = false, val error: String? = null)

@HiltViewModel
class EditViewModel @Inject constructor(savedState: SavedStateHandle, private val repository: ExpiryRepository,
    private val nearExpiryScheduler: NearExpiryScheduler, private val photoStorage: PhotoStorage) : ViewModel() {
    private val _state = MutableStateFlow(EditUiState())
    val state = _state.asStateFlow()
    init { savedState.get<String>("id")?.takeIf { it != "new" }?.let { id -> viewModelScope.launch {
        repository.get(id)?.let { item -> _state.value = EditUiState(item.id,item.name,item.category,item.customCategory.orEmpty(),
            item.expiryDate,item.expiryMinuteOfDay?.let { LocalTime.of(it / 60, it % 60) },item.photoPath,item.note.orEmpty(),item.quantity?.toString().orEmpty(),item.createdAt) }
    } } }
    fun update(block: (EditUiState) -> EditUiState) = _state.update(block)
    fun selectPhoto(uri: Uri) = viewModelScope.launch {
        runCatching { photoStorage.copyToPrivateStorage(uri, _state.value.id) }
            .onSuccess { path -> _state.update { it.copy(photoPath = path, error = null) } }
            .onFailure { error -> _state.update { it.copy(error = error.message ?: "Unable to save photo") } }
    }
    fun removePhoto() = viewModelScope.launch { photoStorage.delete(_state.value.photoPath); _state.update { it.copy(photoPath = null) } }
    fun save() = viewModelScope.launch {
        val s = _state.value
        if (s.name.isBlank()) { _state.update { it.copy(error = "Name is required") }; return@launch }
        if (s.category == Category.OTHER && s.customCategory.isBlank()) { _state.update { it.copy(error = "Custom category is required") }; return@launch }
        _state.update { it.copy(loading = true, error = null) }
        runCatching { val item = ExpiryItem(s.id,s.name.trim(),s.category,s.customCategory.trim().takeIf { s.category == Category.OTHER },
            s.expiry.toEpochDay(),s.photoPath,s.note.trim().ifBlank { null },s.quantity.toIntOrNull(),s.createdAt,Instant.now().toEpochMilli(),
            s.expiryTime?.let { it.hour * 60 + it.minute }); repository.upsert(item); nearExpiryScheduler.schedule(item) }
            .onSuccess { _state.update { it.copy(loading = false, saved = true) } }
            .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
    }
}
