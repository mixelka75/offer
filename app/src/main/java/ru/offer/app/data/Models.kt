package ru.offer.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** JSON settings shared by the API, the local cache and saved UI state. */
val WireJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    coerceInputValues = true
}

/** What the user told about themselves. Every field is optional. */
@Serializable
data class CareerProfile(
    val name: String = "",
    /** Id of a [Direction] from the catalog, or free text, or empty while undecided. */
    val direction: String = "",
    val skills: String = "",
    val experience: String = "",
    val interests: String = "",
    val city: String = "",
    val schedule: String = "",
    val salary: String = "",
    val learning: String = "",
)

/**
 * One version of a resume. Saving creates a new version with the same [id]; old versions stay.
 * Catalog examples have ids starting with [EXAMPLE_RESUME_PREFIX].
 */
@Serializable
data class Resume(
    val id: String = "",
    val version: Int = 0,
    val title: String = "",
    val name: String = "",
    val direction: String = "",
    val summary: String = "",
    val skills: String = "",
    val experience: String = "",
    val education: String = "",
    val contacts: String = "",
    /** The user confirmed the facts; AI scenarios accept only confirmed versions. */
    val confirmed: Boolean = false,
)

const val EXAMPLE_RESUME_PREFIX = "example-"

val Resume.isExample: Boolean
    get() = id.startsWith(EXAMPLE_RESUME_PREFIX)

@Serializable
data class Vacancy(
    val id: String = "",
    val direction: String = "",
    val title: String = "",
    val company: String = "",
    val description: String = "",
    val requirements: List<String> = emptyList(),
    val experience: String = "",
    val format: String = "",
    val salary: String = "",
    val url: String = "",
    /** Practice vacancy from the catalog, as opposed to one the user added. */
    val educational: Boolean = false,
)

@Serializable
data class Direction(val id: String = "", val title: String = "", val description: String = "")

/** Guest catalog: shipped in the APK and refreshed from the server. */
@Serializable
data class Catalog(
    val directions: List<Direction> = emptyList(),
    val jobs: List<Vacancy> = emptyList(),
    val resumes: List<Resume> = emptyList(),
)

@Serializable
data class Finding(
    val title: String = "",
    val detail: String = "",
    val kind: String = "",
    /** References to the input the finding is based on, e.g. `resume.skills`. */
    val sources: List<String> = emptyList(),
)

@Serializable
data class Recommendation(
    val direction: String = "",
    val reason: String = "",
    val readiness: String = "",
    val tasks: String = "",
    val gaps: String = "",
)

/** Result of an AI scenario. [kind] is one of the `/v1/ai/{kind}` names. */
@Serializable
data class Report(
    val sourceTexts: Map<String, String> = emptyMap(),
    val id: String = "",
    val kind: String = "",
    val jobId: String = "",
    val resumeId: String = "",
    val resumeVersion: Int = 0,
    val summary: String = "",
    val findings: List<Finding> = emptyList(),
    val steps: List<String> = emptyList(),
    val questions: List<String> = emptyList(),
    val recommendations: List<Recommendation> = emptyList(),
    val message: String = "",
    val outcome: String = "",
)

@Serializable data class ChatMessage(val role: String = "", val text: String = "")

/** Practice interview with the AI recruiter, with snapshots of the vacancy and the resume. */
@Serializable
data class Simulation(
    val id: String = "",
    val job: Vacancy = Vacancy(),
    val resume: Resume = Resume(),
    val coverLetter: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val finished: Boolean = false,
    val report: Report? = null,
    val previousId: String = "",
)

/** A real application the user tracks. Nothing is sent to the employer. */
@Serializable
data class RealApplication(
    val id: String = "",
    val jobId: String = "",
    val resumeId: String = "",
    val resumeVersion: Int = 0,
    val stage: String = "Отклик",
    val letter: String = "",
    val response: String = "",
    val note: String = "",
)

val ApplicationStages =
    listOf("Сохранено", "Отклик", "Собеседование", "Тестовое", "Предложение", "Отказ")

/** Everything the server stores for the user. [revision] grows with every change. */
@Serializable
data class CareerState(
    val revision: Int = 0,
    val profile: CareerProfile = CareerProfile(),
    val resumes: List<Resume> = emptyList(),
    val jobs: List<Vacancy> = emptyList(),
    val reports: List<Report> = emptyList(),
    val simulations: List<Simulation> = emptyList(),
    val applications: List<RealApplication> = emptyList(),
    val completedSteps: List<String> = emptyList(),
    val legacyImported: Boolean = false,
)

@Serializable
data class Auth(val token: String = "", val userId: String = "", val login: String = "")

@Serializable data class AiResult(val state: CareerState, val result: Report)

@Serializable
data class UsageInfo(
    val globalSpent: Double = 0.0,
    val userSpent: Double = 0.0,
    val dailyRequests: Int = 0,
    val globalLimit: Double = 10.0,
    val userLimit: Double = 0.5,
    val dailyLimit: Int = 30,
    val configured: Boolean = false,
)

@Serializable
data class ImportResult(
    val text: String = "",
    val resume: Resume = Resume(),
    val needsConfirmation: Boolean = true,
)

/** What the user can do with a vacancy. [wireName] is the server's name for the scenario. */
enum class JobAction(val wireName: String) {
    /** AI compares the resume with the requirements. */
    Compare("compare"),
    /** Practice application followed by an interview with the AI recruiter. */
    Practice("start"),
    /** AI looks for likely reasons of a real rejection. */
    ReviewRejection("rejection"),
    /** Save a real application in the journal, without AI. */
    TrackApplication("application"),
}

internal fun Resume.sections() =
    listOf(
            "О себе" to summary,
            "Навыки" to skills,
            "Опыт" to experience,
            "Образование" to education,
        )
        .filter { (_, text) -> text.isNotBlank() }

fun Resume.asText() =
    (listOf(name, title, contacts) +
            sections().map { (heading, text) -> "${heading.uppercase()}\n${text.trim()}" })
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .joinToString("\n\n")

/** The newest version of each of the user's resumes. */
fun CareerState.latestResumes(): List<Resume> =
    resumes.groupBy { it.id }.values.mapNotNull { versions -> versions.maxByOrNull { it.version } }
