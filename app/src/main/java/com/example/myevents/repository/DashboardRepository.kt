package com.example.myevents.repository

import com.example.myevents.model.EntityItem

/**
 * Abstraction over the NIT3213 API used by the Login and Dashboard ViewModels.
 * Both operations return a [Result] so callers can uniformly handle success
 * and failure without throwing.
 */
interface DashboardRepository {

    /** Authenticates the given First Name / Student ID pair. Returns the keypass on success. */
    suspend fun login(username: String, password: String): Result<String>

    /** Fetches the list of dashboard entities associated with [keypass]. */
    suspend fun getDashboard(keypass: String): Result<List<EntityItem>>
}
