package com.example.myevents.repository

import android.content.Context
import android.content.res.AssetManager
import com.example.myevents.network.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.ByteArrayInputStream

@OptIn(ExperimentalCoroutinesApi::class)
class SampleEventsRepositoryTest {

    @Test
    fun `getDashboard parses bundled sample events asset`() = runTest {
        val json = """
            {"entities":[
                {"title":"Test Event","category":"Music","imageUrl":"https://example.com/a.jpg"}
            ],"entityTotal":1}
        """.trimIndent()
        val assetManager = mock<AssetManager>()
        whenever(assetManager.open("sample_events.json")).thenReturn(ByteArrayInputStream(json.toByteArray()))
        val context = mock<Context>()
        whenever(context.assets).thenReturn(assetManager)

        val repository = SampleEventsRepository(apiService = mock<ApiService>(), gson = Gson(), context = context)

        val result = repository.getDashboard("ignored-keypass")

        assertTrue(result.isSuccess)
        val items = result.getOrNull()!!
        assertEquals(1, items.size)
        assertEquals("Test Event", items[0].values["title"])
        assertEquals("https://example.com/a.jpg", items[0].imageUrl)
    }

    @Test
    fun `getDashboard failure when asset is missing is surfaced as readable error`() = runTest {
        val assetManager = mock<AssetManager>()
        whenever(assetManager.open("sample_events.json")).thenAnswer { throw java.io.IOException("not found") }
        val context = mock<Context>()
        whenever(context.assets).thenReturn(assetManager)

        val repository = SampleEventsRepository(apiService = mock<ApiService>(), gson = Gson(), context = context)

        val result = repository.getDashboard("ignored-keypass")

        assertTrue(result.isFailure)
    }
}
