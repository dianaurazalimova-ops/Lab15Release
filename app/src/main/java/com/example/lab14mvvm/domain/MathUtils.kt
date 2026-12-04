package com.example.lab14mvvm.domain

import com.example.lab14mvvm.data.Measurement
import com.example.lab14mvvm.data.MeasurementStats
import kotlin.math.log10
import kotlin.math.pow

fun dbmToMw(dbm: Double): Double = 10.0.pow(dbm / 10.0)
fun mwToDbm(mw: Double): Double {
    require(mw > 0.0 && mw.isFinite()) { "Мощность должна быть положительной" }
    return 10.0 * log10(mw)
}
fun fsplDb(distanceKm: Double, frequencyMHz: Double): Double {
    require(distanceKm > 0.0 && frequencyMHz > 0.0) { "d и f должны быть больше нуля" }
    return 32.44 + 20.0 * log10(distanceKm) + 20.0 * log10(frequencyMHz)
}
fun bandName(mhz: Int): String = when (mhz) {
    in 2400 until 2500 -> "2.4 GHz"
    in 5150 until 5900 -> "5 GHz"
    in 5925..7125 -> "6 GHz"
    else -> "Другое"
}
fun filterWeak(items: List<Measurement>, threshold: Double): List<Measurement> =
    items.filter { it.dbm < threshold }
fun averageDbm(items: List<Measurement>): Double? = items.map { it.dbm }.average().takeUnless { it.isNaN() }
fun computeStats(items: List<Measurement>): MeasurementStats = MeasurementStats(
    items.size, items.minOfOrNull { it.dbm }, averageDbm(items), items.maxOfOrNull { it.dbm }
)
