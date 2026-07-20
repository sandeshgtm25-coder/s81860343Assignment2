package com.example.myevents.network

import com.example.myevents.model.DashboardResponse
import com.example.myevents.model.LoginRequest
import com.example.myevents.model.LoginResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit definition for the NIT3213 API described in the assignment brief.
 * Base URL: https://nit3213api.onrender.com/
 */
interface ApiService {

    @POST("sydney/auth")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("dashboard/{keypass}")
    suspend fun getDashboard(@Path("keypass") keypass: String): DashboardResponse
}
