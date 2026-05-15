package com.nammapustaka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammapustaka.data.*
import com.nammapustaka.ui.theme.*

@Composable
fun HomeScreen(
    session     : UserSession,
    books       : List<Book>,
    transactions: List<Transaction>,
    students    : List<Student>,
    onNav       : (String) -> Unit
) {
    val isTeacher  = session is UserSession.TeacherSession
    val userName   = when (session) {
        is UserSession.TeacherSession  -> session.name
        is UserSession.StudentSession  -> session.student.name
        else -> ""
    }
    val overdue = transactions.count { it.returnedDate == null &&
            try { java.time.LocalDate.parse(it.dueDate).isBefore(java.time.LocalDate.now()) }
            catch (e:Exception){false} }
    val issued  = transactions.count { it.returnedDate == null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        // ── Header ─────────────────────────────────────────────────────────
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top) {
            Column {
                Text(java.time.LocalDate.now().dayOfWeek.name.lowercase()
                    .replaceFirstChar { it.uppercase() } + ", ${java.time.LocalDate.now().dayOfMonth} " +
                    java.time.LocalDate.now().month.name.lowercase().replaceFirstChar{it.uppercase()},
                    color = MutedColor, fontSize = 12.sp)
                Text((if(isTeacher)"👩‍🏫 " else "👨‍🎓 ") + userName,
                    color = TextColor, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                if (!isTeacher && session is UserSession.StudentSession) {
                    Text("Roll: ${session.student.roll} · Class ${session.student.className}",
                        color = MutedColor, fontSize = 12.sp)
                }
            }
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentOrange.copy(.15f))
                    .border(1.dp, AccentOrange, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("📚", fontSize = 20.sp)
                Text("${books.size} Books", color = AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Teacher stats ──────────────────────────────────────────────────
        if (isTeacher) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("📦", "${books.sumOf { it.total }}", "Total Books", AccentBlue,
                    Modifier.weight(1f))
                StatCard("📤", "$issued", "Issued", AccentYellow, Modifier.weight(1f))
                StatCard("⚠️", "$overdue", "Overdue", if(overdue>0) AccentRed else AccentGreen,
                    Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
        }

        // ── Overdue banner ─────────────────────────────────────────────────
        if (isTeacher && overdue > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AccentRed.copy(.1f))
                    .border(1.dp, AccentRed.copy(.5f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("🔔", fontSize = 28.sp)
                Column {
                    Text("$overdue Overdue Book${if(overdue>1)"s" else ""}",
                        color = AccentRed, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Check Issue/Return tab to follow up.", color = MutedColor, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // ── Student progress ───────────────────────────────────────────────
        if (!isTeacher && session is UserSession.StudentSession) {
            val s = session.student
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardColor)
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text("MY READING PROGRESS", color = MutedColor, fontSize = 12.sp,
                    letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(s.avatarEmoji, fontSize = 48.sp)
                    Column {
                        Text("${s.booksRead} Books Read",
                            color = TextColor, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        getBadge(s.booksRead)?.let { BadgeChip(it) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(8.dp)
                    .clip(RoundedCornerShape(8.dp)).background(BgColor)) {
                    Box(Modifier
                        .fillMaxWidth(minOf(1f, s.booksRead / 20f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentOrange))
                }
                Spacer(Modifier.height(4.dp))
                Text("${maxOf(0, 20 - s.booksRead)} more to earn Legend badge 🏆",
                    color = MutedColor, fontSize = 11.sp)
            }
            Spacer(Modifier.height(20.dp))
        }

        // ── Quick actions ──────────────────────────────────────────────────
        SectionHeader("QUICK ACTIONS")
        val actions = buildList {
            add(Triple("📚","Browse Catalog","catalog"))
            add(Triple("🏆","Leaderboard","leaderboard"))
            if(isTeacher) {
                add(Triple("🔄","Issue / Return","borrow"))
                add(Triple("📊","Dashboard","dashboard"))
            }
        }
        for (row in actions.chunked(2)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (icon,label,screen) ->
                    val col = when(screen) {
                        "catalog" -> AccentOrange; "leaderboard" -> AccentYellow
                        "borrow"  -> AccentBlue;   else           -> AccentGreen
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardColor)
                            .border(1.dp, col.copy(.3f), RoundedCornerShape(16.dp))
                            .clickable { onNav(screen) }
                            .padding(16.dp)
                    ) {
                        Text(icon, fontSize = 28.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(label, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
