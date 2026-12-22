package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MockMessageDao {
    @Query("SELECT * FROM mock_messages ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<MockMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: MockMessage): Long

    @Update
    suspend fun update(message: MockMessage)

    @Query("DELETE FROM mock_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM mock_messages")
    suspend fun count(): Int
}
