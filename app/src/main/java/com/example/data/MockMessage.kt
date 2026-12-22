package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mock_messages")
data class MockMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val recipientPhone: String,
    val companyName: String,
    val messageBody: String,
    val categoryKey: String = MessageCategory.NOTICE.key,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val category: MessageCategory
        get() = MessageCategory.fromKey(categoryKey)
}
