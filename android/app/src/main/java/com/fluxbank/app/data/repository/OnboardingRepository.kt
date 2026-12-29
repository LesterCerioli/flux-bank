package com.fluxbank.app.data.repository

import com.fluxbank.app.data.api.FluxApiClient
import com.fluxbank.app.data.api.FluxApiException
import com.fluxbank.app.data.model.AccountResponse
import com.fluxbank.app.data.model.AgencyResponse
import com.fluxbank.app.data.model.OnboardingRequest
import com.fluxbank.app.data.model.OnboardingResponse

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: String? = null, val statusCode: Int? = null) : ApiResult<Nothing>()
}

data class OnboardingConfirmation(
    val onboarding: OnboardingResponse,
    val account: AccountResponse
)

class OnboardingRepository(
    private val api: FluxApiClient
) {
    suspend fun loadAgencies(): ApiResult<List<AgencyResponse>> = safeCall {
        api.listAgencies().filter { it.status.equals("active", ignoreCase = true) }
    }

    suspend fun submitOnboarding(request: OnboardingRequest): ApiResult<OnboardingConfirmation> {
        val onboarding = when (val r = safeCall { api.onboardCustomer(request) }) {
            is ApiResult.Success -> r.data
            is ApiResult.Error -> return ApiResult.Error("Create account failed: ${r.message}", r.code, r.statusCode)
        }
        val account = AccountResponse(
            accountNumber = onboarding.accountNumber,
            userEmail = onboarding.userEmail,
            agencyCode = onboarding.agencyCode,
            label = request.accountLabel,
            currency = request.currency
        )
        return ApiResult.Success(OnboardingConfirmation(onboarding = onboarding, account = account))
    }

    fun close() {
        api.close()
    }

    private suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> {
        return try {
            ApiResult.Success(block())
        } catch (e: FluxApiException) {
            ApiResult.Error(e.message, e.code, e.statusCode)
        } catch (e: Exception) {
            val message = e.message?.takeIf { it.isNotBlank() } ?: "Unexpected error. Please try again."
            ApiResult.Error("Network/request error: $message")
        }
    }
}
