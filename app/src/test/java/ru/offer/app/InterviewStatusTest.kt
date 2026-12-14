package ru.offer.app

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.offer.app.data.ChatMessage
import ru.offer.app.data.Simulation
import ru.offer.app.ui.screens.interviewStatus

class InterviewStatusTest {
    @Test
    fun countOnlyCandidateRepliesEvenAfterSeven() {
        val history = List(8) { listOf(ChatMessage("hr"), ChatMessage("user")) }.flatten()
        assertEquals(
            "Ответов: 0",
            Simulation(messages = listOf(ChatMessage("hr"))).interviewStatus(),
        )
        assertEquals("Ответов: 8", Simulation(messages = history).interviewStatus())
    }

    @Test
    fun completionComesFromTheServer() {
        val history = List(5) { ChatMessage("user") }
        val session = Simulation(messages = history)
        assertEquals("Ответов: 5", session.interviewStatus())
        assertEquals("Завершено", session.copy(finished = true).interviewStatus())
    }
}
