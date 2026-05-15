package com.nammapustaka.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammapustaka.data.*
import com.nammapustaka.ui.screens.*
import com.nammapustaka.ui.theme.*
import com.nammapustaka.viewmodel.LibraryViewModel

sealed class Screen(val route: String, val icon: String, val label: String) {
    object Home        : Screen("home",        "🏠", "Home")
    object Catalog     : Screen("catalog",     "📚", "Catalog")
    object Borrow      : Screen("borrow",      "🔄", "Issue/Return")
    object Leaderboard : Screen("leaderboard", "🏆", "Leaders")
    object Dashboard   : Screen("dashboard",   "📊", "Dashboard")
}

@Composable
fun BottomNav(current: String, isTeacher: Boolean, onSelect: (String) -> Unit) {
    val items = buildList {
        add(Screen.Home); add(Screen.Catalog)
        if (isTeacher) { add(Screen.Borrow); add(Screen.Dashboard) }
        add(Screen.Leaderboard)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceColor)
            .border(1.dp, BorderColor, RoundedCornerShape(0.dp))
            .padding(vertical = 8.dp)
            .navigationBarsPadding(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        items.forEach { screen ->
            val active = current == screen.route
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(screen.route) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(screen.icon, fontSize = 22.sp)
                Text(screen.label,
                    color = if (active) AccentOrange else MutedColor,
                    fontSize = 10.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
fun TopBar(role: String, onLogout: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceColor)
            .border(1.dp, BorderColor, RoundedCornerShape(0.dp))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("📚", fontSize = 20.sp)
            Text("ನಮ್ಮ ಪುಸ್ತಕ",
                color = AccentOrange, fontWeight = FontWeight.Black, fontSize = 18.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(KannadaPurple.copy(.15f))
                .border(1.dp, KannadaPurple, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 3.dp)) {
                Text(if (role == "teacher") "👩‍🏫 Teacher" else "👨‍🎓 Student",
                    color = KannadaPurple, fontSize = 11.sp)
            }
            Box(modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                .clickable { onLogout() }
                .padding(horizontal = 10.dp, vertical = 3.dp)) {
                Text("Logout", color = MutedColor, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun AppNavHost(session: UserSession, vm: LibraryViewModel, onLogout: () -> Unit) {
    var currentRoute  by remember { mutableStateOf("home") }
    var selectedBook  by remember { mutableStateOf<Book?>(null) }

    val books        by vm.books.collectAsState()
    val transactions by vm.transactions.collectAsState()
    val reviews      by vm.reviews.collectAsState()
    val students     by vm.students.collectAsState()

    val isTeacher = session is UserSession.TeacherSession
    val role      = if (isTeacher) "teacher" else "student"

    Column(Modifier.fillMaxSize().background(BgColor)) {
        TopBar(role = role, onLogout = onLogout)

        Box(Modifier.weight(1f)) {
            if (selectedBook != null) {
                BookDetailScreen(
                    book      = selectedBook!!,
                    reviews   = reviews,
                    role      = role,
                    vm        = vm,
                    onBack    = { selectedBook = null; vm.clearAi() },
                    onReserve = { selectedBook = null }
                )
            } else {
                when (currentRoute) {
                    "home"        -> HomeScreen(
                        session, books, transactions, students
                    ) { currentRoute = it }
                    "catalog"     -> CatalogScreen(books) { selectedBook = it }
                    "borrow"      -> BorrowScreen(books, students, transactions, vm)
                    "leaderboard" -> LeaderboardScreen(students)
                    "dashboard"   -> DashboardScreen(books, transactions, students, vm)
                }
            }
        }

        if (selectedBook == null) {
            BottomNav(currentRoute, isTeacher) {
                currentRoute = it
                vm.clearAi()
            }
        }
    }
}