package com.example.myevents.repository

import com.example.myevents.model.LoginRequest
import com.example.myevents.network.ApiService
import retrofit2.HttpException
import java.io.IOException

/** Shared login implementation used by every [DashboardRepository] variant — auth always hits the real API. */
internal suspend fun performLogin(apiService: ApiService, username: String, password: String): Result<String> {
    return try {
        val response = apiService.login(LoginRequest(username.trim(), password.trim()))
        Result.success(response.keypass)
    } catch (e: IOException) {
        Result.failure(Exception("No internet connection. Please check your network and try again."))
    } catch (e: HttpException) {
        Result.failure(Exception("Invalid login credentials"))
    } catch (e: Exception) {
        Result.failure(Exception("Something went wrong. Please try again."))
    }
}
