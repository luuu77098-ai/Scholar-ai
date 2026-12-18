package com.example

import com.example.model.ExamAttemptResult
import com.example.model.GradeLevel
import com.example.model.QuizQuestion
import com.example.model.StudentAccount
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun examAttemptResult_handlesEmptyAndPartialScores() {
    val emptyAttempt = ExamAttemptResult(
      id = "e1",
      studentId = "s1",
      subjectId = "math",
      subjectName = "Math",
      topic = "Algebra",
      gradeLevel = GradeLevel.HIGH_SCHOOL,
      languageCode = "bn",
      questions = emptyList(),
      selectedAnswers = emptyMap(),
      durationSeconds = 0,
      elapsedSeconds = 0,
      completedAt = 0L
    )
    assertEquals(0, emptyAttempt.percentage)
    assertEquals("F", emptyAttempt.letterGrade)
    assertEquals(0, emptyAttempt.wrongCount)

    val qs = (0 until 5).map { i ->
      QuizQuestion("Q$i", listOf("A", "B", "C", "D"), correctIndex = 1, explanation = "exp")
    }
    val attempt = emptyAttempt.copy(
      questions = qs,
      selectedAnswers = mapOf(0 to 1, 1 to 1, 2 to 1, 3 to 1, 4 to 0)
    )
    assertEquals(4, attempt.correctCount)
    assertEquals(1, attempt.wrongCount)
    assertEquals(0, attempt.skippedCount)
    assertEquals(80, attempt.percentage)
    assertEquals("A", attempt.letterGrade)
  }

  @Test
  fun studentAccount_initialsHandlesUnicodeAndBlankNames() {
    assertEquals("AR", StudentAccount("1", "Aminur Rahman").initials)
    assertEquals("S", StudentAccount("2", "   ").initials)
    assertEquals("র", StudentAccount("3", "রহিম").initials)
  }
}
