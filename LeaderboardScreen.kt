package com.nammapustaka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammapustaka.data.*
import com.nammapustaka.ui.theme.*

@Composable
fun LeaderboardScreen(students: List<Student>) {
    val ranked = students.sortedByDescending { it.booksRead }
    val medals = listOf("🥇", "🥈", "🥉")

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BgColor).padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Text("🏆 Reading Leaderboard",
                color = TextColor, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text("May 2026 · Monthly Rankings", color = MutedColor, fontSize = 13.sp)
            Spacer(Modifier.height(20.dp))
        }

        item {
            val podiumOrder = listOf(ranked.getOrNull(1), ranked.getOrNull(0), ranked.getOrNull(2))
            val heights     = listOf(100.dp, 130.dp, 80.dp)
            val podColors   = listOf(MutedColor, AccentYellow, AccentOrange)

            Row(
                Modifier.fillMaxWidth().padding(bottom = 24.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                podiumOrder.forEachIndexed { i, s ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (s != null) {
                            Text(s.avatarEmoji, fontSize = 28.sp)
                            Text(s.name.split(" ").first(), color = TextColor,
                                fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${s.booksRead}", color = MutedColor, fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Box(
                            Modifier.fillMaxWidth().height(heights[i])
                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                .background(podColors[i].copy(.85f)),
                            contentAlignment = Alignment.Center
                        ) { Text(medals[i], fontSize = 28.sp) }
                    }
                }
            }
        }

        itemsIndexed(ranked) { idx, s ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp)).background(CardColor)
                    .border(1.dp, if (idx == 0) AccentYellow else BorderColor, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.width(32.dp), contentAlignment = Alignment.Center) {
                    Text(if (idx < 3) medals[idx] else "#${idx + 1}",
                        color = if (idx < 3) AccentYellow else MutedColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (idx < 3) 20.sp else 15.sp)
                }
                Text(s.avatarEmoji, fontSize = 28.sp)
                Column(Modifier.weight(1f)) {
                    Text(s.name, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("Class ${s.className}", color = MutedColor, fontSize = 12.sp)
                        getBadge(s.booksRead)?.let { BadgeChip(it) }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${s.booksRead}", color = AccentYellow,
                        fontWeight = FontWeight.Black, fontSize = 22.sp)
                    Text("books", color = MutedColor, fontSize = 10.sp)
                }
            }
        }
    }
}
