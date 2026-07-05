package com.expiryhub.app.data.backup

import android.content.Context
import android.net.Uri
import com.expiryhub.app.domain.model.ExpiryItem
import com.expiryhub.app.domain.model.Category
import com.expiryhub.app.domain.repository.ExpiryRepository
import com.expiryhub.app.notification.NearExpiryScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class BackupManager @Inject constructor(@ApplicationContext private val context: Context, private val repository: ExpiryRepository,
    private val scheduler: NearExpiryScheduler) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    suspend fun exportJson(uri: Uri) = write(uri, json.encodeToString(repository.observeAll().first()))
    suspend fun importJson(uri: Uri) {
        val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Cannot read file")
        val items = json.decodeFromString<List<ExpiryItem>>(content)
        repository.replaceAll(items); items.forEach(scheduler::schedule)
    }
    suspend fun importFile(uri: Uri) {
        val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Cannot read file")
        val items = if (content.trimStart().startsWith("[")) json.decodeFromString<List<ExpiryItem>>(content) else parseCsv(content)
        repository.replaceAll(items); items.forEach(scheduler::schedule)
    }
    suspend fun exportCsv(uri: Uri) {
        val rows = repository.observeAll().first().joinToString("\n") { item -> listOf(item.id,item.name,item.category.name,item.customCategory.orEmpty(),
            item.expiryEpochDay,item.photoPath.orEmpty(),item.note.orEmpty(),item.quantity ?: "",item.createdAt,item.updatedAt,item.expiryMinuteOfDay ?: "").joinToString(",") { csv(it.toString()) } }
        write(uri, "id,name,category,customCategory,expiryEpochDay,photoPath,note,quantity,createdAt,updatedAt,expiryMinuteOfDay\n$rows")
    }
    private fun write(uri: Uri, content: String) { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) } ?: error("Cannot write file") }
    private fun csv(value: String) = "\"${value.replace("\"", "\"\"")}\""
    private fun parseCsv(content: String): List<ExpiryItem> = csvRecords(content).drop(1).filter { row -> row.any(String::isNotBlank) }.mapIndexed { index, v ->
        require(v.size in 10..11) { "Invalid CSV row ${index + 2}" }
        ExpiryItem(v[0], v[1], Category.valueOf(v[2]), v[3].ifBlank { null }, v[4].toLong(),
            v[5].ifBlank { null }, v[6].ifBlank { null }, v[7].toIntOrNull(), v[8].toLong(), v[9].toLong(), v.getOrNull(10)?.toIntOrNull())
    }.toList()
    private fun csvRecords(content: String): List<List<String>> {
        val rows = mutableListOf<List<String>>(); val row = mutableListOf<String>(); val value = StringBuilder()
        var quoted = false; var i = 0
        while (i < content.length) when {
            content[i] == '"' && quoted && i + 1 < content.length && content[i + 1] == '"' -> { value.append('"'); i += 2 }
            content[i] == '"' -> { quoted = !quoted; i++ }
            content[i] == ',' && !quoted -> { row += value.toString(); value.clear(); i++ }
            (content[i] == '\n' || content[i] == '\r') && !quoted -> {
                if (content[i] == '\r' && i + 1 < content.length && content[i + 1] == '\n') i++
                row += value.toString(); value.clear(); rows += row.toList(); row.clear(); i++
            }
            else -> value.append(content[i++])
        }
        if (value.isNotEmpty() || row.isNotEmpty()) { row += value.toString(); rows += row.toList() }
        return rows
    }
}
