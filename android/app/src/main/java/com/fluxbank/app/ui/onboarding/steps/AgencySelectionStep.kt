package com.fluxbank.app.ui.onboarding.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fluxbank.app.ui.components.AgencySelectableCard
import com.fluxbank.app.ui.components.FluxErrorBanner
import com.fluxbank.app.ui.components.FluxLoadingState
import com.fluxbank.app.ui.components.FluxPrimaryButton
import com.fluxbank.app.ui.components.FluxSecondaryButton
import com.fluxbank.app.ui.onboarding.OnboardingUiState

@Composable
fun AgencySelectionStep(
    state: OnboardingUiState,
    onAgencySelected: (String) -> Unit,
    onRetry: () -> Unit,
    onContinue: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        when {
            state.agenciesLoading -> {
                FluxLoadingState(message = "Loading available branches...")
            }

            state.agenciesError != null -> {
                FluxErrorBanner(message = state.agenciesError)
                Spacer(Modifier.height(12.dp))
                FluxSecondaryButton(text = "Try again", onClick = onRetry)
            }

            state.agencies.isEmpty() -> {
                FluxErrorBanner(message = "No active branches are available right now. Please try again in a moment.")
                Spacer(Modifier.height(12.dp))
                FluxSecondaryButton(text = "Reload branches", onClick = onRetry)
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(state.agencies, key = { it.code }) { agency ->
                        AgencySelectableCard(
                            agency = agency,
                            selected = state.selectedAgencyCode == agency.code,
                            onClick = { onAgencySelected(agency.code) }
                        )
                    }
                }
            }
        }

        if (state.agencyError != null && !state.agenciesLoading) {
            Spacer(Modifier.height(10.dp))
            FluxErrorBanner(message = state.agencyError)
        }

        if (state.submitError != null) {
            Spacer(Modifier.height(10.dp))
            FluxErrorBanner(message = state.submitError)
        }

        Spacer(Modifier.height(16.dp))
        FluxPrimaryButton(
            text = when {
                state.submitting -> "Creating your account..."
                state.selectedAgencyCode == null -> "Select a branch to continue"
                else -> "Continue"
            },
            onClick = onContinue,
            enabled = !state.agenciesLoading && state.agencies.isNotEmpty() && state.selectedAgencyCode != null && !state.submitting,
            loading = state.submitting
        )
    }
}
