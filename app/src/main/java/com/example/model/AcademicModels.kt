package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ArabicAccent
import com.example.ui.theme.ArtsSkillsAccent
import com.example.ui.theme.HumanitiesAccent
import com.example.ui.theme.LanguagesAccent
import com.example.ui.theme.StemAccent

enum class SubjectCategory(val label: String, val accentColor: Color) {
    STEM("STEM", StemAccent),
    HUMANITIES("Humanities", HumanitiesAccent),
    LANGUAGES("Languages", LanguagesAccent),
    ARABIC_STUDIES("Arabic Studies", ArabicAccent),
    ARTS_SKILLS("Arts & Skills", ArtsSkillsAccent)
}

enum class SubjectIconType {
    MATH,
    PHYSICS,
    CHEMISTRY,
    BIOLOGY,
    COMPUTER_SCIENCE,
    ASTRONOMY,
    HISTORY,
    GEOGRAPHY,
    LITERATURE,
    PHILOSOPHY,
    ECONOMICS,
    PSYCHOLOGY,
    CIVICS,
    LANGUAGE_SPANISH,
    LANGUAGE_FRENCH,
    LANGUAGE_MANDARIN,
    LANGUAGE_JAPANESE,
    LANGUAGE_BENGALI,
    LANGUAGE_URDU,
    LANGUAGE_PERSIAN,
    ENGLISH_RHETORIC,
    ARABIC_LANGUAGE,
    ARABIC_GRAMMAR,
    ARABIC_RHETORIC,
    ARABIC_LITERATURE,
    ARABIC_CALLIGRAPHY,
    QURAN_TAJWEED,
    ISLAMIC_STUDIES,
    ARAB_HISTORY,
    ARABIC_DIALECTS,
    MUSIC,
    ART_HISTORY,
    FINANCE
}

enum class GradeLevel(val label: String, val shortLabel: String) {
    MIDDLE_SCHOOL("Middle School (Grades 6–8)", "Middle"),
    HIGH_SCHOOL("High School (Grades 9–12)", "High School"),
    UNIVERSITY("University / College", "University"),
    CURIOUS_LEARNER("Curious Learner (Everyday)", "General")
}

enum class TeachingStyle(val label: String, val instruction: String) {
    CLEAR_EXPLAIN(
        "Clear Explain",
        "Give a crisp, well-structured explanation with intuitive analogies and a concrete example."
    ),
    SOCRATIC_TUTOR(
        "Socratic Tutor",
        "Guide the student to discover the answer step-by-step by asking helpful guiding questions after brief hints."
    ),
    STEP_BY_STEP(
        "Step-by-Step",
        "Break the solution or concept into numbered, easy-to-follow logical steps from fundamentals to conclusion."
    ),
    EXAM_PREP(
        "Exam Prep",
        "Focus on key definitions, common pitfalls, formulas or dates to remember, and a quick practice check."
    )
}

enum class SearchEngine(
    val label: String,
    val homeUrl: String,
    private val searchTemplate: String
) {
    DUCKDUCKGO(
        label = "DuckDuckGo",
        homeUrl = "https://duckduckgo.com",
        searchTemplate = "https://duckduckgo.com/?q=%s"
    ),
    GOOGLE(
        label = "Google",
        homeUrl = "https://www.google.com",
        searchTemplate = "https://www.google.com/search?q=%s"
    ),
    WIKIPEDIA(
        label = "Wikipedia",
        homeUrl = "https://en.wikipedia.org",
        searchTemplate = "https://en.wikipedia.org/w/index.php?search=%s"
    ),
    GOOGLE_SCHOLAR(
        label = "Scholar",
        homeUrl = "https://scholar.google.com",
        searchTemplate = "https://scholar.google.com/scholar?q=%s"
    ),
    KHAN_ACADEMY(
        label = "Khan Academy",
        homeUrl = "https://www.khanacademy.org",
        searchTemplate = "https://www.khanacademy.org/search?page_search_query=%s"
    ),
    WOLFRAM_ALPHA(
        label = "WolframAlpha",
        homeUrl = "https://www.wolframalpha.com",
        searchTemplate = "https://www.wolframalpha.com/input?i=%s"
    );

    fun buildSearchUrl(query: String): String {
        val encoded = java.net.URLEncoder.encode(query.trim(), "UTF-8")
        return searchTemplate.replace("%s", encoded)
    }
}

data class AcademicSite(
    val title: String,
    val subtitle: String,
    val url: String
)

data class AcademicSubject(
    val id: String,
    val name: String,
    val tagline: String,
    val category: SubjectCategory,
    val iconType: SubjectIconType,
    val topics: List<String>,
    val starterQuestions: List<String>,
    val researchSites: List<AcademicSite>
)

enum class MessageRole {
    USER,
    TEACHER
}

data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val text: String,
    val subjectName: String? = null,
    val hasImage: Boolean = false,
    val suggestedSearchQuery: String? = null,
    val isStreaming: Boolean = false
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class BookmarkItem(
    val title: String,
    val url: String
)

sealed interface TeacherUiState {
    data object Idle : TeacherUiState
    data object Loading : TeacherUiState
    data object Streaming : TeacherUiState
    data class Error(val message: String) : TeacherUiState
}

sealed interface QuizUiState {
    data object Idle : QuizUiState
    data object Loading : QuizUiState
    data class Active(
        val subject: AcademicSubject,
        val topic: String,
        val questions: List<QuizQuestion>,
        val currentIndex: Int = 0,
        val selectedAnswers: Map<Int, Int> = emptyMap(),
        val showExplanation: Boolean = false
    ) : QuizUiState
    data class Completed(
        val subject: AcademicSubject,
        val topic: String,
        val questions: List<QuizQuestion>,
        val selectedAnswers: Map<Int, Int>
    ) : QuizUiState
    data class Error(
        val subject: AcademicSubject,
        val topic: String,
        val message: String
    ) : QuizUiState
}

data class StudentAccount(
    val id: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    val initials: String
        get() = name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "S" }
}

data class ExamAttemptResult(
    val id: String,
    val studentId: String,
    val subjectId: String,
    val subjectName: String,
    val topic: String,
    val gradeLevel: GradeLevel,
    val languageCode: String,
    val questions: List<QuizQuestion>,
    val selectedAnswers: Map<Int, Int>,
    val durationSeconds: Int,
    val elapsedSeconds: Int,
    val completedAt: Long,
    val aiFeedback: String = "",
    val studentRating: Int = 0,
    val studentFeedbackComment: String = ""
) {
    val totalCount: Int get() = questions.size
    val correctCount: Int
        get() = questions.indices.count { i -> selectedAnswers[i] == questions[i].correctIndex }
    val skippedCount: Int
        get() = questions.indices.count { i -> !selectedAnswers.containsKey(i) }
    val wrongCount: Int
        get() = (totalCount - correctCount - skippedCount).coerceAtLeast(0)
    val percentage: Int
        get() = if (totalCount == 0) 0 else ((correctCount * 100f) / totalCount).toInt()
    val letterGrade: String
        get() = when {
            percentage >= 90 -> "A+"
            percentage >= 80 -> "A"
            percentage >= 70 -> "A-"
            percentage >= 60 -> "B"
            percentage >= 50 -> "C"
            percentage >= 40 -> "D"
            else -> "F"
        }
}

sealed interface ExamUiState {
    data object Idle : ExamUiState
    data object Generating : ExamUiState
    data class Active(
        val subject: AcademicSubject,
        val topic: String,
        val gradeLevel: GradeLevel,
        val questions: List<QuizQuestion>,
        val durationSeconds: Int,
        val remainingSeconds: Int,
        val elapsedSeconds: Int = 0,
        val currentIndex: Int = 0,
        val selectedAnswers: Map<Int, Int> = emptyMap(),
        val flaggedIndices: Set<Int> = emptySet()
    ) : ExamUiState
    data class Result(
        val attempt: ExamAttemptResult,
        val isGeneratingFeedback: Boolean = false,
        val feedbackError: String? = null
    ) : ExamUiState
    data class Error(
        val subject: AcademicSubject,
        val topic: String,
        val questionCount: Int,
        val durationMinutes: Int,
        val message: String
    ) : ExamUiState
}

