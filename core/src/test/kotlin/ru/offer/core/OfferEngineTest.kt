package ru.offer.core

import kotlin.test.*
import java.time.YearMonth
import kotlinx.serialization.json.Json

class OfferEngineTest {
    private val job = Job(id = "j1", title = "Разработчик", company = "Компания", requirements = listOf("Kotlin", "Go", "Room"))
    private val profile = Profile(name = "Анна", role = "Разработчик", skills = listOf("Kotlin"))

    @Test fun `unconfirmed experience is never presented as evidence or included in drafts`() {
        val fact = ExperienceFact(title = "Большой успех", detail = "Выдуманный результат Room 900%", skills = listOf("Room"), confirmed = false)
        val result = OfferEngine.analyze(profile, listOf(fact), job)
        assertEquals(EvidenceKind.MISSING, result.matches.last().kind)
        assertFalse(result.coverLetter.contains("900%"))
        assertFalse(result.resume.contains("900%"))
    }

    @Test fun `short skills do not match substrings in unrelated words`() {
        val fact = ExperienceFact(title = "Карты", detail = "Работал с Google Maps", confirmed = true)
        assertEquals(EvidenceKind.MISSING, OfferEngine.analyze(profile, listOf(fact), job).matches[1].kind)
    }

    @Test fun `evidence distinguishes declarations from examples and missing skills`() {
        val fact = ExperienceFact(title = "Кеш", detail = "Добавил Room для локального кеша", skills = listOf("Room"), confirmed = true)
        assertEquals(listOf(EvidenceKind.DECLARED, EvidenceKind.MISSING, EvidenceKind.EXAMPLE), OfferEngine.analyze(profile, listOf(fact), job).matches.map { it.kind })
    }

    @Test fun `tariff switching never resets consumption and blocks over quota`() {
        val original = OfferState(profile = profile, jobs = listOf(job))
        val used = OfferActions.analyze(original, job.id)
        assertFalse(used.canAnalyze)
        assertFailsWith<IllegalArgumentException> { OfferActions.analyze(used, job.id) }
        val upgraded = used.copy(plan = Plan.SEARCH)
        assertTrue(upgraded.canAnalyze)
        assertEquals(1, upgraded.usage.analyses)
        assertFalse(upgraded.copy(plan = Plan.FREE).canAnalyze)
    }

    @Test fun `usage resets only when month changes`() {
        val usage = Usage("2026-09", 3, 4)
        assertEquals(3, usage.current(YearMonth.of(2026, 9)).analyses)
        assertEquals(0, usage.current(YearMonth.of(2026, 10)).analyses)
    }

    @Test fun `resuming interview is free and completed session cannot accept extra answers`() {
        var state = OfferActions.startInterview(OfferState(jobs = listOf(job)), job.id)
        state = OfferActions.startInterview(state, job.id)
        assertEquals(1, state.sessions.size)
        assertEquals(1, state.usage.interviews)
        val id = state.sessions.single().id
        repeat(5) { state = OfferActions.answer(state, id, "Я сделал проект и получил результат") }
        assertTrue(state.sessions.single().finished)
        state = OfferActions.answer(state, id, "Лишний ответ, который не должен сохраниться")
        assertEquals(5, state.sessions.single().turns.size)
    }

    @Test fun `deleting vacancy removes its reports and sessions but not usage`() {
        var state = OfferState(jobs = listOf(job))
        state = OfferActions.analyze(state, job.id)
        state = OfferActions.startInterview(state, job.id)
        val deleted = OfferActions.deleteJob(state, job.id)
        assertTrue(deleted.jobs.isEmpty())
        assertTrue(deleted.analyses.isEmpty())
        assertTrue(deleted.sessions.isEmpty())
        assertEquals(1, deleted.usage.interviews)
    }

    @Test fun `persisted state round trips Cyrillic text and interview history`() {
        val initial = OfferActions.startInterview(DemoData.create(), "job-line")
        val state = OfferActions.answer(initial, initial.sessions.first().id, "Я разрабатывал приложение на Kotlin")
        val json = Json { encodeDefaults = true }
        assertEquals(state, json.decodeFromString<OfferState>(json.encodeToString(OfferState.serializer(), state)))
    }
}
