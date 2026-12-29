package com.fluxbank.app.ui.onboarding.steps

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fluxbank.app.ui.components.FluxInlineNote
import com.fluxbank.app.ui.components.FluxPrimaryButton
import com.fluxbank.app.ui.components.FluxSectionCard
import com.fluxbank.app.ui.components.FluxTextField
import com.fluxbank.app.ui.onboarding.OnboardingUiState

@Composable
fun PersonalInfoStep(
    state: OnboardingUiState,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        FluxSectionCard {
            Column {
                FluxTextField(
                    value = state.fullName,
                    onValueChange = onFullNameChange,
                    label = "Full name",
                    placeholder = "Your full name",
                    error = state.fullNameError,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
                Spacer(Modifier.height(14.dp))
                FluxTextField(
                    value = state.email,
                    onValueChange = onEmailChange,
                    label = "Email address",
                    placeholder = "you@example.com",
                    error = state.emailError,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
                Spacer(Modifier.height(14.dp))
                FluxTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    label = "Create a password",
                    placeholder = "At least 8 characters",
                    error = state.passwordError,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    isPassword = true
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        FluxInlineNote(
            title = "Your data is protected",
            body = "We use this information to create your secure Flux Bank profile."
        )
        Spacer(Modifier.height(24.dp))
        FluxPrimaryButton(text = "Continue", onClick = onContinue)
    }
}
