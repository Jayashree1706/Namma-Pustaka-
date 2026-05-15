package com.nammapustaka.data

import androidx.compose.ui.graphics.Color

val SAMPLE_BOOKS = listOf(
    Book(1,  "Malgudi Days",              "R.K. Narayan",         "Story",     "📖", 3, 1, Color(0xFF7C3AED)),
    Book(2,  "Wings of Fire",             "A.P.J. Abdul Kalam",   "Biography", "🚀", 2, 2, Color(0xFF0369A1)),
    Book(3,  "The Blue Umbrella",         "Ruskin Bond",          "Story",     "☂️", 4, 0, Color(0xFF0F766E)),
    Book(4,  "Chandamama Stories",        "Various",              "Story",     "🌙", 5, 3, Color(0xFFB45309)),
    Book(5,  "My Experiments with Truth", "M.K. Gandhi",          "Biography", "🕊️", 2, 1, Color(0xFF065F46)),
    Book(6,  "Panchatantra Tales",        "Vishnu Sharma",        "Story",     "🐘", 6, 2, Color(0xFF7E1D1D)),
    Book(7,  "Science for Kids",          "NCERT",                "Science",   "🔬", 3, 0, Color(0xFF1D4ED8)),
    Book(8,  "History of India",          "Bipan Chandra",        "History",   "🏛️", 2, 1, Color(0xFF5B21B6)),
    Book(9,  "Kannada Kavyagalu",         "D.V. Gundappa",        "Poetry",    "🌸", 3, 1, Color(0xFF9D174D)),
    Book(10, "Animal Kingdom",            "WWF India",            "Science",   "🦁", 4, 0, Color(0xFF166534)),
    Book(11, "Folk Tales of Karnataka",   "Various",              "Story",     "🎭", 3, 2, Color(0xFF92400E)),
    Book(12, "Stars and Planets",         "ISRO Publications",    "Science",   "⭐", 2, 1, Color(0xFF1E3A5F)),
    Book(13, "Computer networking",       "James kurkose",        "technical", `"⭐", 2, 1, Color(0xFF1E3A5F)),
)



val SAMPLE_STUDENTS = listOf(
    Student(1, "Aisha Patel",  "DEMO001", "8A", 12, "👧"),
    Student(2, "Ravi Kumar",   "DEMO002", "7B",  9, "👦"),
    Student(3, "Priya Sharma", "DEMO003", "9A", 15, "👧"),
    Student(4, "Arjun Nayak",  "DEMO004", "8B",  7, "👦"),
    Student(5, "Kavya Rao",    "DEMO005", "6A", 11, "👧"),
)

val SAMPLE_TRANSACTIONS = mutableListOf(
    Transaction(1, 1, 2, "2026-04-10", "2026-04-24"),
    Transaction(2, 2, 1, "2026-04-15", "2026-04-29"),
    Transaction(3, 4, 3, "2026-04-01", "2026-04-15"),
    Transaction(4, 5, 4, "2026-04-20", "2026-05-04"),
    Transaction(5, 9, 5, "2026-04-18", "2026-05-02"),
)

val SAMPLE_REVIEWS = mutableListOf(
    Review(6, 1, 5, "Loved the Panchatantra tales, very engaging!", "2026-04-28"),
    Review(3, 2, 4, "Blue Umbrella was a lovely short read.",        "2026-04-22"),
)
