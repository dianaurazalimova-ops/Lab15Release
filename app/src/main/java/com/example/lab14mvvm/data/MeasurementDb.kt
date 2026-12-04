package com.example.lab14mvvm.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Measurement::class], version = 1, exportSchema = false)
abstract class MeasurementDb : RoomDatabase() {
    abstract fun measurementDao(): MeasurementDao
}
