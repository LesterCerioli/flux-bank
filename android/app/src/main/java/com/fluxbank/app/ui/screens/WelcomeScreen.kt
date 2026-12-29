package com.fluxbank.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import com.fluxbank.app.ui.components.FluxPrimaryButton
import com.fluxbank.app.ui.components.FluxSecondaryButton
import com.fluxbank.app.ui.theme.CardBackground
import com.fluxbank.app.ui.theme.PrimaryAccent
import com.fluxbank.app.ui.theme.PrimaryBackground
import com.fluxbank.app.ui.theme.PrimaryText
import com.fluxbank.app.ui.theme.SecondaryAccent
import com.fluxbank.app.ui.theme.SecondaryText
import com.fluxbank.app.ui.theme.SuccessAccent

@Composable
fun WelcomeScreen(
    onCreateAccount: () -> Unit,
    onLogin: () -> Unit
) {
    val scroll = rememberScrollState()
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF07122A),
                        PrimaryBackground,
                        Color(0xFF060D1C)
                    )
                )
            )
    ) {
        GlowBackdrop(modifier = Modifier.matchParentSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scroll)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            AnimatedReveal(progress = reveal.value, delay = 0f) { Header() }
            Spacer(Modifier.height(28.dp))
            AnimatedReveal(progress = reveal.value, delay = 0.08f) { HeroSection(onCreateAccount = onCreateAccount, onLogin = onLogin) }
            Spacer(Modifier.height(28.dp))
            AnimatedReveal(progress = reveal.value, delay = 0.16f) { HeroIllustration(modifier = Modifier.fillMaxWidth()) }
            Spacer(Modifier.height(24.dp))
            AnimatedReveal(progress = reveal.value, delay = 0.24f) { TrustIndicator(modifier = Modifier.align(Alignment.CenterHorizontally)) }
            Spacer(Modifier.height(28.dp))
            AnimatedReveal(progress = reveal.value, delay = 0.32f) { BenefitsSection() }
            Spacer(Modifier.height(24.dp))
            AnimatedReveal(progress = reveal.value, delay = 0.40f) { Footer(modifier = Modifier.align(Alignment.CenterHorizontally)) }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AnimatedReveal(progress: Float, delay: Float, content: @Composable () -> Unit) {
    val p = ((progress - delay) / (1f - delay)).coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = p
                translationY = (1f - p) * 40f
            }
    ) {
        content()
    }
}

@Composable
private fun GlowBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF246BFD).copy(alpha = 0.35f), Color.Transparent),
                center = Offset(size.width * 0.8f, size.height * 0.18f),
                radius = size.minDimension * 0.55f
            ),
            radius = size.minDimension * 0.55f,
            center = Offset(size.width * 0.8f, size.height * 0.18f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF19B9F5).copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.55f),
                radius = size.minDimension * 0.45f
            ),
            radius = size.minDimension * 0.45f,
            center = Offset(size.width * 0.15f, size.height * 0.55f)
        )
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(PrimaryAccent, SecondaryAccent))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "F",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Flux Bank",
                color = PrimaryText,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(20.dp))
                .clickable { /* language selection hook */ }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = "Language",
                tint = SecondaryText,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(text = "English", color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = SecondaryText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HeroSection(onCreateAccount: () -> Unit, onLogin: () -> Unit) {
    Text(
        text = buildAnnotatedString {
            append("Banking that moves\n")
            withStyle(
                SpanStyle(
                    brush = Brush.linearGradient(listOf(PrimaryAccent, SecondaryAccent))
                )
            ) {
                append("with you.")
            }
        },
        style = androidx.compose.material3.MaterialTheme.typography.displaySmall,
        color = PrimaryText
    )
    Spacer(Modifier.height(14.dp))
    Text(
        text = "Manage your money, send, spend and grow — all in one powerful app.",
        style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
        color = SecondaryText,
        modifier = Modifier.fillMaxWidth(0.92f)
    )
    Spacer(Modifier.height(22.dp))
    PrimaryActions(onCreateAccount = onCreateAccount, onLogin = onLogin)
}

@Composable
private fun HeroIllustration(modifier: Modifier = Modifier) {
    val float = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            float.animateTo(1f, animationSpec = tween(2200, easing = FastOutSlowInEasing))
            float.animateTo(0f, animationSpec = tween(2200, easing = FastOutSlowInEasing))
        }
    }
    val drift = (float.value - 0.5f) * 10f
    Box(
        modifier = modifier.height(360.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // Back card
        Box(
            modifier = Modifier
                .offset(x = 72.dp, y = (40f - drift).dp)
                .size(width = 210.dp, height = 130.dp)
                .shadow(24.dp, RoundedCornerShape(18.dp), ambientColor = PrimaryAccent, spotColor = PrimaryAccent)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1A3F7A), Color(0xFF0F264D))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("FLUX", color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                }
                Column {
                    Text("••••  ••••  ••••  4829", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ALEX MORGAN", color = SecondaryText, fontSize = 10.sp)
                        Text("08/28", color = SecondaryText, fontSize = 10.sp)
                    }
                }
            }
        }

        // Phone mockup
        Box(
            modifier = Modifier
                .offset(x = (-30).dp, y = (10f + drift).dp)
                .size(width = 220.dp, height = 340.dp)
                .shadow(30.dp, RoundedCornerShape(36.dp), ambientColor = PrimaryAccent, spotColor = SecondaryAccent)
                .clip(RoundedCornerShape(36.dp))
                .background(Color(0xFF0B1426))
                .border(1.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(36.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                // notch
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 80.dp, height = 24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF050B19))
                )
                Spacer(Modifier.height(14.dp))
                Text("Total Balance", color = SecondaryText, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                Text("$24,850.90", color = PrimaryText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text("Available Balance: $24,850.90", color = SecondaryText, fontSize = 10.sp)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    QuickAction(icon = Icons.Outlined.Send, label = "Send")
                    QuickAction(icon = Icons.Outlined.SouthWest, label = "Receive")
                    QuickAction(icon = Icons.Outlined.NorthEast, label = "Add Money")
                    QuickAction(icon = Icons.Outlined.ReceiptLong, label = "Pay Bills")
                }
                Spacer(Modifier.height(16.dp))
                Text("Recent Transactions", color = PrimaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                MiniTxRow(title = "Spotify", amount = "-$12.99", amountColor = SecondaryText)
                Spacer(Modifier.height(8.dp))
                MiniTxRow(title = "Salary - Acme Inc", amount = "+$5,200.00", amountColor = SuccessAccent)
                Spacer(Modifier.height(8.dp))
                MiniTxRow(title = "Grocery Market", amount = "-$84.50", amountColor = SecondaryText)
                Spacer(Modifier.weight(1f))
                // mini bottom nav preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MiniNavDot(active = true)
                    MiniNavDot(active = false)
                    MiniNavDot(active = false)
                    MiniNavDot(active = false)
                    MiniNavDot(active = false)
                }
            }
        }
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(PrimaryAccent.copy(alpha = 0.35f), SecondaryAccent.copy(alpha = 0.20f))))
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = SecondaryText, fontSize = 9.sp)
    }
}

@Composable
private fun MiniTxRow(title: String, amount: String, amountColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            )
            Spacer(Modifier.width(8.dp))
            Text(title, color = PrimaryText, fontSize = 10.sp, maxLines = 1)
        }
        Text(amount, color = amountColor, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MiniNavDot(active: Boolean) {
    Box(
        modifier = Modifier
            .size(if (active) 18.dp else 6.dp, 6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (active) PrimaryAccent else Color.White.copy(alpha = 0.25f))
    )
}

@Composable
private fun TrustIndicator(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(5) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = PrimaryAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text("4.9", color = PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Trusted by thousands of customers",
            color = SecondaryText,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BenefitsSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BenefitCard(
            icon = Icons.Outlined.Shield,
            title = "Secure by design",
            description = "Bank-level security to keep your money and data safe."
        )
        BenefitCard(
            icon = Icons.Outlined.Bolt,
            title = "Instant everything",
            description = "Send, receive and pay in real time, anytime, anywhere."
        )
        BenefitCard(
            icon = Icons.Outlined.TrendingUp,
            title = "Grow your money",
            description = "Smart tools and insights to help you save and achieve more."
        )
    }
}

@Composable
private fun BenefitCard(icon: ImageVector, title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardBackground.copy(alpha = 0.75f))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(PrimaryAccent.copy(alpha = 0.25f), SecondaryAccent.copy(alpha = 0.10f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = SecondaryAccent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(description, color = SecondaryText, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun PrimaryActions(onCreateAccount: () -> Unit, onLogin: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FluxPrimaryButton(text = "Create an Account", onClick = onCreateAccount)
        FluxSecondaryButton(text = "Log In", onClick = onLogin)
    }
}

@Composable
private fun Footer(modifier: Modifier = Modifier) {
    Text(
        modifier = modifier.padding(horizontal = 12.dp),
        text = buildAnnotatedString {
            append("Banking made ")
            withStyle(SpanStyle(color = SecondaryAccent, fontWeight = FontWeight.SemiBold)) { append("simple.") }
            append(" Life made ")
            withStyle(SpanStyle(color = SecondaryAccent, fontWeight = FontWeight.SemiBold)) { append("better.") }
        },
        color = SecondaryText,
        fontSize = 13.sp,
        textAlign = TextAlign.Center
    )
}
