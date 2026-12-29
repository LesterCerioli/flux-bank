package com.fluxbank.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fluxbank.app.BuildConfig
import com.fluxbank.app.data.api.FluxApiClient
import com.fluxbank.app.data.model.OnboardingRequest
import com.fluxbank.app.data.repository.ApiResult
import com.fluxbank.app.data.repository.OnboardingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val repository: OnboardingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        loadAgencies()
    }

    fun onFullNameChange(value: String) = _uiState.update { it.copy(fullName = value, fullNameError = null, submitError = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, emailError = null, submitError = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, passwordError = null, submitError = null) }
    fun onAccountLabelChange(value: String) = _uiState.update { it.copy(accountLabel = value, accountLabelError = null, submitError = null) }

    fun onAgencySelected(code: String) = _uiState.update { it.copy(selectedAgencyCode = code, agencyError = null, submitError = null) }

    fun loadAgencies() {
        viewModelScope.launch {
            _uiState.update { it.copy(agenciesLoading = true, agenciesError = null) }
            when (val result = repository.loadAgencies()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(agenciesLoading = false, agencies = result.data, agenciesError = null)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(agenciesLoading = false, agenciesError = result.message)
                }
            }
        }
    }

    fun goToAgencySelection() {
        val current = _uiState.value
        val fullNameError = if (current.fullName.trim().length < 2) "Enter your full name" else null
        val emailError = if (!isValidEmail(current.email.trim())) "Enter a valid email address" else null
        val passwordError = if (current.password.length < 8) "Password must be at least 8 characters" else null
        if (fullNameError != null || emailError != null || passwordError != null) {
            _uiState.update { it.copy(fullNameError = fullNameError, emailError = emailError, passwordError = passwordError) }
            return
        }
        _uiState.update { it.copy(step = OnboardingStep.AgencySelection, submitError = null) }
        if (_uiState.value.agencies.isEmpty() && !_uiState.value.agenciesLoading) {
            loadAgencies()
        }
    }

    fun goToReview() {
        val current = _uiState.value
        val agencyCode = current.selectedAgencyCode
        if (agencyCode.isNullOrBlank()) {
            _uiState.update { it.copy(agencyError = "Select an agency to continue") }
            return
        }
        if (current.confirmation != null) {
            _uiState.update { it.copy(step = OnboardingStep.Review, agencyError = null, submitError = null) }
            return
        }
        if (current.submitting) return

        val request = OnboardingRequest(
            fullName = current.fullName.trim(),
            email = current.email.trim().lowercase(),
            password = current.password,
            locale = current.locale,
            agencyCode = agencyCode,
            accountLabel = current.accountLabel.trim().ifBlank { "Main Account" },
            currency = current.currency.trim().uppercase().ifBlank { "USD" }
        )
        // Move to review immediately (non-blocking) and create account asynchronously.
        _uiState.update { it.copy(step = OnboardingStep.Review, submitting = true, submitError = null, agencyError = null) }
        viewModelScope.launch {
            val result = repository.submitOnboarding(request)
            when (result) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(submitting = false, confirmation = result.data, submitError = null)
                }
                is ApiResult.Error -> _uiState.update {
                    val detail = listOfNotNull(result.code?.takeIf { c -> c.isNotBlank() }, result.statusCode?.let { s -> "HTTP $s" }).joinToString(" | ")
                    val base = when {
                        result.code == "agency_not_found" -> "Selected branch was not found. Please select another branch."
                        result.statusCode == 400 -> result.message
                        result.statusCode == 401 -> "Authentication failed. Check API credentials in .env and try again."
                        result.statusCode == 404 -> result.message
                        else -> result.message
                    }
                    val msg = if (detail.isBlank()) base else "$base [$detail]"
                    it.copy(submitting = false, submitError = msg)
                }
            }
        }
    }

    fun retrySubmit() {
        if (_uiState.value.confirmation != null || _uiState.value.submitting) return
        val current = _uiState.value
        val agencyCode = current.selectedAgencyCode ?: return
        val request = OnboardingRequest(
            fullName = current.fullName.trim(),
            email = current.email.trim().lowercase(),
            password = current.password,
            locale = current.locale,
            agencyCode = agencyCode,
            accountLabel = current.accountLabel.trim().ifBlank { "Main Account" },
            currency = current.currency.trim().uppercase().ifBlank { "USD" }
        )
        _uiState.update { it.copy(submitting = true, submitError = null) }
        viewModelScope.launch {
            when (val result = repository.submitOnboarding(request)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(submitting = false, confirmation = result.data, submitError = null)
                }
                is ApiResult.Error -> _uiState.update {
                    val detail = listOfNotNull(result.code?.takeIf { c -> c.isNotBlank() }, result.statusCode?.let { s -> "HTTP $s" }).joinToString(" | ")
                    val msg = if (detail.isBlank()) result.message else "${result.message} [$detail]"
                    it.copy(submitting = false, submitError = msg)
                }
            }
        }
    }

    fun back() {
        _uiState.update { state ->
            val previous = when (state.step) {
                OnboardingStep.PersonalInfo -> OnboardingStep.PersonalInfo
                OnboardingStep.AgencySelection -> OnboardingStep.PersonalInfo
                OnboardingStep.Review -> if (state.confirmation != null) OnboardingStep.Review else OnboardingStep.AgencySelection
                OnboardingStep.Success -> OnboardingStep.Success
            }
            state.copy(step = previous, submitError = null)
        }
    }

    fun confirmAndFinish() {
        if (_uiState.value.confirmation != null) {
            _uiState.update { it.copy(step = OnboardingStep.Success, submitError = null) }
        }
    }

    private fun isValidEmail(value: String): Boolean =
        value.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val client = FluxApiClient(
                    baseUrl = BuildConfig.FLUX_BASE_URL,
                    clientId = BuildConfig.FLUX_CLIENT_ID,
                    clientSecret = BuildConfig.FLUX_CLIENT_SECRET
                )
                return OnboardingViewModel(OnboardingRepository(client)) as T
            }
        }
    }
}
