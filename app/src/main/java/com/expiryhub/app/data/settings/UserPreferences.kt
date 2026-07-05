package com.expiryhub.app.data.settings

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore("settings")
enum class ThemeMode { SYSTEM, LIGHT, DARK }
data class Settings(val theme: ThemeMode = ThemeMode.SYSTEM, val notifications: Boolean = false,
    val reminderDays: Set<Int> = setOf(30, 14, 7, 1, 0), val notifyAfter: Boolean = false,
    val reminderMinutes: Set<Int> = setOf(60, 30),
    val datePattern: String = "dd MMM yyyy", val language: String = "system", val appLock: Boolean = false)

class UserPreferences @Inject constructor(@ApplicationContext private val context: Context) {
    private object Keys { val theme = stringPreferencesKey("theme"); val notifications = booleanPreferencesKey("notifications");
        val days = stringSetPreferencesKey("days"); val minutes = stringSetPreferencesKey("minutes");
        val after = booleanPreferencesKey("after"); val date = stringPreferencesKey("date"); val language = stringPreferencesKey("language") }
    val settings = context.dataStore.data.map { p -> Settings(
        theme = runCatching { ThemeMode.valueOf(p[Keys.theme] ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM),
        notifications = p[Keys.notifications] ?: false,
        reminderDays = p[Keys.days]?.mapNotNull(String::toIntOrNull)?.toSet() ?: setOf(30,14,7,1,0),
        notifyAfter = p[Keys.after] ?: false,
        reminderMinutes = p[Keys.minutes]?.mapNotNull(String::toIntOrNull)?.toSet() ?: setOf(60,30),
        datePattern = p[Keys.date] ?: "dd MMM yyyy", language = p[Keys.language] ?: "system",
        appLock = p[booleanPreferencesKey("app_lock")] ?: false) }
    suspend fun setTheme(value: ThemeMode) = context.dataStore.edit { it[Keys.theme] = value.name }
    suspend fun setNotifications(value: Boolean) = context.dataStore.edit { it[Keys.notifications] = value }
    suspend fun setReminder(day: Int, enabled: Boolean) = context.dataStore.edit { p ->
        val set = (p[Keys.days] ?: setOf("30","14","7","1","0")).toMutableSet()
        if (enabled) set += day.toString() else set -= day.toString(); p[Keys.days] = set }
    suspend fun setAfter(value: Boolean) = context.dataStore.edit { it[Keys.after] = value }
    suspend fun setMinuteReminder(minutes: Int, enabled: Boolean) = context.dataStore.edit { p ->
        val set = (p[Keys.minutes] ?: setOf("60", "30")).toMutableSet()
        if (enabled) set += minutes.toString() else set -= minutes.toString(); p[Keys.minutes] = set
    }
    suspend fun setDatePattern(value: String) = context.dataStore.edit { it[Keys.date] = value }
    suspend fun setAppLock(value: Boolean) = context.dataStore.edit { it[booleanPreferencesKey("app_lock")] = value }
}
