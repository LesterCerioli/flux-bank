package com.fluxbank.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluxbank.app.ui.theme.PrimaryAccent
import com.fluxbank.app.ui.theme.PrimaryText
import com.fluxbank.app.ui.theme.SecondaryText

@Composable
fun FluxErrorBanner(message: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFF6B6B).copy(alpha = 0.10f))
            .border(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = Color(0xFFFF8A8A), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(text = "Could not continue", color = Color(0xFFFFB3B3), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.size(2.dp))
            Text(text = message, color = Color(0xFFFFD6D6), fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
fun FluxLoadingState(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = PrimaryAccent, strokeWidth = 2.5.dp)
        Spacer(Modifier.size(14.dp))
        Text(text = message, color = SecondaryText, fontSize = 14.sp)
    }
}

@Composable
fun FluxInlineNote(title: String, body: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column {
            Text(title, color = PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.size(4.dp))
            Text(body, color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
