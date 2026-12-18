package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ExamAttemptResult
import com.example.model.GradeLevel
import com.example.model.QuizQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.examDataStore: DataStore<Preferences> by preferencesDataStore(name = "scholar_exam_history")

class ExamHistoryRepository(private val context: Context) {

    private object Keys {
        val RESULTS_JSON = stringPreferencesKey("results_json")
    }

    fun observeAllResults(): Flow<List<ExamAttemptResult>> = context.examDataStore.data.map { prefs ->
        parseResults(prefs[Keys.RESULTS_JSON]).sortedByDescending { it.completedAt }
    }

    suspend fun saveResult(result: ExamAttemptResult) {
        context.examDataStore.edit { prefs ->
            val current = parseResults(prefs[Keys.RESULTS_JSON]).toMutableList()
            current.removeAll { it.id == result.id }
            current.add(0, result)
            prefs[Keys.RESULTS_JSON] = encodeResults(current.take(60))
        }
    }

    suspend fun updateAiFeedback(attemptId: String, feedback: String) {
        context.examDataStore.edit { prefs ->
            val current = parseResults(prefs[Keys.RESULTS_JSON]).map { item ->
                if (item.id == attemptId) item.copy(aiFeedback = feedback) else item
            }
            prefs[Keys.RESULTS_JSON] = encodeResults(current)
        }
    }

    suspend fun updateStudentFeedback(attemptId: String, rating: Int, comment: String) {
        context.examDataStore.edit { prefs ->
            val current = parseResults(prefs[Keys.RESULTS_JSON]).map { item ->
                if (item.id == attemptId) {
                    item.copy(studentRating = rating.coerceIn(0, 5), studentFeedbackComment = comment.trim())
                } else item
            }
            prefs[Keys.RESULTS_JSON] = encodeResults(current)
        }
    }

    private fun parseResults(raw: String?): List<ExamAttemptResult> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val questionsArr = obj.optJSONArray("questions") ?: JSONArray()
                val questions = (0 until questionsArr.length()).mapNotNull { qi ->
                    val qObj = questionsArr.optJSONObject(qi) ?: return@mapNotNull null
                    val optsArr = qObj.optJSONArray("options") ?: JSONArray()
                    val options = (0 until optsArr.length())
                        .map { optsArr.optString(it) }
                        .filter { it.isNotBlank() }
                    if (options.isEmpty()) return@mapNotNull null
                    val safeCorrect = qObj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                    QuizQuestion(
                        question = qObj.optString("question"),
                        options = options,
                        correctIndex = safeCorrect,
                        explanation = qObj.optString("explanation")
                    )
                }

                val selectedObj = obj.optJSONObject("selectedAnswers") ?: JSONObject()
                val selectedAnswers = mutableMapOf<Int, Int>()
                selectedObj.keys().forEach { key ->
                    val idx = key.toIntOrNull() ?: return@forEach
                    if (idx in questions.indices) {
                        val choice = selectedObj.optInt(key, -1)
                        if (choice in questions[idx].options.indices) {
                            selectedAnswers[idx] = choice
                        }
                    }
                }

                val gradeName = obj.optString("gradeLevel")
                val gradeLevel = GradeLevel.entries.firstOrNull { it.name == gradeName } ?: GradeLevel.HIGH_SCHOOL

                ExamAttemptResult(
                    id = obj.optString("id"),
                    studentId = obj.optString("studentId"),
                    subjectId = obj.optString("subjectId"),
                    subjectName = obj.optString("subjectName"),
                    topic = obj.optString("topic"),
                    gradeLevel = gradeLevel,
                    languageCode = obj.optString("languageCode", "en"),
                    questions = questions,
                    selectedAnswers = selectedAnswers,
                    durationSeconds = obj.optInt("durationSeconds", 0),
                    elapsedSeconds = obj.optInt("elapsedSeconds", 0),
                    completedAt = obj.optLong("completedAt", 0L),
                    aiFeedback = obj.optString("aiFeedback", ""),
                    studentRating = obj.optInt("studentRating", 0),
                    studentFeedbackComment = obj.optString("studentFeedbackComment", "")
                ).takeIf { it.id.isNotBlank() && it.questions.isNotEmpty() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeResults(list: List<ExamAttemptResult>): String {
        val arr = JSONArray()
        list.forEach { res ->
            val questionsArr = JSONArray()
            res.questions.forEach { q ->
                questionsArr.put(JSONObject().apply {
                    put("question", q.question)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("explanation", q.explanation)
                })
            }
            val answersObj = JSONObject()
            res.selectedAnswers.forEach { (idx, choice) ->
                answersObj.put(idx.toString(), choice)
            }
            arr.put(JSONObject().apply {
                put("id", res.id)
                put("studentId", res.studentId)
                put("subjectId", res.subjectId)
                put("subjectName", res.subjectName)
                put("topic", res.topic)
                put("gradeLevel", res.gradeLevel.name)
                put("languageCode", res.languageCode)
                put("questions", questionsArr)
                put("selectedAnswers", answersObj)
                put("durationSeconds", res.durationSeconds)
                put("elapsedSeconds", res.elapsedSeconds)
                put("completedAt", res.completedAt)
                put("aiFeedback", res.aiFeedback)
                put("studentRating", res.studentRating)
                put("studentFeedbackComment", res.studentFeedbackComment)
            })
        }
        return arr.toString()
    }
}
