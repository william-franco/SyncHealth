package br.com.williamfranco.synchealthapp.src.features.steps.view_models

import br.com.williamfranco.synchealth.core.models.DaySteps
import br.com.williamfranco.synchealthapp.src.features.steps.repositories.StepsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class StepsViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadSteps_populatesUiState() = runTest {
        val fakeRepo = FakeStepsRepository()
        val viewModel = StepsViewModelImpl(fakeRepo)
        viewModel.loadSteps()
        assertEquals(5000, viewModel.uiState.value.todaySteps)
        assertEquals(10000, viewModel.uiState.value.goal)
    }
}

private class FakeStepsRepository : StepsRepository {
    override val todaySteps = MutableStateFlow(5000)
    override val stepsGoal = MutableStateFlow(10_000)

    override suspend fun loadToday() = Unit
    override suspend fun addSteps(count: Int) = Unit
    override suspend fun updateGoal(target: Int) = Unit
    override suspend fun getWeeklyHistory(): List<DaySteps> = listOf(DaySteps("2026-01-01", 5000))
    override suspend fun getMonthlyHistory(): List<DaySteps> = emptyList()
    override suspend fun applyRemoteEntry(entry: br.com.williamfranco.synchealth.core.models.StepEntry) = Unit
    override suspend fun applyRemoteGoals(goals: br.com.williamfranco.synchealth.core.models.DailyGoals) = Unit
    override suspend fun currentState() = br.com.williamfranco.synchealth.core.models.StepsState(10_000, 5000, 0L)
}
