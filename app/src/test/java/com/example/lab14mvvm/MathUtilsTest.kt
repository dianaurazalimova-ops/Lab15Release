package com.example.lab14mvvm

import com.example.lab14mvvm.data.Measurement
import com.example.lab14mvvm.domain.*
import org.junit.Assert.*
import org.junit.Test

class MathUtilsTest {
    @Test fun zeroDbmIsOneMilliwatt() = assertEquals(1.0, dbmToMw(0.0), 1e-6)
    @Test fun minusThirtyDbmIsMicrowatt() = assertEquals(0.001, dbmToMw(-30.0), 1e-6)
    @Test fun oneMilliwattIsZeroDbm() = assertEquals(0.0, mwToDbm(1.0), 1e-6)
    @Test fun fsplAtOneKm2400MHz() = assertEquals(100.04422483, fsplDb(1.0, 2400.0), 1e-6)
    @Test fun bandBoundaries() {
        assertEquals("2.4 GHz", bandName(2400)); assertEquals("Другое", bandName(2500))
        assertEquals("5 GHz", bandName(5150)); assertEquals("6 GHz", bandName(5925))
    }
    @Test fun weakSignalStrictBoundary() {
        val xs = listOf(Measurement(dbm = -80.0), Measurement(dbm = -81.0), Measurement(dbm = -60.0))
        assertEquals(1, filterWeak(xs, -80.0).size)
        assertEquals(-81.0, filterWeak(xs, -80.0).first().dbm, 1e-6)
    }
    @Test fun meanAndStats() {
        val xs = listOf(Measurement(dbm = -60.0), Measurement(dbm = -80.0), Measurement(dbm = -70.0))
        assertEquals(-70.0, averageDbm(xs)!!, 1e-6)
        assertEquals(3, computeStats(xs).count)
    }
    @Test(expected = IllegalArgumentException::class) fun zeroDistanceForbidden() { fsplDb(0.0, 2400.0) }
}
