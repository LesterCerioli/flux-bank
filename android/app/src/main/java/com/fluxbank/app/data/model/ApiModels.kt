package com.fluxbank.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GenerateTokenRequest(
    @SerialName("client_id") val clientId: String,
    val secret: String
)

@Serializable
data class GenerateTokenResponse(
    val token: String = "",
    @SerialName("client_id") val clientId: String = "",
    @SerialName("expires_at") val expiresAt: String = ""
)

@Serializable
data class AgencyResponse(
    val code: String = "",
    val name: String = "",
    val country: String = "US",
    val city: String? = null,
    val status: String = "active"
)

@Serializable
data class OnboardingRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val locale: String = "en",
    val agencyCode: String,
    val accountLabel: String = "Main Account",
    val currency: String = "USD"
)

@Serializable
data class OnboardingResponse(
    val userEmail: String = "",
    val accountNumber: String = "",
    val agencyCode: String = "",
    val status: String = ""
)

@Serializable
data class AccountResponse(
    val accountNumber: String = "",
    val userEmail: String = "",
    val agencyCode: String? = null,
    val label: String = "",
    val currency: String = "USD"
)

@Serializable
data class ApiErrorResponse(
    val error: String? = null,
    val message: String? = null
)
