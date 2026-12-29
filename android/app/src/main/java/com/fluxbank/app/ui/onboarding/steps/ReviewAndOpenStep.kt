package com.fluxbank.app.ui.onboarding.steps

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluxbank.app.ui.components.FluxErrorBanner
import com.fluxbank.app.ui.components.FluxPrimaryButton
import com.fluxbank.app.ui.components.FluxSectionCard
import com.fluxbank.app.ui.components.FluxTextField
import com.fluxbank.app.ui.onboarding.OnboardingUiState
import com.fluxbank.app.ui.theme.PrimaryText
import com.fluxbank.app.ui.theme.SecondaryText

@Composable
fun ReviewAndOpenStep(
    state: OnboardingUiState,
    onAccountLabelChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val confirmation = state.confirmation
    val accountNumber = confirmation?.account?.accountNumber?.ifBlank { confirmation.onboarding.accountNumber }
    val agencyCode = confirmation?.account?.agencyCode ?: confirmation?.onboarding?.agencyCode ?: (state.selectedAgencyCode ?: "-")

    Column(modifier = Modifier.fillMaxWidth()) {
        FluxSectionCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Account number", color = SecondaryText, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                if (accountNumber != null) {
                    Text(accountNumber, color = PrimaryText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Use this number to log in to your account.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                } else if (state.submitting) {
                    Text("Generating your account number...", color = PrimaryText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("We are creating your account now. This takes a moment.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                } else {
                    Text("Not generated yet", color = PrimaryText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Account creation did not finish. You can try again below.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        FluxSectionCard {
            Column {
                ReviewRow(label = "Full name", value = state.fullName.trim())
                ReviewRow(label = "Email", value = state.email.trim())
                ReviewRow(label = "Branch", value = state.selectedAgency?.let { "${it.name} (${it.code})" } ?: agencyCode)
                ReviewRow(label = "Currency", value = state.currency)
            }
        }
        Spacer(Modifier.height(16.dp))
        FluxSectionCard {
            Column {
                Text("Account details", color = PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(12.dp))
                FluxTextField(
                    value = state.accountLabel,
                    onValueChange = onAccountLabelChange,
                    label = "Account label",
                    placeholder = "Main Account",
                    error = state.accountLabelError
                )
                Spacer(Modifier.height(8.dp))
                Text("Your account will be linked to the selected branch. Keep your account number safe.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
        if (state.submitError != null) {
            Spacer(Modifier.height(14.dp))
            FluxErrorBanner(message = state.submitError)
        }
        Spacer(Modifier.height(24.dp))
        FluxPrimaryButton(
            text = when {
                confirmation != null -> "Continue to confirmation"
                state.submitting -> "Creating your account..."
                else -> "Try again"
            },
            onClick = onSubmit,
            loading = state.submitting,
            enabled = !state.submitting
        )
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, color = SecondaryText, fontSize = 13.sp, modifier = Modifier.width(92.dp))
        Text(value, color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
