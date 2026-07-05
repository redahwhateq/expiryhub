package com.expiryhub.app.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expiryhub.app.data.backup.BackupManager
import com.expiryhub.app.data.settings.*
import com.expiryhub.app.domain.repository.ExpiryRepository
import com.expiryhub.app.data.photo.PhotoStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(private val preferences: UserPreferences, private val backup: BackupManager,
    private val repository: ExpiryRepository, private val photoStorage: PhotoStorage) : ViewModel() {
    val settingsOrNull = preferences.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val settings = settingsOrNull.filterNotNull().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())
    private val _message = MutableStateFlow<String?>(null); val message = _message.asStateFlow()
    fun theme(v: ThemeMode) = run { viewModelScope.launch { preferences.setTheme(v) } }
    fun notifications(v: Boolean) = run { viewModelScope.launch { preferences.setNotifications(v) } }
    fun reminder(day: Int, v: Boolean) = run { viewModelScope.launch { preferences.setReminder(day,v) } }
    fun after(v: Boolean) = run { viewModelScope.launch { preferences.setAfter(v) } }
    fun minuteReminder(minutes: Int, v: Boolean) = run { viewModelScope.launch { preferences.setMinuteReminder(minutes,v) } }
    fun date(v: String) = run { viewModelScope.launch { preferences.setDatePattern(v) } }
    fun appLock(v: Boolean) = run { viewModelScope.launch { preferences.setAppLock(v) } }
    fun export(uri: Uri, csv: Boolean) = operation { if(csv) backup.exportCsv(uri) else backup.exportJson(uri) }
    fun import(uri: Uri) = operation { backup.importFile(uri) }
    fun deleteAll() = operation { repository.deleteAll(); photoStorage.deleteAll() }
    fun clearMessage() { _message.value = null }
    private fun operation(block: suspend () -> Unit) = viewModelScope.launch { runCatching { block() }
        .onSuccess { _message.value = "Done" }.onFailure { _message.value = it.message ?: "Operation failed" } }
}
