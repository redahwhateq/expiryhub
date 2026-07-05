package com.expiryhub.app.domain.usecase

import com.expiryhub.app.domain.model.*
import com.expiryhub.app.domain.repository.ExpiryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

data class ItemQuery(val text: String = "", val category: Category? = null,
    val status: ItemStatus? = null, val sort: ItemSort = ItemSort.EXPIRY_ASC)

class ObserveFilteredItems @Inject constructor(private val repository: ExpiryRepository) {
    operator fun invoke(query: ItemQuery, today: LocalDate = LocalDate.now()): Flow<List<ExpiryItem>> =
        repository.observeAll().map { items ->
            items.asSequence()
                .filter { query.text.isBlank() || it.name.contains(query.text, true) || it.note.orEmpty().contains(query.text, true) }
                .filter { query.category == null || it.category == query.category }
                .filter { query.status == null || it.status(today) == query.status }
                .sortedWith(when (query.sort) {
                    ItemSort.EXPIRY_ASC -> compareBy<ExpiryItem> { it.expiryEpochDay }.thenBy { it.expiryMinuteOfDay ?: Int.MAX_VALUE }
                    ItemSort.EXPIRY_DESC -> compareByDescending<ExpiryItem> { it.expiryEpochDay }.thenByDescending { it.expiryMinuteOfDay ?: Int.MIN_VALUE }
                    ItemSort.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
                    ItemSort.CREATED_DESC -> compareByDescending { it.createdAt }
                }).toList()
        }
}
