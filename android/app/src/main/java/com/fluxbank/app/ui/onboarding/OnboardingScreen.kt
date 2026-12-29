package com.fluxbank.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fluxbank.app.ui.components.FluxBrandMark
import com.fluxbank.app.ui.components.OnboardingStepProgress
import com.fluxbank.app.ui.onboarding.steps.AgencySelectionStep
import com.fluxbank.app.ui.onboarding.steps.PersonalInfoStep
import com.fluxbank.app.ui.onboarding.steps.ReviewAndOpenStep
import com.fluxbank.app.ui.onboarding.steps.SuccessStep
import com.fluxbank.app.ui.theme.PrimaryBackground
import com.fluxbank.app.ui.theme.PrimaryText

@Composable
fun OnboardingScreen(
    onBackToWelcome: () -> Unit,
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(factory = OnboardingViewModel.factory())
) {
    val state by viewModel.uiState.collectAsState()
    val scroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF07122A), PrimaryBackground, Color(0xFF060D1C))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    when (state.step) {
                        OnboardingStep.PersonalInfo -> onBackToWelcome()
                        OnboardingStep.Success -> onFinished()
                        else -> viewModel.back()
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryText)
                }
                Spacer(Modifier.width(4.dp))
                FluxBrandMark()
            }

            Spacer(Modifier.height(8.dp))

            if (state.step != OnboardingStep.Success) {
                val stepIndex = when (state.step) {
                    OnboardingStep.PersonalInfo -> 1
                    OnboardingStep.AgencySelection -> 2
                    OnboardingStep.Review -> 3
                    OnboardingStep.Success -> 3
                }
                OnboardingStepProgress(
                    stepIndex = stepIndex,
                    totalSteps = 3,
                    title = state.step.title,
                    subtitle = state.step.subtitle
                )
                Spacer(Modifier.height(20.dp))
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = {
                        if (targetState.ordinal > initialState.ordinal) {
                            (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { it / 4 } + fadeOut())
                        }
                    },
                    label = "onboardingStep"
                ) { step ->
                    when (step) {
                        OnboardingStep.AgencySelection -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 24.dp)
                            ) {
                                AgencySelectionStep(
                                    state = state,
                                    onAgencySelected = viewModel::onAgencySelected,
                                    onRetry = viewModel::loadAgencies,
                                    onContinue = viewModel::goToReview
                                )
                            }
                        }

                        else -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scroll)
                                    .padding(bottom = 24.dp)
                            ) {
                                when (step) {
                                    OnboardingStep.PersonalInfo -> PersonalInfoStep(
                                        state = state,
                                        onFullNameChange = viewModel::onFullNameChange,
                                        onEmailChange = viewModel::onEmailChange,
                                        onPasswordChange = viewModel::onPasswordChange,
                                        onContinue = viewModel::goToAgencySelection
                                    )

                                    OnboardingStep.Review -> ReviewAndOpenStep(
                                        state = state,
                                        onAccountLabelChange = viewModel::onAccountLabelChange,
                                        onSubmit = {
                                            if (state.confirmation != null) viewModel.confirmAndFinish() else viewModel.retrySubmit()
                                        }
                                    )

                                    OnboardingStep.Success -> {
                                        val confirmation = state.confirmation
                                        if (confirmation != null) {
                                            SuccessStep(
                                                confirmation = confirmation,
                                                onContinue = onFinished
                                            )
                                        } else {
                                            Text("Something went wrong. Please go back and try again.", color = PrimaryText)
                                        }
                                    }

                                    OnboardingStep.AgencySelection -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
