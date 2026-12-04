package com.example.lab14mvvm

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.lab14mvvm.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MeasurementDaoTest {
    private lateinit var db: MeasurementDb
    private lateinit var dao: MeasurementDao
    @Before fun createDb() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), MeasurementDb::class.java)
            .allowMainThreadQueries().build()
        dao = db.measurementDao()
    }
    @After fun closeDb() { db.close() }
    @Test fun threeInsertsObservedAndAggregateAverage() = runBlocking {
        dao.insert(Measurement(dbm = -50.0))
        dao.insert(Measurement(dbm = -60.0))
        dao.insert(Measurement(dbm = -70.0))
        assertEquals(3, dao.observeAll().first().size)
        assertEquals(-60.0, dao.averageValue()!!, 1e-6)
    }
    @Test fun deletionChangesCount() = runBlocking {
        val id = dao.insert(Measurement(dbm = -75.0))
        dao.delete(Measurement(id = id, dbm = -75.0))
        assertEquals(0, dao.observeAll().first().size)
    }
}
