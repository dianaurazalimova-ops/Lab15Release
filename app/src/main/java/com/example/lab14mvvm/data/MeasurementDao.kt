package com.example.lab14mvvm.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MeasurementDao {
    @Query("SELECT * FROM measurements ORDER BY timestamp DESC, id DESC")
    fun observeAll(): Flow<List<Measurement>>

    @Insert
    suspend fun insert(item: Measurement): Long

    @Update
    suspend fun update(item: Measurement)

    @Delete
    suspend fun delete(item: Measurement)

    @Query("SELECT AVG(dbm) FROM measurements")
    suspend fun averageValue(): Double?

    @Query("SELECT * FROM measurements ORDER BY timestamp DESC, id DESC")
    suspend fun allOnce(): List<Measurement>
}
