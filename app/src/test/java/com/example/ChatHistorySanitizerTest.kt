package com.example

import com.example.ai.AiTeacherRepository
import com.example.model.ChatMessage
import com.example.model.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatHistorySanitizerTest {

    @Test
    fun `drops initial welcome teacher message on first turn`() {
        val history = listOf(
            ChatMessage(id = "welcome", role = MessageRole.TEACHER, text = "Welcome!")
        )
        val result = AiTeacherRepository.sanitizeHistoryForGemini(history)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `keeps valid alternating user and model turns ending in model`() {
        val history = listOf(
            ChatMessage(id = "welcome", role = MessageRole.TEACHER, text = "Welcome!"),
            ChatMessage(id = "1", role = MessageRole.USER, text = "What is gravity?"),
            ChatMessage(id = "2", role = MessageRole.TEACHER, text = "Gravity is a fundamental interaction."),
            ChatMessage(id = "3", role = MessageRole.USER, text = "Give an example")
        )
        val result = AiTeacherRepository.sanitizeHistoryForGemini(history)
        assertEquals(2, result.size)
        assertEquals(MessageRole.USER, result[0].role)
        assertEquals(MessageRole.TEACHER, result[1].role)
    }

    @Test
    fun `handles consecutive user messages after an error`() {
        val history = listOf(
            ChatMessage(id = "1", role = MessageRole.USER, text = "First failed prompt"),
            ChatMessage(id = "2", role = MessageRole.USER, text = "Second prompt"),
            ChatMessage(id = "3", role = MessageRole.TEACHER, text = "Here is the answer")
        )
        val result = AiTeacherRepository.sanitizeHistoryForGemini(history)
        assertEquals(2, result.size)
        assertEquals("2", result[0].id)
        assertEquals("3", result[1].id)
    }
}
