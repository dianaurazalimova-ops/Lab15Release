package com.example.lab14mvvm

import com.example.lab14mvvm.data.*
import com.example.lab14mvvm.ui.MeasurementViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FakeRepo : MeasurementRepository {
    val content = MutableStateFlow<List<Measurement>>(emptyList())
    var failInsert = false
    var failObserve = false
    override fun observe(): Flow<List<Measurement>> = if (failObserve) flow { throw IllegalStateException("Ошибка чтения") } else content
    override suspend fun insert(dbm: Double) {
        if (failInsert) throw IllegalStateException("Ошибка записи")
        content.value = content.value + Measurement(id = content.value.size.toLong() + 1L, dbm = dbm)
    }
    override suspend fun update(measurement: Measurement) { content.value = content.value.map { if (it.id == measurement.id) measurement else it } }
    override suspend fun delete(measurement: Measurement) { content.value = content.value.filterNot { it.id == measurement.id } }
    override suspend fun stats(): MeasurementStats = MeasurementStats(content.value.size, null, null, null)
}

@OptIn(ExperimentalCoroutinesApi::class)
class MeasurementViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun teardown() { Dispatchers.resetMain() }

    @Test fun initialStateEmptyAfterLoading() = runTest(dispatcher) {
        val vm = MeasurementViewModel(FakeRepo()); advanceUntilIdle()
        assertFalse(vm.state.value.loading); assertEquals(0, vm.state.value.measurements.size)
    }
    @Test fun addAppearsInState() = runTest(dispatcher) {
        val vm = MeasurementViewModel(FakeRepo()); advanceUntilIdle()
        vm.onAdd("-70.5"); advanceUntilIdle()
        assertEquals(1, vm.state.value.measurements.size)
        assertEquals(-70.5, vm.state.value.visible.first().dbm, 1e-6)
    }
    @Test fun repositoryErrorAppearsInUiState() = runTest(dispatcher) {
        val repo = FakeRepo().also { it.failInsert = true }
        val vm = MeasurementViewModel(repo); advanceUntilIdle()
        vm.onAdd("-67"); advanceUntilIdle()
        assertTrue(vm.state.value.error!!.contains("Ошибка записи"))
    }
    @Test fun invalidNumberShowsError() = runTest(dispatcher) {
        val vm = MeasurementViewModel(FakeRepo()); advanceUntilIdle()
        vm.onAdd("abc"); assertNotNull(vm.state.value.error)
    }
}
