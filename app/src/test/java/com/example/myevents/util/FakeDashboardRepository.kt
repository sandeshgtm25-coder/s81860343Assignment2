package com.example.myevents.util

import com.example.myevents.model.EntityItem
import com.example.myevents.repository.DashboardRepository

/**
 * Simple test double for [DashboardRepository] that returns pre-canned
 * results, avoiding the need for a mocking framework in ViewModel tests.
 */
class FakeDashboardRepository(
    private val loginResult: Result<String> = Result.success("topic"),
    private val dashboardResult: Result<List<EntityItem>> = Result.success(emptyList())
) : DashboardRepository {

    var loginCallCount = 0
        private set
    var dashboardCallCount = 0
        private set

    /** Credentials most recently passed to [login], for verifying trimming etc. */
    var lastLoginUsername: String? = null
        private set
    var lastLoginPassword: String? = null
        private set

    override suspend fun login(username: String, password: String): Result<String> {
        loginCallCount++
        lastLoginUsername = username
        lastLoginPassword = password
        return loginResult
    }

    override suspend fun getDashboard(keypass: String): Result<List<EntityItem>> {
        dashboardCallCount++
        return dashboardResult
    }
}
