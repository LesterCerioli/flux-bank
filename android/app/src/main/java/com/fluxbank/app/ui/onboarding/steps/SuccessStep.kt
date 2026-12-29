package com.fluxbank.app.ui.onboarding.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluxbank.app.data.repository.OnboardingConfirmation
import com.fluxbank.app.ui.components.FluxPrimaryButton
import com.fluxbank.app.ui.components.FluxSectionCard
import com.fluxbank.app.ui.theme.PrimaryText
import com.fluxbank.app.ui.theme.SecondaryText
import com.fluxbank.app.ui.theme.SuccessAccent

@Composable
fun SuccessStep(
    confirmation: OnboardingConfirmation,
    onContinue: () -> Unit
) {
    val account = confirmation.account
    val onboarding = confirmation.onboarding
    val accountNumber = account.accountNumber.ifBlank { onboarding.accountNumber }.ifBlank { "-" }
    val agencyCode = (account.agencyCode ?: onboarding.agencyCode).ifBlank { "-" }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(SuccessAccent.copy(alpha = 0.35f), Color.Transparent))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = SuccessAccent, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text("Your account is open", color = PrimaryText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "You're all set. Here are your account details.",
            color = SecondaryText,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(22.dp))

        FluxSectionCard {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Account number", color = SecondaryText, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Text(accountNumber, color = PrimaryText, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Branch $agencyCode", color = SecondaryText, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        FluxSectionCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                Detail("Account holder", account.userEmail.ifBlank { onboarding.userEmail }.ifBlank { "-" })
                Detail("Account label", account.label.ifBlank { "Main Account" })
                Detail("Currency", account.currency.ifBlank { "USD" })
                Detail("Status", onboarding.status.ifBlank { "active" }, highlight = true)
            }
        }
        Spacer(Modifier.height(24.dp))
        FluxPrimaryButton(text = "Go to my account", onClick = onContinue)
    }
}

@Composable
private fun Detail(label: String, value: String, highlight: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Text(label, color = SecondaryText, fontSize = 12.sp)
        Spacer(Modifier.height(3.dp))
        if (highlight) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SuccessAccent.copy(alpha = 0.12f))
                    .border(1.dp, SuccessAccent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(value.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }, color = SuccessAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        } else {
            Text(value, color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}
