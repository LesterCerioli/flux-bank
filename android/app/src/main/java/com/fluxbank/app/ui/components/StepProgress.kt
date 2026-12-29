package com.fluxbank.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluxbank.app.ui.theme.PrimaryAccent
import com.fluxbank.app.ui.theme.PrimaryText
import com.fluxbank.app.ui.theme.SecondaryAccent
import com.fluxbank.app.ui.theme.SecondaryText

@Composable
fun OnboardingStepProgress(
    stepIndex: Int,
    totalSteps: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val target = (stepIndex.coerceIn(1, totalSteps)).toFloat() / totalSteps.toFloat()
    val progress by animateFloatAsState(targetValue = target, animationSpec = tween(450), label = "stepProgress")
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Step $stepIndex of $totalSteps", color = SecondaryAccent, fontSize = 12.sp)
            Text("${(progress * 100).toInt()}%", color = SecondaryText, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(SecondaryText.copy(alpha = 0.18f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.horizontalGradient(listOf(PrimaryAccent, SecondaryAccent)))
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(title, color = PrimaryText, fontSize = 26.sp, lineHeight = 32.sp)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = SecondaryText, fontSize = 14.sp, lineHeight = 20.sp)
    }
}
