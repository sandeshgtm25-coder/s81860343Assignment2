package com.example.myevents.repository

import com.example.myevents.model.DashboardResponse
import com.example.myevents.model.LoginResponse
import com.example.myevents.network.ApiService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardRepositoryImplTest {

    private lateinit var apiService: ApiService
    private lateinit var repository: DashboardRepositoryImpl

    @Before
    fun setUp() {
        apiService = mock()
        repository = DashboardRepositoryImpl(apiService)
    }

    @Test
    fun `login success returns keypass`() = runTest {
        whenever(apiService.login(org.mockito.kotlin.any())).thenReturn(LoginResponse("planets"))

        val result = repository.login("Sandesh", "s1234567")

        assertTrue(result.isSuccess)
        assertEquals("planets", result.getOrNull())
    }

    @Test
    fun `login IOException maps to no internet failure`() = runTest {
        whenever(apiService.login(org.mockito.kotlin.any())).thenAnswer { throw IOException("no network") }

        val result = repository.login("Sandesh", "s1234567")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("internet") == true)
    }

    @Test
    fun `login HttpException maps to invalid credentials failure`() = runTest {
        val httpException = HttpException(
            Response.error<Any>(401, "".toResponseBody("application/json".toMediaTypeOrNull()))
        )
        whenever(apiService.login(org.mockito.kotlin.any())).thenAnswer { throw httpException }

        val result = repository.login("Sandesh", "wrong")

        assertTrue(result.isFailure)
        assertEquals("Invalid login credentials", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getDashboard success maps raw entities into EntityItem list excluding nothing`() = runTest {
        val raw = listOf(
            mapOf("name" to "Music Fest", "location" to "Melbourne", "description" to "A great night out")
        )
        whenever(apiService.getDashboard("topic")).thenReturn(DashboardResponse(entities = raw, entityTotal = 1))

        val result = repository.getDashboard("topic")

        assertTrue(result.isSuccess)
        val items = result.getOrNull()!!
        assertEquals(1, items.size)
        assertEquals("Music Fest", items[0].values["name"])
        assertEquals("A great night out", items[0].description)
        assertEquals(2, items[0].summaryEntries().size)
    }

    @Test
    fun `getDashboard renders whole numbers without scientific notation`() = runTest {
        val raw = listOf(
            mapOf("name" to "English", "speakers" to 1.452E9, "rating" to 4.5, "description" to "Lingua franca")
        )
        whenever(apiService.getDashboard("topic")).thenReturn(DashboardResponse(entities = raw, entityTotal = 1))

        val result = repository.getDashboard("topic")

        val items = result.getOrNull()!!
        assertEquals("1452000000", items[0].values["speakers"])
        assertEquals("4.5", items[0].values["rating"])
    }

    @Test
    fun `getDashboard empty entity list returns empty success list`() = runTest {
        whenever(apiService.getDashboard("topic")).thenReturn(DashboardResponse(entities = emptyList(), entityTotal = 0))

        val result = repository.getDashboard("topic")

        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()!!.isEmpty())
    }

    @Test
    fun `getDashboard IOException maps to no internet failure`() = runTest {
        whenever(apiService.getDashboard("topic")).thenAnswer { throw IOException("no network") }

        val result = repository.getDashboard("topic")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("internet") == true)
    }

    @Test
    fun `getDashboard HttpException maps to descriptive failure with status code`() = runTest {
        val httpException = HttpException(
            Response.error<Any>(500, "".toResponseBody("application/json".toMediaTypeOrNull()))
        )
        whenever(apiService.getDashboard("topic")).thenAnswer { throw httpException }

        val result = repository.getDashboard("topic")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("500") == true)
    }
}
