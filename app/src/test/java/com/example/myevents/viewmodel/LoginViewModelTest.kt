package com.example.myevents.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.myevents.util.FakeDashboardRepository
import com.example.myevents.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val instantTaskRule = InstantTaskExecutorRule()

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun `blank first name produces validation error and does not call repository`() {
        val repository = FakeDashboardRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.login(
            firstName = "",
            studentId = "s1234567"
        )

        assertEquals(
            "First name cannot be empty",
            viewModel.validationState.value?.firstNameError
        )

        assertFalse(
            viewModel.validationState.value?.isValid ?: true
        )

        assertEquals(
            0,
            repository.loginCallCount
        )
    }

    @Test
    fun `student id without lowercase s produces validation error`() {
        val repository = FakeDashboardRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.login(
            firstName = "Sandesh",
            studentId = "1234567"
        )

        assertEquals(
            "Student ID must match format s1234567",
            viewModel.validationState.value?.studentIdError
        )

        assertFalse(
            viewModel.validationState.value?.isValid ?: true
        )

        assertEquals(
            0,
            repository.loginCallCount
        )
    }

    @Test
    fun `student id with too few digits fails validation`() {
        val repository = FakeDashboardRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.login(
            firstName = "Sandesh",
            studentId = "s123"
        )

        assertEquals(
            "Student ID must match format s1234567",
            viewModel.validationState.value?.studentIdError
        )

        assertFalse(
            viewModel.validationState.value?.isValid ?: true
        )

        assertEquals(
            0,
            repository.loginCallCount
        )
    }

    @Test
    fun `student id with eight digits fails validation`() {
        val repository = FakeDashboardRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.login(
            firstName = "Sandesh",
            studentId = "s12345678"
        )

        assertEquals(
            "Student ID must match format s1234567",
            viewModel.validationState.value?.studentIdError
        )

        assertFalse(
            viewModel.validationState.value?.isValid ?: true
        )

        assertEquals(
            0,
            repository.loginCallCount
        )
    }

    @Test
    fun `valid credentials and successful login expose keypass in success state`() =
        runTest(dispatcherRule.testDispatcher) {
            val repository = FakeDashboardRepository(
                loginResult = Result.success("planets")
            )

            val viewModel = LoginViewModel(repository)

            viewModel.login(
                firstName = "Sandesh",
                studentId = "s1234567"
            )

            dispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(
                LoginUiState.Success("planets"),
                viewModel.state.value
            )

            assertEquals(
                1,
                repository.loginCallCount
            )
        }

    @Test
    fun `valid credentials and failed login expose error state`() =
        runTest(dispatcherRule.testDispatcher) {
            val repository = FakeDashboardRepository(
                loginResult = Result.failure(
                    Exception("Invalid login credentials")
                )
            )

            val viewModel = LoginViewModel(repository)

            viewModel.login(
                firstName = "Sandesh",
                studentId = "s1234567"
            )

            dispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

            val state = viewModel.state.value

            assertTrue(
                state is LoginUiState.Error
            )

            assertEquals(
                "Invalid login credentials",
                (state as LoginUiState.Error).message
            )

            assertEquals(
                1,
                repository.loginCallCount
            )
        }

    @Test
    fun `login trims whitespace before sending credentials to repository`() =
        runTest(dispatcherRule.testDispatcher) {
            val repository = FakeDashboardRepository(
                loginResult = Result.success("topic")
            )

            val viewModel = LoginViewModel(repository)

            viewModel.login(
                firstName = "  Sandesh  ",
                studentId = "  s1234567  "
            )

            dispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(
                LoginUiState.Success("topic"),
                viewModel.state.value
            )

            assertEquals(
                1,
                repository.loginCallCount
            )

            assertEquals(
                "s1234567",
                repository.lastLoginUsername
            )

            assertEquals(
                "Sandesh",
                repository.lastLoginPassword
            )
        }

    @Test
    fun `blank student id produces validation error`() {
        val repository = FakeDashboardRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.login(
            firstName = "Sandesh",
            studentId = ""
        )

        assertEquals(
            "Student ID cannot be empty",
            viewModel.validationState.value?.studentIdError
        )

        assertFalse(
            viewModel.validationState.value?.isValid ?: true
        )

        assertEquals(
            0,
            repository.loginCallCount
        )
    }

    @Test
    fun `valid credentials set validation state to valid`() =
        runTest(dispatcherRule.testDispatcher) {
            val repository = FakeDashboardRepository(
                loginResult = Result.success("planets")
            )

            val viewModel = LoginViewModel(repository)

            viewModel.login(
                firstName = "Sandesh",
                studentId = "s1234567"
            )

            dispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

            assertTrue(
                viewModel.validationState.value?.isValid ?: false
            )

            assertEquals(
                null,
                viewModel.validationState.value?.firstNameError
            )

            assertEquals(
                null,
                viewModel.validationState.value?.studentIdError
            )
        }
}