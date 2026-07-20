package com.example.myevents.model

/**
 * Request body sent to POST /sydney/auth
 */
data class LoginRequest(
    val username: String,
    val password: String
)

/**
 * Response body returned by POST /sydney/auth on success.
 */
data class LoginResponse(
    val keypass: String
)
