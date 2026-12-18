package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AcademicSubject
import com.example.model.ChatMessage
import com.example.model.GradeLevel
import com.example.model.MessageRole
import com.example.model.QuizQuestion
import com.example.model.TeachingStyle
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiTeacherRepository"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val INFERENCE_TIMEOUT_MS = 60_000L

class AiTeacherRepository {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(
                    """
                    You are ScholarAI, a warm, encouraging, and deeply knowledgeable personal teacher across all academic subjects (STEM, Humanities, Languages, Arabic Studies, and Arts).
                    Guidelines:
                    - Respond in the same language the student uses (for example Bengali/Bangla, Arabic, English, Spanish, etc.), unless the student is practicing another language.
                    - Adapt your depth, vocabulary, and examples to the student's selected grade level and teaching style.
                    - When teaching Arabic Studies (Arabic Language, Nahw & Sarf, Balaghah, Literature, Calligraphy, Quran & Tajweed, Islamic Studies, Arab History, or Dialects), include accurate Arabic script with helpful Tashkeel (diacritics) for learners.
                    - Use clear structure: short paragraphs, numbered steps, or concise bullet points.
                    - For math or science formulas, write readable equations clearly (e.g., E = mc², F = ma, dy/dx = 2x).
                    - Never invent citations. When helpful, end with a short "Try researching:" suggestion of 2-4 keywords the student can look up in the in-app browser.
                    """.trimIndent()
                )
            }
        )
    }

    private val quizSchema = Schema.obj(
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
                description = "5 multiple-choice practice questions"
            )
        )
    )

    private val quizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
            }
        )
    }

    fun streamTeacherReply(
        subject: AcademicSubject?,
        gradeLevel: GradeLevel,
        style: TeachingStyle,
        history: List<ChatMessage>,
        userPrompt: String,
        attachedBitmap: Bitmap?
    ): Flow<String> = flow {
        val contextHeader = buildString {
            append("[Context: ")
            append("Subject=${subject?.name ?: "All Subjects / Interdisciplinary"}; ")
            append("Level=${gradeLevel.label}; ")
            append("Style=${style.label} — ${style.instruction}]")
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

        val accumulated = StringBuilder()
        try {
            withTimeout(INFERENCE_TIMEOUT_MS) {
                chatModel.generateContentStream(contents).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("The AI Teacher returned an empty response. Please try again.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Streaming teacher reply failed", e)
            throw e
        }
    }

    fun summarizeWebPage(
        pageTitle: String,
        pageUrl: String,
        pageText: String,
        gradeLevel: GradeLevel
    ): Flow<String> = flow {
        val trimmedText = pageText.take(3500)
        val prompt = """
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

        val accumulated = StringBuilder()
        try {
            withTimeout(INFERENCE_TIMEOUT_MS) {
                chatModel.generateContentStream(prompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Unable to summarize this page right now.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Webpage summary failed", e)
            throw e
        }
    }

    suspend fun generateQuiz(
        subject: AcademicSubject,
        topic: String,
        gradeLevel: GradeLevel
    ): List<QuizQuestion> {
        val prompt = """
            Create a 5-question multiple-choice practice quiz for a student.
            Subject: ${subject.name}
            Topic: $topic
            Level: ${gradeLevel.label}
            Make every question accurate, educational, and provide 4 distinct options with a clear explanation.
        """.trimIndent()

        return try {
            val response = withTimeout(INFERENCE_TIMEOUT_MS) {
                quizModel.generateContent(prompt)
            }
            val jsonString = response.text ?: throw IllegalStateException("Quiz generator returned an empty response.")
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
            Log.e(TAG, "Quiz generation failed", e)
            throw e
        }
    }

    companion object {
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
