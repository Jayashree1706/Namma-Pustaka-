package com.nammapustaka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammapustaka.data.*
import com.nammapustaka.ui.theme.*
import com.nammapustaka.viewmodel.LibraryViewModel
import java.time.LocalDate

@Composable
fun BookDetailScreen(
    book     : Book,
    reviews  : List<Review>,
    role     : String,
    vm       : LibraryViewModel,
    onBack   : () -> Unit,
    onReserve: (Book) -> Unit
) {
    val aiText    by vm.aiText.collectAsState()
    val aiLoading by vm.aiLoading.collectAsState()

    var stars       by remember { mutableIntStateOf(0) }
    var reviewInput by remember { mutableStateOf("") }
    var submitted   by remember { mutableStateOf(false) }

    val bookReviews = reviews.filter { it.bookId == book.id }

    LaunchedEffect(book.id) { vm.clearAi() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 80.dp)
    ) {
        // ── Hero ──────────────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth().background(book.color).padding(16.dp)) {
            Column {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(.3f))
                        .clickable { onBack() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) { Text("← Back", color = Color.White, fontSize = 13.sp) }

                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(
                        modifier = Modifier
                            .size(80.dp, 100.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(.2f)),
                        contentAlignment = Alignment.Center
                    ) { Text(book.coverEmoji, fontSize = 44.sp) }
                    Column {
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color.White.copy(.25f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)) {
                            Text(book.category, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(book.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("by ${book.author}", color = Color.White.copy(.75f), fontSize = 13.sp)
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

            // Availability
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)).background(CardColor)
                    .border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("AVAILABILITY", color = MutedColor, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text("${book.available}/${book.total} Available",
                        color = if(book.available > 0) AccentGreen else AccentRed,
                        fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
                if (book.available == 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentYellow.copy(.15f))
                            .border(1.dp, AccentYellow, RoundedCornerShape(10.dp))
                            .clickable { onReserve(book) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) { Text("🔔 Reserve", color = AccentYellow, fontWeight = FontWeight.Bold) }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentGreen.copy(.15f))
                            .border(1.dp, AccentGreen, RoundedCornerShape(10.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) { Text("✓ Available", color = AccentGreen, fontWeight = FontWeight.Bold) }
                }
            }

            // AI Summary
            AiPanel(
                title       = "AI ಸಾರಾಂಶ · AI Summary",
                aiText      = aiText,
                isLoading   = aiLoading,
                onGenerate  = { vm.generateBookSummary(book) },
                placeholder = "Tap Generate for a Kannada + English AI summary."
            )

            // Reviews
            Column(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)).background(CardColor)
                    .border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(14.dp)
            ) {
                Text("⭐ Reviews (${bookReviews.size})",
                    color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                if (bookReviews.isEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("No reviews yet. Be the first!", color = MutedColor, fontSize = 13.sp)
                }
                bookReviews.forEach { r ->
                    Spacer(Modifier.height(10.dp))
                    Divider(color = BorderColor)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) { i ->
                            Text("★", color = if(i < r.stars) AccentYellow else BorderColor, fontSize = 16.sp)
                        }
                    }
                    Text(r.text, color = TextColor, fontSize = 13.sp)
                    Text(r.date, color = MutedColor, fontSize = 11.sp)
                }
            }

            // Submit review (student only)
            if (role == "student" && !submitted) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp)).background(CardColor)
                        .border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(14.dp)
                ) {
                    Text("✍️ Write a Review", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(5) { i ->
                            Text("★",
                                color = if(i < stars) AccentYellow else BorderColor,
                                fontSize = 28.sp,
                                modifier = Modifier.clickable { stars = i + 1 })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value         = reviewInput,
                        onValueChange = { reviewInput = it },
                        placeholder   = { Text("One-sentence review…", color = MutedColor) },
                        modifier      = Modifier.fillMaxWidth(),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = AccentOrange,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor     = TextColor,
                            unfocusedTextColor   = TextColor,
                            cursorColor          = AccentOrange,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick  = { if (stars > 0 && reviewInput.isNotBlank()) {
                            vm.addReview(Review(book.id, 0, stars, reviewInput, LocalDate.now().toString()))
                            submitted = true
                        }},
                        colors   = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                        shape    = RoundedCornerShape(10.dp)
                    ) { Text("Submit Review", fontWeight = FontWeight.Bold) }
                }
            }
            if (submitted) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AccentGreen.copy(.1f))
                        .border(1.dp, AccentGreen, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) { Text("✓ Review submitted! Thank you.", color = AccentGreen, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
