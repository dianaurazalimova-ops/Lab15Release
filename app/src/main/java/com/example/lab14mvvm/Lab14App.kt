package com.example.lab14mvvm

import android.app.Application
import androidx.room.Room
import com.example.lab14mvvm.data.MeasurementDb
import com.example.lab14mvvm.data.MeasurementRepository
import com.example.lab14mvvm.data.RoomMeasurementRepository

class Lab14App : Application() {
    private val database by lazy { Room.databaseBuilder(this, MeasurementDb::class.java, "measurements.db").build() }
    val repo: MeasurementRepository by lazy { RoomMeasurementRepository(database.measurementDao()) }
}
