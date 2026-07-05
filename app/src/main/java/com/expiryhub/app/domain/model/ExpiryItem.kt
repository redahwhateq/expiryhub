package com.expiryhub.app.domain.model

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime

@Serializable
data class ExpiryItem(
    val id: String,
    val name: String,
    val category: Category,
    val customCategory: String? = null,
    val expiryEpochDay: Long,
    val photoPath: String? = null,
    val note: String? = null,
    val quantity: Int? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val expiryMinuteOfDay: Int? = null,
) {
    val expiryDate: LocalDate get() = LocalDate.ofEpochDay(expiryEpochDay)
    val expiryDateTime: LocalDateTime? get() = expiryMinuteOfDay?.let {
        expiryDate.atTime(LocalTime.of(it / 60, it % 60))
    }
}

@Serializable
enum class Category(val title: String) {
    FOOD("Food"), MEDICINE("Medicine"), COSMETICS("Cosmetics"),
    HOUSEHOLD("Household Products"), VEHICLE_INSURANCE("Vehicle Insurance"),
    HEALTH_INSURANCE("Health Insurance"), WARRANTY("Product Warranty"), OTHER("Other")
}

enum class ItemStatus { EXPIRED, EXPIRING_SOON, ACTIVE }
enum class ItemSort { EXPIRY_ASC, EXPIRY_DESC, NAME, CREATED_DESC }

fun ExpiryItem.status(today: LocalDate = LocalDate.now(), soonDays: Long = 30,
    now: LocalDateTime = LocalDateTime.now()): ItemStatus = when {
    expiryDateTime?.isBefore(now) == true -> ItemStatus.EXPIRED
    expiryDate.isBefore(today) -> ItemStatus.EXPIRED
    !expiryDate.isAfter(today.plusDays(soonDays)) -> ItemStatus.EXPIRING_SOON
    else -> ItemStatus.ACTIVE
}

fun newExpiryItem(name: String, category: Category, expiryDate: LocalDate): ExpiryItem {
    val now = Instant.now().toEpochMilli()
    return ExpiryItem(java.util.UUID.randomUUID().toString(), name.trim(), category,
        expiryEpochDay = expiryDate.toEpochDay(), createdAt = now, updatedAt = now)
}
