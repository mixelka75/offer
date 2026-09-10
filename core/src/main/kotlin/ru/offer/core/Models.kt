package ru.offer.core

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

fun newId(): String = UUID.randomUUID().toString()

@Serializable
enum class Plan(val title: String, val analyses: Int, val interviews: Int) {
    FREE("Старт", 1, 1), SEARCH("Поиск", 30, 6), INTENSIVE("Интенсив", 100, 15)
}

@Serializable
enum class Stage(val title: String) {
    SAVED("Сохранено"), APPLIED("Отклик"), INTERVIEW("Собеседование"),
    TASK("Тестовое"), OFFER("Предложение"), REJECTED("Отказ")
}

@Serializable
data class Profile(
    val name: String = "",
    val role: String = "",
    val city: String = "",
    val desiredSalary: String = "",
    val summary: String = "",
    val skills: List<String> = emptyList(),
    val workFormat: String = "Удалённо",
    val resumeText: String = ""
)

@Serializable
data class ExperienceFact(
    val id: String = newId(),
    val title: String,
    val detail: String,
    val skills: List<String> = emptyList(),
    val confirmed: Boolean = false
)

@Serializable
data class Job(
    val id: String = newId(),
    val title: String,
    val company: String,
    val salary: String = "Зарплата не указана",
    val location: String = "Удалённо",
    val description: String = "",
    val requirements: List<String> = emptyList(),
    val stage: Stage = Stage.SAVED,
    val sourceUrl: String = "",
    val note: String = "",
    val nextAction: String = "",
    val dueDate: String = "",
    val demo: Boolean = false
)

@Serializable
enum class EvidenceKind { EXAMPLE, DECLARED, MISSING }

@Serializable
data class RequirementMatch(val requirement: String, val kind: EvidenceKind, val evidence: String)

@Serializable
data class Analysis(
    val jobId: String,
    val matches: List<RequirementMatch>,
    val coverLetter: String,
    val resume: String,
    val nextSteps: List<String>,
    val mode: String = "local-rules"
)

@Serializable
data class InterviewTurn(val question: String, val answer: String, val feedback: String)

@Serializable
data class InterviewSession(
    val id: String = newId(),
    val jobId: String,
    val jobTitle: String,
    val company: String,
    val questions: List<String>,
    val turns: List<InterviewTurn> = emptyList(),
    val finished: Boolean = false,
    val date: String = LocalDate.now().toString()
)

@Serializable
data class Usage(val period: String = YearMonth.now().toString(), val analyses: Int = 0, val interviews: Int = 0) {
    fun current(now: YearMonth = YearMonth.now()): Usage = if (period == now.toString()) this else Usage(period = now.toString())
}

@Serializable
data class OfferState(
    val schemaVersion: Int = 1,
    val profile: Profile = Profile(),
    val facts: List<ExperienceFact> = emptyList(),
    val jobs: List<Job> = emptyList(),
    val analyses: Map<String, Analysis> = emptyMap(),
    val sessions: List<InterviewSession> = emptyList(),
    val plan: Plan = Plan.FREE,
    val usage: Usage = Usage(),
    val demo: Boolean = false
) {
    val canAnalyze: Boolean get() = usage.current().analyses < plan.analyses
    val canInterview: Boolean get() = usage.current().interviews < plan.interviews
}

@Serializable
data class AnalyzeRequest(val profile: Profile, val facts: List<ExperienceFact>, val job: Job)

@Serializable
data class InterviewRequest(val profile: Profile, val job: Job)

@Serializable
data class FeedbackRequest(val question: String, val answer: String)
