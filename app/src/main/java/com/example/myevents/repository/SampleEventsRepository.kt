package com.example.myevents.repository

import android.content.Context
import com.example.myevents.model.DashboardResponse
import com.example.myevents.model.EntityItem
import com.example.myevents.model.toEntityItems
import com.example.myevents.network.ApiService
import com.example.myevents.utils.Constants
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * [DashboardRepository] variant used while [Constants.USE_BUNDLED_SAMPLE_EVENTS] is on: login
 * still authenticates against the real NIT3213 API, but the dashboard is populated from the
 * curated events bundled at assets/[Constants.SAMPLE_EVENTS_ASSET] instead of the live
 * GET /dashboard/{keypass} response (whose actual shape depends on the class's assigned topic
 * and isn't guaranteed to look like real events).
 */
class SampleEventsRepository @Inject constructor(
    private val apiService: ApiService,
    private val gson: Gson,
    @ApplicationContext private val context: Context
) : DashboardRepository {

    override suspend fun login(username: String, password: String): Result<String> =
        performLogin(apiService, username, password)

    override suspend fun getDashboard(keypass: String): Result<List<EntityItem>> =
        withContext(Dispatchers.IO) {
            try {
                val json = context.assets.open(Constants.SAMPLE_EVENTS_ASSET)
                    .bufferedReader()
                    .use { it.readText() }
                val response = gson.fromJson(json, DashboardResponse::class.java)
                Result.success(response.toEntityItems())
            } catch (e: Exception) {
                Result.failure(Exception("Something went wrong. Please try again."))
            }
        }
}
