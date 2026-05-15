package com.nammapustaka.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammapustaka.data.Badge
import com.nammapustaka.ui.theme.*

// ── Pill / Chip ────────────────────────────────────────────────────────────
@Composable
fun FilterPill(label: String, active: Boolean, onClick: () -> Unit, activeColor: Color = AccentOrange) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) activeColor else CardColor)
            .border(1.dp, if (active) activeColor else BorderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(label, color = if (active) Color.White else MutedColor, fontSize = 13.sp)
    }
}

// ── Badge chip ─────────────────────────────────────────────────────────────
@Composable
fun BadgeChip(badge: Badge) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(BorderColor)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text("${badge.emoji} ${badge.name}", color = TextColor, fontSize = 12.sp)
    }
}

// ── Spinner ────────────────────────────────────────────────────────────────
@Composable
fun LoadingSpinner(message: String = "AI ಯೋಚಿಸುತ್ತಿದೆ… Thinking…") {
    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing)),
        label = "rotation"
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .rotate(angle)
                .border(2.dp, KannadaPurple, CircleShape)
        )
        Text(message, color = KannadaPurple, fontSize = 13.sp)
    }
}

// ── Stat card ──────────────────────────────────────────────────────────────
@Composable
fun StatCard(icon: String, value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardColor)
            .border(1.dp, color.copy(alpha = .3f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 24.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = color, fontWeight = FontWeight.Black, fontSize = 22.sp)
        Text(label, color = MutedColor, fontSize = 11.sp)
    }
}

// ── AI panel ──────────────────────────────────────────────────────────────
@Composable
fun AiPanel(
    title: String,
    aiText: String,
    isLoading: Boolean,
    onGenerate: () -> Unit,
    placeholder: String = "Tap Generate to get AI-powered insights."
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardColor)
            .border(1.dp, KannadaPurple.copy(alpha = .35f), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("🤖 $title", color = KannadaPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            if (!isLoading) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(KannadaPurple.copy(alpha = .15f))
                        .border(1.dp, KannadaPurple, RoundedCornerShape(8.dp))
                        .clickable { onGenerate() }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(if (aiText.isEmpty()) "Generate ✨" else "Refresh", color = KannadaPurple, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        when {
            isLoading  -> LoadingSpinner()
            aiText.isNotEmpty() -> Text(aiText, color = TextColor, fontSize = 13.sp, lineHeight = 22.sp)
            else       -> Text(placeholder, color = MutedColor, fontSize = 13.sp)
        }
    }
}

// ── Section header ─────────────────────────────────────────────────────────
@Composable
fun SectionHeader(title: String) {
    Text(title, color = MutedColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 10.dp))
}
