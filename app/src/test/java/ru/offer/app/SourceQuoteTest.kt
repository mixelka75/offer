package ru.offer.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.offer.app.ui.screens.sourceQuote

class SourceQuoteTest {
    @Test
    fun showMessageBodyInsteadOfWireFormat() {
        val raw = """{"role":"user","text":"Проверил поиск","number":8}"""
        assertEquals("Проверил поиск", sourceQuote("messages.8", raw))
        assertEquals(raw, sourceQuote("resume.summary", raw))
    }

    @Test
    fun plainTextStillWorksAndMissingQuotesStayHidden() {
        assertNull(sourceQuote("messages.2", " "))
        assertEquals("Git", sourceQuote("messages.2", "Git"))
        assertEquals("{пример", sourceQuote("messages.2", "{пример"))
        assertEquals(300, sourceQuote("resume.skills", "a".repeat(301))?.length)
    }
}
