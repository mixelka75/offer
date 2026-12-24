package ru.offer.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.offer.app.data.Resume
import ru.offer.app.data.asText
import ru.offer.app.ui.pdfFileName

class ResumeExportTest {
    @Test
    fun fileNameIsReadableAndSafeForDocumentProviders() {
        val resume = Resume(name = "  Анна / Олегова  ", title = "UX/UI: дизайнер?")
        assertEquals("Резюме - Анна Олегова - UX UI дизайнер.pdf", resume.pdfFileName())
        assertEquals("Резюме.pdf", Resume(title = "../").pdfFileName())
        val long = "Я".repeat(300)
        assertTrue(Resume(name = long, title = long).pdfFileName().toByteArray().size < 255)
    }

    @Test
    fun blankFieldsDoNotCreateEmptySections() {
        val resume =
            Resume(title = "Дизайнер", summary = "   ", education = " \n ", skills = " Figma ")
        assertEquals("Дизайнер\n\nНАВЫКИ\nFigma", resume.asText())
    }
}
