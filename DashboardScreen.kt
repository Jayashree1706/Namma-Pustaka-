package com.nammapustaka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammapustaka.data.*
import com.nammapustaka.ui.theme.*
import com.nammapustaka.viewmodel.LibraryViewModel

@Composable
fun DashboardScreen(
    books        : List<Book>,
    transactions : List<Transaction>,
    students     : List<Student>,
    vm           : LibraryViewModel
) {
    val aiText    by vm.aiText.collectAsState()
    val aiLoading by vm.aiLoading.collectAsState()

    val issued   = transactions.count { it.returnedDate == null }
    val overdue  = transactions.count { it.returnedDate == null && vm.isOverdue(it.dueDate) }
    val returned = transactions.count { it.returnedDate != null }

    val catStats = CATEGORIES.drop(1)
        .map { c -> c to books.count { it.category == c } }
        .sortedByDescending { it.second }
    val maxCount = catStats.maxOfOrNull { it.second }?.toFloat() ?: 1f

    Column(
        modifier = Modifier
            .fillMaxSize().background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp).padding(bottom = 80.dp)
    ) {
        Text("📊 Library Dashboard",
            color = TextColor, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        Spacer(Modifier.height(20.dp))

        SectionHeader("OVERVIEW")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("📦", "${books.sumOf { it.total }}", "Total Books",   AccentBlue,    Modifier.weight(1f))
                StatCard("📚", "${books.size}",               "Unique Titles", AccentOrange,  Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("📤", "$issued",  "Issued",  AccentYellow, Modifier.weight(1f))
                StatCard("⚠️", "$overdue", "Overdue", if (overdue > 0) AccentRed else AccentGreen, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("✅", "$returned",        "Returned", AccentGreen,   Modifier.weight(1f))
                StatCard("👥", "${students.size}", "Students", KannadaPurple, Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("BOOKS BY CATEGORY")
        Column(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp)).background(CardColor)
                .border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            catStats.forEach { (cat, count) ->
                Column {
                    Row(Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat, color = TextColor, fontSize = 13.sp)
                        Text("$count", color = MutedColor, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth().height(6.dp)
                        .clip(RoundedCornerShape(6.dp)).background(BgColor)) {
                        Box(Modifier.fillMaxWidth(count / maxCount).fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp)).background(AccentOrange))
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("TOP READERS")
        Column(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp)).background(CardColor)
                .border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            students.sortedByDescending { it.booksRead }.take(3).forEachIndexed { i, s ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(listOf("🥇","🥈","🥉")[i], fontSize = 20.sp)
                    Text(s.avatarEmoji, fontSize = 20.sp)
                    Column(Modifier.weight(1f)) {
                        Text(s.name, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        getBadge(s.booksRead)?.let { BadgeChip(it) }
                    }
                    Text("${s.booksRead} books", color = AccentYellow,
                        fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        AiPanel("AI Weekly Report", aiText, aiLoading,
            { vm.generateWeeklyReport() },
            "Tap Generate for an AI-powered weekly library report.")
    }
}
