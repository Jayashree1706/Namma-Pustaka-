package com.nammapustaka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun CatalogScreen(books: List<Book>, onBookSelect: (Book) -> Unit) {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var grid by remember { mutableStateOf(true) }

    val filtered = books.filter { b ->
        (category == "All" || b.category == category) &&
        (search.isBlank() || b.title.contains(search, true) || b.author.contains(search, true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
    ) {
        Text("📚 ಪುಸ್ತಕ ಸೂಚಿ · Book Catalog",
            color = TextColor, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        Spacer(Modifier.height(16.dp))

        // Search
        OutlinedTextField(
            value         = search,
            onValueChange = { search = it },
            placeholder   = { Text("Search books or author…", color = MutedColor) },
            leadingIcon   = { Icon(Icons.Default.Search, contentDescription = null, tint = MutedColor) },
            modifier      = Modifier.fillMaxWidth(),
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = AccentOrange,
                unfocusedBorderColor = BorderColor,
                focusedTextColor     = TextColor,
                unfocusedTextColor   = TextColor,
                cursorColor          = AccentOrange,
            ),
            shape      = RoundedCornerShape(12.dp),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        // Category pills
        Row(Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CATEGORIES.forEach { c ->
                FilterPill(c, c == category, { category = c })
            }
        }
        Spacer(Modifier.height(12.dp))

        // Count + view toggle
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("${filtered.size} books", color = MutedColor, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(true to "⊞", false to "☰").forEach { (isGrid, icon) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (grid == isGrid) AccentOrange else CardColor)
                            .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                            .clickable { grid = isGrid }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) { Text(icon, color = if (grid == isGrid) WhiteColor else MutedColor, fontSize = 14.sp) }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (grid) {
            LazyVerticalGrid(
                columns                    = GridCells.Fixed(2),
                contentPadding             = PaddingValues(bottom = 80.dp),
                verticalArrangement        = Arrangement.spacedBy(12.dp),
                horizontalArrangement      = Arrangement.spacedBy(12.dp),
                modifier                   = Modifier.weight(1f)
            ) {
                items(filtered) { BookGridCard(it, onBookSelect) }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered) { BookListRow(it, onBookSelect) }
            }
        }
    }
}

// ── Grid card ──────────────────────────────────────────────────────────────
@Composable
fun BookGridCard(book: Book, onClick: (Book) -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardColor)
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .clickable { onClick(book) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(book.color),
            contentAlignment = Alignment.Center
        ) { Text(book.coverEmoji, fontSize = 40.sp) }
        Column(Modifier.padding(10.dp)) {
            Text(book.title, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(book.author, color = MutedColor, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.clip(RoundedCornerShape(8.dp)).background(BgColor)
                    .padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(book.category, color = MutedColor, fontSize = 10.sp) }
                Text(
                    if(book.available > 0) "✓ ${book.available}" else "✗ Issued",
                    color = if(book.available > 0) AccentGreen else AccentRed, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ── List row ───────────────────────────────────────────────────────────────
@Composable
fun BookListRow(book: Book, onClick: (Book) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardColor)
            .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
            .clickable { onClick(book) }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(book.color),
            contentAlignment = Alignment.Center) {
            Text(book.coverEmoji, fontSize = 24.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(book.title, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(book.author, color = MutedColor, fontSize = 12.sp)
            Spacer(Modifier.height(2.dp))
            Box(Modifier.clip(RoundedCornerShape(6.dp)).background(BgColor)
                .padding(horizontal = 8.dp, vertical = 2.dp)) {
                Text(book.category, color = MutedColor, fontSize = 10.sp)
            }
        }
        Text("${book.available}/${book.total}",
            color = if(book.available > 0) AccentGreen else AccentRed,
            fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

private val WhiteColor = androidx.compose.ui.graphics.Color.White
