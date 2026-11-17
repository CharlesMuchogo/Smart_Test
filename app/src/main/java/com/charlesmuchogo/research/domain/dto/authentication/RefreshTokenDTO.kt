package com.charlesmuchogo.research.domain.dto.authentication

import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String,
)

@Serializable
data class RefreshTokenResponse(
    val token: String,
    val refreshToken: String,
)
