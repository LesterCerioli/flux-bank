package com.fluxbank.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluxbank.app.ui.theme.CardBackground
import com.fluxbank.app.ui.theme.PrimaryAccent
import com.fluxbank.app.ui.theme.PrimaryBackground
import com.fluxbank.app.ui.theme.PrimaryText
import com.fluxbank.app.ui.theme.SecondaryAccent
import com.fluxbank.app.ui.theme.SecondaryText
import com.fluxbank.app.ui.theme.SuccessAccent

private data class Tx(val title: String, val subtitle: String, val amount: String, val positive: Boolean)

private val sampleTx = listOf(
    Tx("Salary - Acme Inc", "Today, 9:00 AM", "+$5,200.00", true),
    Tx("Grocery Market", "Today, 7:45 AM", "-$84.50", false),
    Tx("From Sarah", "Yesterday", "+$150.00", true),
    Tx("Spotify", "Yesterday", "-$12.99", false),
    Tx("Electric Bill", "Apr 24", "-$96.20", false)
)

@Composable
fun HomeScreen() {
    ScreenScaffold(title = "Good morning,", subtitle = "Alex Morgan") {
        BalanceCard()
        Spacer(Modifier.height(20.dp))
        QuickActionsRow()
        Spacer(Modifier.height(24.dp))
        SectionHeader("Recent transactions")
        Spacer(Modifier.height(12.dp))
        sampleTx.take(4).forEach { TxRow(it); Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
fun ActivityScreen() {
    ScreenScaffold(title = "Activity", subtitle = "Your recent money movements") {
        SectionHeader("All transactions")
        Spacer(Modifier.height(12.dp))
        sampleTx.forEach { TxRow(it); Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
fun WalletScreen() {
    ScreenScaffold(title = "Wallet", subtitle = "Accounts & cards") {
        BalanceCard()
        Spacer(Modifier.height(16.dp))
        InfoCard("Virtual card", "•••• 4829  •  Active", "Manage card limits, freeze and details from here in the next iteration.")
    }
}

@Composable
fun InsightsScreen() {
    ScreenScaffold(title = "Insights", subtitle = "Understand your spending") {
        InfoCard("Monthly snapshot", "Income $5,200.00  •  Spent $193.69", "Insights will expand with charts and categories as the product grows.")
        Spacer(Modifier.height(12.dp))
        InfoCard("Savings tip", "You are on track", "Set aside a small amount after each income to build momentum.")
    }
}

@Composable
fun ProfileScreen(onSignOut: () -> Unit) {
    ScreenScaffold(title = "Profile", subtitle = "Security & settings") {
        InfoCard("Alex Morgan", "alex@fluxbank.com", "Language: English (USD). Session and security controls will live here.")
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Text("Sign out", color = PrimaryAccent)
        }
    }
}

@Composable
private fun ScreenScaffold(title: String, subtitle: String, content: @Composable () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF07122A), PrimaryBackground)))
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        item {
            Text(title, color = SecondaryText, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = PrimaryText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BalanceCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF16386D), Color(0xFF10264A))))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column {
            Text("Total Balance", color = SecondaryText, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text("$24,850.90", color = PrimaryText, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Available Balance: $24,850.90", color = SecondaryText, fontSize = 13.sp)
        }
    }
}

@Composable
private fun QuickActionsRow() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        ActionItem(Icons.Outlined.Send, "Send")
        ActionItem(Icons.Outlined.SouthWest, "Receive")
        ActionItem(Icons.Outlined.Add, "Add")
        ActionItem(Icons.Outlined.ReceiptLong, "Pay Bills")
    }
}

@Composable
private fun ActionItem(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(PrimaryAccent.copy(alpha = 0.35f), SecondaryAccent.copy(alpha = 0.15f))))
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = SecondaryText, fontSize = 12.sp)
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(title, color = PrimaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun TxRow(tx: Tx) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground.copy(alpha = 0.7f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.07f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.NorthEast, contentDescription = null, tint = SecondaryAccent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(tx.title, color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(tx.subtitle, color = SecondaryText, fontSize = 12.sp)
        }
        Text(tx.amount, color = if (tx.positive) SuccessAccent else PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InfoCard(title: String, headline: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBackground.copy(alpha = 0.75f))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Text(title, color = SecondaryText, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Text(headline, color = PrimaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(body, color = SecondaryText, fontSize = 13.sp, lineHeight = 18.sp)
    }
}
