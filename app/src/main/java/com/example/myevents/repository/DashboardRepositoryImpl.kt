package com.example.myevents.repository

import com.example.myevents.model.EntityItem
import com.example.myevents.model.toEntityItems
import com.example.myevents.network.ApiService
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/**
 * Concrete [DashboardRepository] backed by Retrofit. All network calls are
 * wrapped so that IOException (no connectivity), HttpException (non-2xx
 * response) and any other unexpected exception are captured and surfaced
 * through [Result] rather than propagating as an unhandled crash.
 */
class DashboardRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : DashboardRepository {

    override suspend fun login(username: String, password: String): Result<String> =
        performLogin(apiService, username, password)

    override suspend fun getDashboard(keypass: String): Result<List<EntityItem>> {
        return try {
            val response = apiService.getDashboard(keypass)
            Result.success(response.toEntityItems())
        } catch (e: IOException) {
            Result.failure(Exception("No internet connection. Please check your network and try again."))
        } catch (e: HttpException) {
            Result.failure(Exception("Could not load dashboard (HTTP ${e.code()})."))
        } catch (e: Exception) {
            Result.failure(Exception("Something went wrong. Please try again."))
        }
    }
}
