package com.fluxbank.app.ui.onboarding

import com.fluxbank.app.data.model.AgencyResponse
import com.fluxbank.app.data.repository.OnboardingConfirmation

enum class OnboardingStep(val title: String, val subtitle: String) {
    PersonalInfo("Your details", "Tell us a bit about you"),
    AgencySelection("Choose your branch", "Select the agency for your account"),
    Review("Review & open", "Confirm your details and open your account"),
    Success("Account ready", "Welcome to Flux Bank")
}

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.PersonalInfo,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val locale: String = "en",
    val accountLabel: String = "Main Account",
    val currency: String = "USD",
    val agencies: List<AgencyResponse> = emptyList(),
    val selectedAgencyCode: String? = null,
    val agenciesLoading: Boolean = false,
    val agenciesError: String? = null,
    val submitting: Boolean = false,
    val submitError: String? = null,
    val confirmation: OnboardingConfirmation? = null,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val agencyError: String? = null,
    val accountLabelError: String? = null
) {
    val selectedAgency: AgencyResponse?
        get() = agencies.firstOrNull { it.code == selectedAgencyCode }

    val canGoBack: Boolean
        get() = step != OnboardingStep.PersonalInfo && step != OnboardingStep.Success

    val progress: Float
        get() = when (step) {
            OnboardingStep.PersonalInfo -> 0.33f
            OnboardingStep.AgencySelection -> 0.66f
            OnboardingStep.Review -> 1f
            OnboardingStep.Success -> 1f
        }
}
