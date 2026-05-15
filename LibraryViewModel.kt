package com.nammapustaka.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammapustaka.data.*
import com.nammapustaka.network.ClaudeApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class LibraryViewModel : ViewModel() {

    // ── Auth ───────────────────────────────────────────────────────────────
    private val _session = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = _session.asStateFlow()
    private val _isTeacher = MutableStateFlow(false)
    val isTeacher: StateFlow<Boolean> = _isTeacher.asStateFlow()

    private val _students = MutableStateFlow(SAMPLE_STUDENTS.toMutableList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()

    fun login(role: String, credential: String, name: String = "", className: String = ""): Boolean {
        return if (role == "teacher") {
            _session.value = UserSession.TeacherSession(
                name = if (name.isNotBlank()) name else "Teacher"
            )
            true
        } else {
            // Check only real students (not demo students)
            val realStudents = _students.value.filter {
                !it.roll.startsWith("DEMO")
            }
            val existingRealStudent = realStudents.find { it.roll == credential }

            if (existingRealStudent != null) {
                // Same real student logging in again
                _session.value = UserSession.StudentSession(existingRealStudent)
            } else {
                // Brand new real student
                val student = Student(
                    id = System.currentTimeMillis().toInt(),
                    name = if (name.isNotBlank()) name else "Student $credential",
                    roll = credential,
                    className = if (className.isNotBlank()) className else "8A",
                    booksRead = 0,
                    avatarEmoji = "👨‍🎓"
                )
                val updatedList = _students.value.toMutableList()
                updatedList.add(student)
                _students.value = updatedList
                _session.value = UserSession.StudentSession(student)
            }
            true
        }
    }

    fun logout() { _session.value = null }

    // ── Books ──────────────────────────────────────────────────────────────
    private val _books = MutableStateFlow(SAMPLE_BOOKS)
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    // ── Transactions ───────────────────────────────────────────────────────
    private val _transactions = MutableStateFlow(SAMPLE_TRANSACTIONS.toMutableList())
    val transactions: StateFlow<MutableList<Transaction>> = _transactions.asStateFlow()

    fun issueBook(bookId: Int, studentId: Int) {
        val dueDate = LocalDate.now().plusDays(14).toString()
        val newTx = Transaction(
            id         = System.currentTimeMillis().toInt(),
            bookId     = bookId,
            studentId  = studentId,
            issuedDate = LocalDate.now().toString(),
            dueDate    = dueDate
        )
        _transactions.value = (_transactions.value + newTx).toMutableList()
        _books.value = _books.value.map { if (it.id == bookId) it.copy(issued = it.issued + 1) else it }
    }

    fun returnBook(transactionId: Int) {
        _transactions.value = _transactions.value.map {
            if (it.id == transactionId) it.copy(returnedDate = LocalDate.now().toString()) else it
        }.toMutableList()
        val tx = _transactions.value.find { it.id == transactionId }
        tx?.let { t ->
            _books.value = _books.value.map { if (it.id == t.bookId) it.copy(issued = it.issued - 1) else it }
        }
    }

    // ── Reviews ────────────────────────────────────────────────────────────
    private val _reviews = MutableStateFlow(SAMPLE_REVIEWS.toMutableList())
    val reviews: StateFlow<MutableList<Review>> = _reviews.asStateFlow()

    fun addReview(review: Review) {
        _reviews.value = (_reviews.value + review).toMutableList()
    }

    // ── AI helpers ─────────────────────────────────────────────────────────
    private val _aiText    = MutableStateFlow("")
    val aiText: StateFlow<String> = _aiText.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    fun clearAi() { _aiText.value = ""; _aiLoading.value = false }

    fun generateBookSummary(book: Book) {
        viewModelScope.launch {
            _aiLoading.value = true; _aiText.value = ""
            val result = ClaudeApiService.ask(
                ClaudeApiService.bookSummaryPrompt(book.title, book.author, book.category)
            )
            _aiText.value  = result.getOrElse { "Error: ${it.message}" }
            _aiLoading.value = false
        }
    }

    fun generateRecommendations(returned: Book) {
        viewModelScope.launch {
            _aiLoading.value = true; _aiText.value = ""
            val catalog = _books.value.filter { it.id != returned.id }.map { it.title }
            val result  = ClaudeApiService.ask(
                ClaudeApiService.recommendationsPrompt(returned.title, returned.author, catalog)
            )
            _aiText.value   = result.getOrElse { "Error: ${it.message}" }
            _aiLoading.value = false
        }
    }

    fun generateWeeklyReport() {
        viewModelScope.launch {
            _aiLoading.value = true; _aiText.value = ""
            val books   = _books.value
            val txs     = _transactions.value
            val issued  = txs.count { it.returnedDate == null }
            val overdue = txs.count { it.returnedDate == null && isOverdue(it.dueDate) }
            val topReader = SAMPLE_STUDENTS.maxByOrNull { it.booksRead }!!
            val popularCats = CATEGORIES.drop(1)
                .map { c -> c to books.count { it.category == c } }
                .sortedByDescending { it.second }.take(3).map { it.first }
            val result = ClaudeApiService.ask(
                ClaudeApiService.weeklyReportPrompt(
                    books.sumOf { it.total }, issued, overdue,
                    SAMPLE_STUDENTS.size, topReader.name, topReader.booksRead, popularCats
                )
            )
            _aiText.value   = result.getOrElse { "Error: ${it.message}" }
            _aiLoading.value = false
        }
    }

    // ── Utilities ──────────────────────────────────────────────────────────
    fun isOverdue(dueDate: String): Boolean =
        try { LocalDate.parse(dueDate).isBefore(LocalDate.now()) } catch (e: Exception) { false }
}
