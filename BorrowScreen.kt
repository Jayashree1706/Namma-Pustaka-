package com.nammapustaka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammapustaka.data.*
import com.nammapustaka.ui.theme.*
import com.nammapustaka.viewmodel.LibraryViewModel

@Composable
fun BorrowScreen(
    books        : List<Book>,
    students     : List<Student>,
    transactions : List<Transaction>,
    vm           : LibraryViewModel
) {
    var mode            by remember { mutableStateOf("issue") }
    var scanState       by remember { mutableStateOf("idle") }
    var selectedBook    by remember { mutableStateOf<Book?>(null) }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    var confirmed       by remember { mutableStateOf(false) }
    var bookQuery       by remember { mutableStateOf("") }

    val aiText    by vm.aiText.collectAsState()
    val aiLoading by vm.aiLoading.collectAsState()

    val activeTxns = transactions.filter { it.returnedDate == null }

    fun reset() {
        scanState = "idle"; selectedBook = null; selectedStudent = null
        confirmed = false; bookQuery = ""; vm.clearAi()
    }

    LaunchedEffect(mode) { reset() }

    Column(
        modifier = Modifier.fillMaxSize().background(BgColor).padding(16.dp)
    ) {
        Text("🔄 Issue / Return",
            color = TextColor, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        Spacer(Modifier.height(16.dp))

        // Mode toggle
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("issue" to "📤 Issue Book", "return" to "📥 Return Book").forEach { (m, label) ->
                val sel = mode == m
                val col = if (m == "issue") AccentBlue else AccentYellow
                Box(
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (sel) col.copy(.15f) else Color.Transparent)
                        .border(2.dp, if (sel) col else BorderColor, RoundedCornerShape(12.dp))
                        .clickable { mode = m }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (sel) col else MutedColor,
                        fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── ISSUE FLOW ────────────────────────────────────────────────────
        if (mode == "issue" && !confirmed) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                when (scanState) {
                    "idle" -> {
                        item {
                            Text("Select a book to simulate QR scan:",
                                color = MutedColor, fontSize = 13.sp)
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = bookQuery, onValueChange = { bookQuery = it },
                                placeholder = { Text("Search book…", color = MutedColor) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor   = AccentBlue,
                                    unfocusedBorderColor = BorderColor,
                                    focusedTextColor     = TextColor,
                                    unfocusedTextColor   = TextColor,
                                    cursorColor          = AccentBlue,
                                ),
                                shape = RoundedCornerShape(10.dp), singleLine = true
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        items(
                            books.filter { it.available > 0 &&
                                    (bookQuery.isBlank() || it.title.contains(bookQuery, true)) }.take(6)
                        ) { b ->
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp)).background(CardColor)
                                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                                    .clickable { selectedBook = b; scanState = "scanning" }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(b.color),
                                    contentAlignment = Alignment.Center) {
                                    Text(b.coverEmoji, fontSize = 20.sp)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(b.title, color = TextColor, fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${b.available} available", color = AccentGreen, fontSize = 12.sp)
                                }
                                Text("📷", fontSize = 22.sp)
                            }
                        }
                    }

                    "scanning" -> {
                        item {
                            LaunchedEffect(Unit) {
                                kotlinx.coroutines.delay(1200); scanState = "done"
                            }
                            Column(
                                Modifier.fillMaxWidth().padding(vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("📷", fontSize = 60.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("Scanning QR Code…", color = AccentBlue,
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(Modifier.height(16.dp))
                                CircularProgressIndicator(color = AccentBlue, modifier = Modifier.size(48.dp))
                            }
                        }
                    }

                    "done" -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AccentGreen.copy(.1f))
                                    .border(1.dp, AccentGreen, RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("✅", fontSize = 28.sp)
                                Column {
                                    Text("QR Scanned Successfully",
                                        color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(selectedBook?.title ?: "", color = TextColor, fontSize = 14.sp)
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("Select Student:", color = MutedColor, fontSize = 13.sp)
                            Spacer(Modifier.height(10.dp))
                        }
                        items(students) { s ->
                            val sel = selectedStudent?.id == s.id
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (sel) AccentBlue.copy(.15f) else CardColor)
                                    .border(2.dp, if (sel) AccentBlue else BorderColor, RoundedCornerShape(12.dp))
                                    .clickable { selectedStudent = s }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(s.avatarEmoji, fontSize = 24.sp)
                                Column(Modifier.weight(1f)) {
                                    Text(s.name, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Roll ${s.roll} · Class ${s.className}", color = MutedColor, fontSize = 12.sp)
                                }
                                if (sel) Text("✓", color = AccentBlue, fontSize = 18.sp)
                            }
                        }
                        if (selectedStudent != null) {
                            item {
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        vm.issueBook(selectedBook!!.id, selectedStudent!!.id)
                                        confirmed = true
                                    },
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                                ) {
                                    Text("✓ Confirm Issue to ${selectedStudent?.name}",
                                        fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Confirmed screen
        if (mode == "issue" && confirmed) {
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🎉", fontSize = 72.sp)
                Spacer(Modifier.height(8.dp))
                Text("Book Issued!", color = AccentGreen, fontWeight = FontWeight.Black, fontSize = 26.sp)
                Text(selectedBook?.title ?: "", color = TextColor, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text("To: ${selectedStudent?.name}", color = MutedColor, fontSize = 13.sp)
                Text("Due: ${java.time.LocalDate.now().plusDays(14)}", color = MutedColor, fontSize = 13.sp)
                Text("Transaction saved ✓", color = MutedColor, fontSize = 12.sp)
                Spacer(Modifier.height(20.dp))
                Button(onClick = { reset() }, shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)) {
                    Text("Issue Another", fontWeight = FontWeight.Bold)
                }
            }
        }

        // ── RETURN FLOW ───────────────────────────────────────────────────
        if (mode == "return") {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    Text("Currently Issued (${activeTxns.size}):",
                        color = MutedColor, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                }
                if (activeTxns.isEmpty()) {
                    item {
                        Text("✓ No books currently issued",
                            color = AccentGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 20.dp))
                    }
                }
                items(activeTxns) { t ->
                    val b    = books.find { it.id == t.bookId }
                    val s    = students.find { it.id == t.studentId }
                    val over = vm.isOverdue(t.dueDate)
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp)).background(CardColor)
                            .border(1.dp, if (over) AccentRed else BorderColor, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${b?.coverEmoji ?: "📖"} ${b?.title ?: "?"}${if (over) " ⚠️" else ""}",
                                color = if (over) AccentRed else TextColor,
                                fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${s?.avatarEmoji ?: "👤"} ${s?.name ?: "?"} · ${s?.roll ?: ""}",
                                color = MutedColor, fontSize = 12.sp)
                            Text("Due: ${t.dueDate}${if (over) " (OVERDUE)" else ""}",
                                color = if (over) AccentRed else MutedColor, fontSize = 11.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(AccentYellow.copy(.15f))
                                .border(1.dp, AccentYellow, RoundedCornerShape(10.dp))
                                .clickable {
                                    vm.returnBook(t.id)
                                    b?.let { vm.generateRecommendations(it) }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) { Text("📥 Return", color = AccentYellow, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    }
                }

                if (aiLoading || aiText.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        AiPanel("AI Book Recommendations", aiText, aiLoading, {})
                    }
                }
            }
        }
    }
}
