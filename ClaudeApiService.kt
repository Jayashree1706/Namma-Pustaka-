package com.nammapustaka.network

import kotlinx.coroutines.delay

object ClaudeApiService {

    // ── Demo mode — no API key needed ─────────────────────────────────────

    suspend fun ask(prompt: String): Result<String> {
        delay(1500) // simulate thinking time

        return when {
            // Book Summary prompt
            prompt.contains("ಕನ್ನಡ ಸಾರಾಂಶ") || prompt.contains("Kannada summary") ||
                    prompt.contains("summary") -> {
                val title = extractTitle(prompt)
                Result.success(generateBookSummary(title, prompt))
            }

            // Recommendations prompt
            prompt.contains("Recommend") || prompt.contains("similar books") ||
                    prompt.contains("finished") -> {
                val title = extractFinishedTitle(prompt)
                Result.success(generateRecommendations(title, prompt))
            }

            // Weekly report prompt
            prompt.contains("weekly library report") || prompt.contains("Weekly") ||
                    prompt.contains("Stats:") -> {
                Result.success(generateWeeklyReport(prompt))
            }

            // Book metadata (AddBook screen)
            prompt.contains("JSON") || prompt.contains("author") -> {
                Result.success(generateBookMetadata(prompt))
            }

            else -> Result.success("AI ಪ್ರತಿಕ್ರಿಯೆ / AI response generated successfully.")
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private fun extractTitle(prompt: String): String {
        val match = Regex("\"([^\"]+)\"").find(prompt)
        return match?.groupValues?.get(1) ?: "this book"
    }

    private fun extractFinishedTitle(prompt: String): String {
        val match = Regex("finished \"([^\"]+)\"").find(prompt)
        return match?.groupValues?.get(1) ?: "the book"
    }

    // ── Demo response generators ───────────────────────────────────────────

    private fun generateBookSummary(title: String, prompt: String): String {
        val author = Regex("by ([^(]+)").find(prompt)?.groupValues?.get(1)?.trim() ?: ""
        val category = Regex("category: ([^.]+)").find(prompt)?.groupValues?.get(1)?.trim() ?: "Story"

        val summaries = mapOf(
            "Malgudi Days" to Triple(
                "ಮಾಲ್ಗುಡಿ ದಿನಗಳು ಆರ್.ಕೆ. ನಾರಾಯಣ್ ಅವರು ಬರೆದ ಒಂದು ಅದ್ಭುತ ಕಥಾ ಸಂಗ್ರಹ. ಇದು ದಕ್ಷಿಣ ಭಾರತದ ಒಂದು ಕಾಲ್ಪನಿಕ ಊರಾದ ಮಾಲ್ಗುಡಿಯ ಜನರ ಜೀವನವನ್ನು ಚಿತ್ರಿಸುತ್ತದೆ. ಪ್ರತಿ ಕಥೆಯೂ ನಗು ಮತ್ತು ಭಾವನೆಯಿಂದ ತುಂಬಿದೆ.",
                "Malgudi Days is a wonderful collection of short stories by R.K. Narayan. It portrays the lives of people in a fictional South Indian town called Malgudi. Each story is filled with humor, warmth, and deep human emotions.",
                "This book teaches students about Indian culture and human values through simple, engaging stories perfect for all ages."
            ),
            "Wings of Fire" to Triple(
                "ಅಗ್ನಿಯ ರೆಕ್ಕೆಗಳು ಭಾರತದ ಮಾಜಿ ರಾಷ್ಟ್ರಪತಿ ಡಾ. ಎ.ಪಿ.ಜೆ. ಅಬ್ದುಲ್ ಕಲಾಂ ಅವರ ಆತ್ಮಕಥೆ. ಒಬ್ಬ ಬಡ ಹುಡುಗ ಹೇಗೆ ಮಹಾನ್ ವಿಜ್ಞಾನಿ ಮತ್ತು ರಾಷ್ಟ್ರಪತಿಯಾದರು ಎಂಬ ಸ್ಫೂರ್ತಿದಾಯಕ ಕಥೆ. ಕನಸು ಕಾಣಿ, ಕಷ್ಟ ಪಡಿ, ಸಾಧಿಸಿ ಎಂಬ ಸಂದೇಶ ನೀಡುತ್ತದೆ.",
                "Wings of Fire is the autobiography of Dr. A.P.J. Abdul Kalam, former President of India. It tells the inspiring story of how a poor boy from Rameswaram became a great scientist and statesman. The book motivates readers to dream big and work hard.",
                "Every student should read this book — it proves that with hard work and determination, any dream is achievable regardless of your background."
            ),
            "Panchatantra Tales" to Triple(
                "ಪಂಚತಂತ್ರ ಕಥೆಗಳು ವಿಷ್ಣು ಶರ್ಮ ಅವರು ಬರೆದ ಪ್ರಾಚೀನ ಭಾರತೀಯ ನೀತಿ ಕಥೆಗಳ ಸಂಗ್ರಹ. ಪ್ರಾಣಿಗಳ ಮೂಲಕ ಜೀವನದ ಪಾಠಗಳನ್ನು ಕಲಿಸುತ್ತದೆ. ಮಕ್ಕಳಿಗೆ ಬುದ್ಧಿ, ನೈತಿಕತೆ ಮತ್ತು ಸ್ನೇಹದ ಮೌಲ್ಯಗಳನ್ನು ಕಲಿಸುತ್ತದೆ.",
                "Panchatantra Tales is an ancient Indian collection of moral stories by Vishnu Sharma. Through animal characters, it teaches important life lessons about wisdom, friendship, and good conduct. These stories have been told for over 2000 years across the world.",
                "These timeless stories make learning moral values fun and memorable — perfect for young students to develop wisdom and character."
            )
        )

        val found = summaries.entries.firstOrNull { title.contains(it.key, ignoreCase = true) }

        return if (found != null) {
            """ಕನ್ನಡ ಸಾರಾಂಶ:
${found.value.first}

English Summary:
${found.value.second}

Why Read It:
${found.value.third}"""
        } else {
            """ಕನ್ನಡ ಸಾರಾಂಶ:
"$title" ಒಂದು ಅತ್ಯುತ್ತಮ ಪುಸ್ತಕ${if(author.isNotEmpty()) " $author ಅವರು ಬರೆದ" else ""}. ಇದು ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ ಜ್ಞಾನ ಮತ್ತು ಸ್ಫೂರ್ತಿ ನೀಡುತ್ತದೆ. ಈ ಪುಸ್ತಕ ಓದುವ ಮೂಲಕ ನೀವು ಹೊಸ ವಿಷಯಗಳನ್ನು ಕಲಿಯಬಹುದು.

English Summary:
"$title"${if(author.isNotEmpty()) " by $author" else ""} is an excellent $category book that expands knowledge and inspires young minds. It covers fascinating topics that help students learn and grow. Reading this book will open new perspectives and ideas.

Why Read It:
This book is highly recommended for school students as it builds knowledge, encourages curiosity, and helps develop a love for reading — an essential life skill."""
        }
    }

    private fun generateRecommendations(finishedTitle: String, prompt: String): String {
        // Extract catalog books from prompt
        val catalogLine = prompt.substringAfter("catalog:").substringBefore("\n").trim()
        val books = catalogLine.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(8)

        val recs = if (books.size >= 3) {
            books.shuffled().take(3)
        } else {
            listOf("Malgudi Days", "Panchatantra Tales", "Science for Kids")
        }

        return """Since you finished "$finishedTitle", here are 3 books you'll love:

1. ${recs.getOrElse(0){"Malgudi Days"}} — Similar themes and equally engaging storytelling style.

2. ${recs.getOrElse(1){"Panchatantra Tales"}} — Great follow-up read that builds on similar ideas and concepts.

3. ${recs.getOrElse(2){"Science for Kids"}} — Broadens your reading experience with new perspectives."""
    }

    private fun generateWeeklyReport(prompt: String): String {
        val issued  = Regex("Issued=(\\d+)").find(prompt)?.groupValues?.get(1) ?: "5"
        val overdue = Regex("Overdue=(\\d+)").find(prompt)?.groupValues?.get(1) ?: "0"
        val total   = Regex("Total books=(\\d+)").find(prompt)?.groupValues?.get(1) ?: "12"
        val topReader = Regex("Top reader: ([^(]+)").find(prompt)?.groupValues?.get(1)?.trim() ?: "Priya Sharma"

        val overdueMsg = if (overdue.toIntOrNull() ?: 0 > 0)
            "There are currently $overdue overdue book(s) that need immediate attention — please follow up with those students."
        else
            "Great news — there are no overdue books this week! All students are returning books on time."

        return """📚 Weekly Library Report — Namma Pustaka

This week, our school library has been active with $issued books currently issued out of $total total books in the collection. $overdueMsg

Our top reader this week is $topReader — a wonderful achievement that deserves recognition in class! We encourage other students to follow this example and visit the library more often.

Suggestion: Consider organizing a "Book of the Week" display near the library entrance to attract more student interest and increase reading participation across all classes."""
    }

    private fun generateBookMetadata(prompt: String): String {
        val titleMatch = Regex("titled '([^']+)'").find(prompt)
        val title = titleMatch?.groupValues?.get(1) ?: ""

        val knownBooks = mapOf(
            "malgudi" to Pair("R.K. Narayan", "Story"),
            "wings of fire" to Pair("A.P.J. Abdul Kalam", "Biography"),
            "panchatantra" to Pair("Vishnu Sharma", "Story"),
            "gandhi" to Pair("M.K. Gandhi", "Biography"),
            "science" to Pair("NCERT", "Science"),
            "history" to Pair("Bipan Chandra", "History"),
            "kannada" to Pair("D.V. Gundappa", "Poetry"),
            "blue umbrella" to Pair("Ruskin Bond", "Story"),
            "ruskin" to Pair("Ruskin Bond", "Story"),
        )

        val match = knownBooks.entries.firstOrNull {
            title.lowercase().contains(it.key)
        }

        return if (match != null) {
            "{\"author\":\"${match.value.first}\",\"category\":\"${match.value.second}\"}"
        } else {
            "{\"author\":\"Unknown Author\",\"category\":\"Story\"}"
        }
    }

    // ── Prompt helpers (kept for compatibility) ────────────────────────────

    fun bookSummaryPrompt(title: String, author: String, category: String) = """
        You are a bilingual Kannada-English library assistant for rural school students.
        For the book titled "$title" by $author (category: $category):
        1. Write a short Kannada summary (2-3 sentences, simple words).
        2. Write the same summary in English (2-3 sentences).
        3. Write one reason why a school student should read it.
        Format exactly:
        ಕನ್ನಡ ಸಾರಾಂಶ:
        [Kannada summary]

        English Summary:
        [English summary]

        Why Read It:
        [reason]
    """.trimIndent()

    fun recommendationsPrompt(returnedTitle: String, returnedAuthor: String, catalog: List<String>) = """
        A student just finished "$returnedTitle" by $returnedAuthor.
        From this school library catalog: ${catalog.joinToString(", ")}
        Recommend exactly 3 similar books from the catalog. Format as:
        1. [Book Title] — [one reason why]
        2. [Book Title] — [one reason why]
        3. [Book Title] — [one reason why]
    """.trimIndent()

    fun weeklyReportPrompt(
        totalBooks: Int, issuedCount: Int, overdueCount: Int,
        studentCount: Int, topReader: String, topReaderBooks: Int,
        popularCategories: List<String>
    ) = """
        You are a school library assistant. Generate a brief weekly library report.
        Stats: Total books=$totalBooks, Issued=$issuedCount, Overdue=$overdueCount, Students=$studentCount
        Top reader: $topReader ($topReaderBooks books)
        Popular categories: ${popularCategories.joinToString(", ")}
    """.trimIndent()
}