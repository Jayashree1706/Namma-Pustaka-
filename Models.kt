package com.nammapustaka.data

import androidx.compose.ui.graphics.Color

// ── Domain models ──────────────────────────────────────────────────────────

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val category: String,
    val coverEmoji: String,
    val total: Int,
    val issued: Int,
    val color: Color
) {
    val available get() = total - issued
}

data class Student(
    val id: Int,
    val name: String,
    val roll: String,
    val className: String,
    val booksRead: Int,
    val avatarEmoji: String
)

data class Transaction(
    val id: Int,
    val bookId: Int,
    val studentId: Int,
    val issuedDate: String,
    val dueDate: String,
    val returnedDate: String? = null
)

data class Review(
    val bookId: Int,
    val studentId: Int,
    val stars: Int,
    val text: String,
    val date: String
)

sealed class UserSession {
    data class StudentSession(val student: Student) : UserSession()
    data class TeacherSession(val name: String = "Mrs. Lakshmi Devi") : UserSession()
}

data class Badge(val name: String, val emoji: String, val threshold: Int)

val ALL_BADGES = listOf(
    Badge("Book Worm",    "🐛", 5),
    Badge("Speed Reader", "⚡", 10),
    Badge("Scholar",      "🎓", 15),
    Badge("Legend",       "🏆", 20),
)

fun getBadge(booksRead: Int): Badge? =
    ALL_BADGES.filter { booksRead >= it.threshold }.maxByOrNull { it.threshold }

val CATEGORIES = listOf("All", "Story", "Biography", "Science", "History", "Poetry")
