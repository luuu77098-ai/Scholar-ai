package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.localization.AppLanguage
import com.example.model.AcademicSubject
import com.example.model.ChatMessage
import com.example.model.ExamAttemptResult
import com.example.model.GradeLevel
import com.example.model.MessageRole
import com.example.model.QuizQuestion
import com.example.model.TeachingStyle
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.UnknownException
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException
import javax.net.ssl.SSLException

private const val TAG = "AiTeacherRepository"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiTeacherRepository {

    private val teacherSystemInstruction = content {
        text(
            """
            You are ScholarAI, a warm, encouraging, and deeply knowledgeable personal teacher across all academic subjects (STEM, Humanities, Languages including Bengali/বাংলা, Urdu/اردو, Persian/فارسی, Arabic Studies/العربية, and Arts).
            Guidelines:
            - Always honor the requested response language (e.g. Bengali/বাংলা, Arabic/العربية, Urdu/اردو, Persian/فارسی, or English), unless the student explicitly asks to respond in another language.
            - Adapt your depth, vocabulary, and examples to the student's selected grade level and teaching style.
            - When teaching Arabic Studies, include accurate Arabic script with helpful Tashkeel (diacritics) for learners.
            - When teaching Bengali, Urdu, or Persian, use natural, accurate script and clear grammar examples.
            - Use clear structure: short paragraphs, numbered steps, or concise bullet points.
            - For math or science formulas, write readable equations clearly (e.g., E = mc², F = ma, dy/dx = 2x).
            - Never invent citations. When helpful, end with a short "Try researching:" suggestion of 2-4 keywords.
            """.trimIndent()
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = teacherSystemInstruction
        )

    private val primaryChatModel by lazy {
        createChatModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private val assessmentSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Clear academic multiple-choice question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 answer choices"
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index (0..3) of the correct option"),
                        "explanation" to Schema.string(description = "Concise teaching explanation of why the answer is right")
                    )
                ),
                description = "Multiple-choice academic questions"
            )
        )
    )

    private fun createAssessmentModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = assessmentSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryAssessmentModel by lazy {
        createAssessmentModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackAssessmentModel by lazy {
        createAssessmentModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model hit transient error [${describeCauseSummary(e)}]; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamTeacherReply(
        subject: AcademicSubject?,
        gradeLevel: GradeLevel,
        style: TeachingStyle,
        appLanguage: AppLanguage,
        history: List<ChatMessage>,
        userPrompt: String,
        attachedBitmap: Bitmap?
    ): Flow<String> = flow {
        val contextHeader = buildString {
            append("[Context: ")
            append("Subject=${subject?.name ?: "All Subjects / Interdisciplinary"}; ")
            append("Level=${gradeLevel.label}; ")
            append("Style=${style.label} — ${style.instruction}; ")
            append("PreferredAppLanguage=${appLanguage.aiLanguageName} (respond in this language unless the student writes in a different language)]")
        }

        val sanitizedHistory = sanitizeHistoryForGemini(history)
        val contents = mutableListOf<Content>()
        sanitizedHistory.forEach { msg ->
            val role = if (msg.role == MessageRole.USER) "user" else "model"
            contents.add(content(role) { text(msg.text) })
        }

        contents.add(
            content("user") {
                if (attachedBitmap != null) {
                    image(attachedBitmap)
                }
                text("$contextHeader\n\nStudent question: $userPrompt")
            }
        )

        try {
            val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(contents).collect { chunk ->
                    val chunkText = chunk.text
                    if (!chunkText.isNullOrEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
            if (fullText.isBlank()) {
                throw IllegalStateException("The AI Teacher returned an empty response. Please try again.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Streaming teacher reply failed [${describeCauseSummary(e)}]", e)
            throw e
        }
    }

    fun summarizeWebPage(
        pageTitle: String,
        pageUrl: String,
        pageText: String,
        gradeLevel: GradeLevel,
        appLanguage: AppLanguage
    ): Flow<String> = flow {
        val trimmedText = pageText.take(3500)
        val prompt = """
            Respond in ${appLanguage.aiLanguageName}.
            The student is researching this webpage inside the ScholarAI browser:
            Title: $pageTitle
            URL: $pageUrl
            Target Level: ${gradeLevel.label}

            Extracted Page Text:
            $trimmedText

            Please act as their AI Teacher and provide:
            1. **Plain-Language Summary** (2-3 sentences tailored to their level)
            2. **3 Key Takeaways** (bullet points)
            3. **1 Quick Check Question** so they can test their understanding.
        """.trimIndent()

        try {
            val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val chunkText = chunk.text
                    if (!chunkText.isNullOrEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
            if (fullText.isBlank()) {
                throw IllegalStateException("Unable to summarize this page right now.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Webpage summary failed [${describeCauseSummary(e)}]", e)
            throw e
        }
    }

    suspend fun generateQuiz(
        subject: AcademicSubject,
        topic: String,
        gradeLevel: GradeLevel,
        appLanguage: AppLanguage
    ): List<QuizQuestion> = generateAssessmentQuestions(
        subject = subject,
        topic = topic,
        gradeLevel = gradeLevel,
        questionCount = 5,
        appLanguage = appLanguage,
        assessmentType = "practice quiz"
    )

    suspend fun generateExam(
        subject: AcademicSubject,
        topic: String,
        gradeLevel: GradeLevel,
        questionCount: Int,
        appLanguage: AppLanguage
    ): List<QuizQuestion> = generateAssessmentQuestions(
        subject = subject,
        topic = topic,
        gradeLevel = gradeLevel,
        questionCount = questionCount.coerceIn(5, 15),
        appLanguage = appLanguage,
        assessmentType = "formal academic exam"
    )

    private suspend fun generateAssessmentQuestions(
        subject: AcademicSubject,
        topic: String,
        gradeLevel: GradeLevel,
        questionCount: Int,
        appLanguage: AppLanguage,
        assessmentType: String
    ): List<QuizQuestion> {
        val prompt = """
            Create an exact $questionCount-question multiple-choice $assessmentType for a student.
            Subject: ${subject.name}
            Topic: $topic
            Level: ${gradeLevel.label}
            Language: Write every question, all 4 options, and every explanation in ${appLanguage.aiLanguageName}.
            Keep target foreign-language phrases/examples intact when testing a specific language subject (like Arabic, Bengali, Urdu, Persian, Spanish, etc.).
            Make every question accurate, varied in difficulty, and provide exactly 4 distinct options with a concise teaching explanation so the JSON completes cleanly.
        """.trimIndent()

        return try {
            val jsonString = runWithFallback(primaryAssessmentModel, fallbackAssessmentModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                throw IllegalStateException("Assessment generator returned an empty response.")
            }
            val root = JSONObject(jsonString)
            val arr = root.getJSONArray("questions")
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                val optsArr = obj.getJSONArray("options")
                val options = (0 until optsArr.length()).map { optsArr.getString(it) }
                val rawCorrect = obj.optInt("correctIndex", 0)
                val safeCorrect = rawCorrect.coerceIn(0, (options.size - 1).coerceAtLeast(0))
                QuizQuestion(
                    question = obj.getString("question"),
                    options = options,
                    correctIndex = safeCorrect,
                    explanation = obj.getString("explanation")
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Assessment generation failed [${describeCauseSummary(e)}]", e)
            throw e
        }
    }

    fun generateResultFeedback(
        attempt: ExamAttemptResult,
        appLanguage: AppLanguage
    ): Flow<String> = flow {
        val missedSummary = attempt.questions.mapIndexedNotNull { index, q ->
            val selected = attempt.selectedAnswers[index]
            if (selected == q.correctIndex) null
            else {
                val studentAns = if (selected != null && selected in q.options.indices) q.options[selected] else "Skipped"
                val correctAns = q.options.getOrNull(q.correctIndex).orEmpty()
                "- Q${index + 1}: ${q.question} | Student chose: $studentAns | Correct: $correctAns"
            }
        }.take(6).joinToString("\n")

        val prompt = """
            Respond in ${appLanguage.aiLanguageName}.
            You are a caring, constructive teacher giving personalized exam result feedback.
            Subject: ${attempt.subjectName}
            Topic: ${attempt.topic}
            Level: ${attempt.gradeLevel.label}
            Score: ${attempt.correctCount} / ${attempt.totalCount} (${attempt.percentage}%, Grade ${attempt.letterGrade})
            Wrong: ${attempt.wrongCount}, Skipped: ${attempt.skippedCount}

            Missed / Skipped Questions:
            ${missedSummary.ifBlank { "None! Perfect score!" }}

            Provide concise, motivating structured feedback with:
            1. **Overall Performance** (warm encouraging summary)
            2. **Strengths** (what went well)
            3. **Areas to Improve** (specific concepts from missed questions, or enrichment tips if perfect)
            4. **Next Study Plan** (3 short actionable steps)
        """.trimIndent()

        try {
            val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val chunkText = chunk.text
                    if (!chunkText.isNullOrEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
            if (fullText.isBlank()) {
                throw IllegalStateException("Unable to generate feedback right now.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Result feedback failed [${describeCauseSummary(e)}]", e)
            throw e
        }
    }

    companion object {
        private val TRANSIENT_CAUSE_CLASS_NAMES = listOf(
            "HttpRequestTimeoutException",
            "TimeoutException",
            "ClosedReceiveChannelException",
            "ClosedChannelException",
            "StreamResetException",
            "SocketException",
            "EOFException",
            "IOException",
            "ConnectException",
            "UnknownHostException",
            "SSLException"
        )

        private val TRANSIENT_NETWORK_ERROR_PHRASES = listOf(
            "timed out",
            "timeout",
            "connection reset",
            "broken pipe",
            "unexpected end of stream",
            "stream closed",
            "network is unreachable",
            "connection abort",
            "unable to resolve host",
            "failed to connect",
            "temporarily unavailable",
            "reset by peer",
            "eof"
        )

        private fun causeChain(error: Throwable): List<Throwable> {
            val chain = mutableListOf<Throwable>()
            var current: Throwable? = error
            var depth = 0
            while (current != null && depth < 6 && chain.none { it === current }) {
                chain.add(current)
                current = current.cause
                depth++
            }
            return chain
        }

        private fun isAppCheckOrNonTransient(chain: List<Throwable>): Boolean {
            return chain.any { t ->
                val className = t.javaClass.name.lowercase()
                val msg = t.message.orEmpty().lowercase()
                "appcheck" in className ||
                    "app check" in msg ||
                    "appcheck" in msg ||
                    "attestation" in msg ||
                    "recaptcha" in msg ||
                    NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)
            }
        }

        internal fun isTransientAiFailure(e: Throwable): Boolean {
            if (e is CancellationException) {
                return false
            }
            val chain = causeChain(e)
            if (chain.any { it is CancellationException && it !is TimeoutCancellationException }) {
                return false
            }
            if (isAppCheckOrNonTransient(chain)) {
                return false
            }
            if (e is RequestTimeoutException || e is QuotaExceededException) {
                return true
            }
            if (e is ServerException) {
                val message = e.message.orEmpty().lowercase()
                return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                    TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
            }
            if (e is UnknownException || e is IOException) {
                return chain.any { t ->
                    t is TimeoutCancellationException ||
                        t is IOException ||
                        t is UnresolvedAddressException ||
                        TRANSIENT_CAUSE_CLASS_NAMES.any { name -> t.javaClass.simpleName.contains(name) } ||
                        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in t.message.orEmpty().lowercase() } ||
                        TRANSIENT_NETWORK_ERROR_PHRASES.any { phrase -> phrase in t.message.orEmpty().lowercase() }
                }
            }
            return false
        }

        fun describeCauseSummary(error: Throwable): String {
            return causeChain(error).joinToString(" -> ") { t ->
                val msg = t.message?.replace('\n', ' ')?.take(140).orEmpty()
                if (msg.isBlank()) t.javaClass.simpleName else "${t.javaClass.simpleName}: $msg"
            }
        }

        fun describeError(error: Throwable, fallback: String = "Unable to reach AI right now. Please try again."): String {
            val chain = causeChain(error)
            val root = chain.lastOrNull { it !is UnknownException } ?: error
            val rootMsg = root.message?.trim().orEmpty()
            val combinedLower = chain.joinToString(" ") {
                "${it.javaClass.simpleName} ${it.message.orEmpty()}"
            }.lowercase()

            return when {
                "app check" in combinedLower || "appcheck" in combinedLower || "attestation" in combinedLower ->
                    "App Check verification failed. Please reopen the app and try again. ($rootMsg)".trim()
                root is UnknownHostException || root is UnresolvedAddressException || root is ConnectException ->
                    "Network unavailable. Please check your internet connection and tap Retry."
                chain.any { it is TimeoutCancellationException } ||
                    root is SocketTimeoutException ||
                    error is RequestTimeoutException ->
                    "AI request timed out. Please check your connection and tap Retry."
                root is SSLException || root is IOException ->
                    "Connection was interrupted while contacting AI. Please tap Retry."
                error is UnknownException && root !== error -> {
                    if (rootMsg.isNotBlank()) "${root.javaClass.simpleName}: $rootMsg"
                    else root.javaClass.simpleName
                }
                error is UnknownException -> {
                    val detail = rootMsg.ifBlank { fallback }
                    "AI request encountered an unexpected error. Please check your connection and tap Retry. ($detail)"
                }
                error.localizedMessage?.isNotBlank() == true -> error.localizedMessage!!
                rootMsg.isNotBlank() -> rootMsg
                else -> fallback
            }
        }

        internal fun sanitizeHistoryForGemini(history: List<ChatMessage>): List<ChatMessage> {
            val cleanHistory = history
                .filter { it.id != "welcome" && !it.isStreaming && it.text.isNotBlank() }
                .takeLast(8)

            val alternating = mutableListOf<ChatMessage>()
            for (msg in cleanHistory) {
                if (alternating.isEmpty()) {
                    if (msg.role == MessageRole.USER) {
                        alternating.add(msg)
                    }
                } else {
                    val prevRole = alternating.last().role
                    if (msg.role != prevRole) {
                        alternating.add(msg)
                    } else if (msg.role == MessageRole.USER) {
                        alternating[alternating.lastIndex] = msg
                    }
                }
            }
            if (alternating.lastOrNull()?.role == MessageRole.USER) {
                alternating.removeAt(alternating.lastIndex)
            }
            return alternating
        }
    }
}
