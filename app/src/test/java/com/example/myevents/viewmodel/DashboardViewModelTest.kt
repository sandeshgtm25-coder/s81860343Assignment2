package com.example.myevents.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.myevents.model.EntityItem
import com.example.myevents.util.FakeDashboardRepository
import com.example.myevents.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val instantTaskRule = InstantTaskExecutorRule()

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun `blank keypass produces error state without calling repository`() {
        val repository = FakeDashboardRepository()
        val viewModel = DashboardViewModel(repository)

        viewModel.loadDashboard("")

        val state = viewModel.state.value
        assertTrue(state is DashboardUiState.Error)
        assertEquals(0, repository.dashboardCallCount)
    }

    @Test
    fun `successful load exposes entities in success state`() = runTest(dispatcherRule.testDispatcher) {
        val entity = EntityItem(id = "entity_0", values = linkedMapOf("name" to "Music Fest", "description" to "Fun"))
        val repository = FakeDashboardRepository(dashboardResult = Result.success(listOf(entity)))
        val viewModel = DashboardViewModel(repository)

        viewModel.loadDashboard("topic")
        dispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is DashboardUiState.Success)
        assertEquals(1, (state as DashboardUiState.Success).entities.size)
        assertEquals(1, repository.dashboardCallCount)
    }

    @Test
    fun `failed load exposes error state with message`() = runTest(dispatcherRule.testDispatcher) {
        val repository = FakeDashboardRepository(
            dashboardResult = Result.failure(Exception("Could not load dashboard"))
        )
        val viewModel = DashboardViewModel(repository)

        viewModel.loadDashboard("topic")
        dispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is DashboardUiState.Error)
        assertEquals("Could not load dashboard", (state as DashboardUiState.Error).message)
    }

    @Test
    fun `empty entity list is still treated as a success state`() = runTest(dispatcherRule.testDispatcher) {
        val repository = FakeDashboardRepository(dashboardResult = Result.success(emptyList()))
        val viewModel = DashboardViewModel(repository)

        viewModel.loadDashboard("topic")
        dispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is DashboardUiState.Success)
        assertTrue((state as DashboardUiState.Success).entities.isEmpty())
    }
}
