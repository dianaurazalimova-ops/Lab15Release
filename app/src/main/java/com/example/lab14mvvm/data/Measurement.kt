package com.example.lab14mvvm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "measurements")
data class Measurement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dbm: Double,
    val timestamp: Long = System.currentTimeMillis()
)
