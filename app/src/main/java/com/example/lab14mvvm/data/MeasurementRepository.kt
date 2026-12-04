package com.example.lab14mvvm.data

import kotlinx.coroutines.flow.Flow

interface MeasurementRepository {
    fun observe(): Flow<List<Measurement>>
    suspend fun insert(dbm: Double)
    suspend fun update(measurement: Measurement)
    suspend fun delete(measurement: Measurement)
    suspend fun stats(): MeasurementStats
}

data class MeasurementStats(
    val count: Int,
    val minimum: Double?,
    val average: Double?,
    val maximum: Double?
)

/** Чистая функция статистики, использованная в ЛР14 и сохранённая в релизном проекте. */
fun computeStats(measurements: List<Measurement>): MeasurementStats {
    if (measurements.isEmpty()) {
        return MeasurementStats(0, null, null, null)
    }
    val values = measurements.map { it.dbm }
    return MeasurementStats(
        count = values.size,
        minimum = values.minOrNull(),
        average = values.average(),
        maximum = values.maxOrNull()
    )
}

class RoomMeasurementRepository(private val dao: MeasurementDao) : MeasurementRepository {
    override fun observe(): Flow<List<Measurement>> = dao.observeAll()
    override suspend fun insert(dbm: Double) { dao.insert(Measurement(dbm = dbm)) }
    override suspend fun update(measurement: Measurement) = dao.update(measurement)
    override suspend fun delete(measurement: Measurement) = dao.delete(measurement)
    override suspend fun stats(): MeasurementStats = computeStats(dao.allOnce())
}
