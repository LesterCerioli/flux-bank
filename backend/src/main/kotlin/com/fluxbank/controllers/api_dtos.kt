package com.fluxbank.controllers

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorResponse(val error: String, val message: String)

@Serializable
data class AgencyRequest(
    val code: String = "",
    val name: String = "",
    val country: String = "US",
    val city: String? = null
)

@Serializable
data class AgencyResponse(
    val code: String,
    val name: String,
    val country: String,
    val city: String? = null,
    val status: String
)

@Serializable
data class CreateAccountRequest(
    val userEmail: String = "",
    val agencyCode: String = "",
    val label: String = "",
    val currency: String = "USD"
)

@Serializable
data class AccountResponse(
    val accountNumber: String,
    val userEmail: String,
    val agencyCode: String? = null,
    val label: String,
    val currency: String
)

@Serializable
data class OnboardingRequest(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val locale: String = "en",
    val agencyCode: String = "",
    val accountLabel: String = "Main Account",
    val currency: String = "USD"
)

@Serializable
data class OnboardingResponse(
    val userEmail: String,
    val accountNumber: String,
    val agencyCode: String,
    val status: String
)

@Serializable
data class CustomerStatusRequest(val status: String = "")

@Serializable
data class CustomerResponse(
    val userEmail: String,
    val accountNumber: String,
    val agencyCode: String,
    val status: String
)

@Serializable
data class CustomerLoginRequest(
    val agencyCode: String = "",
    val accountNumber: String = "",
    val password: String = ""
)

@Serializable
data class CustomerLoginResponse(
    val authenticated: Boolean,
    val message: String,
    val userEmail: String,
    val accountNumber: String,
    val agencyCode: String
)

@Serializable
data class ChangePasswordRequest(
    val old_password: String = "",
    val new_password: String = ""
)

@Serializable
data class ResetPasswordRequest(
    val new_password: String = ""
)

