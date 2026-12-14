package ru.offer.app.legacy

import android.util.AtomicFile
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ru.offer.app.data.CareerProfile
import ru.offer.app.data.CareerState
import ru.offer.app.data.Resume
import ru.offer.app.data.Vacancy

/*
 * Version 0.1 kept everything on the device in `offer-state.json`. Version 0.2 stores data on the
 * server and offers a one-time transfer. Only the fields the transfer needs are declared here;
 * the rest of the old format is ignored.
 */

@Serializable
data class LegacyState(
    val schemaVersion: Int = 1,
    val profile: LegacyProfile = LegacyProfile(),
    val jobs: List<LegacyJob> = emptyList(),
    /** The state is the built-in demo, not the user's own data. */
    val demo: Boolean = false,
)

@Serializable
data class LegacyProfile(
    val name: String = "",
    val role: String = "",
    val city: String = "",
    val desiredSalary: String = "",
    val summary: String = "",
    val skills: List<String> = emptyList(),
    val workFormat: String = "Удалённо",
    val resumeText: String = "",
)

@Serializable
data class LegacyJob(
    val title: String = "",
    val company: String = "",
    val description: String = "",
    val requirements: List<String> = emptyList(),
    val sourceUrl: String = "",
    val demo: Boolean = false,
)

/** Reads `offer-state.json` left by version 0.1. The file itself is never modified. */
class LegacyDataReader(directory: File) {
    private val file = AtomicFile(File(directory, FILE_NAME))
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Returns the user's old data, or null when there is no file or it holds only the demo.
     *
     * @throws Exception when the file is unreadable; the caller should not offer the transfer.
     */
    fun read(): LegacyState? {
        val backup = File(file.baseFile.path + ".bak")
        if (!file.baseFile.exists() && !backup.exists()) return null
        val state =
            json.decodeFromString<LegacyState>(
                file.openRead().bufferedReader().use { it.readText() }
            )
        require(state.schemaVersion == 1) { "Неподдерживаемая версия данных" }
        return state.takeUnless { it.demo }
    }

    companion object {
        const val FILE_NAME = "offer-state.json"
    }
}

/** Converts old data into the server format: profile, one resume and the user's own vacancies. */
fun LegacyState.toCareerState(): CareerState {
    val skills = profile.skills.joinToString(", ")
    return CareerState(
        profile =
            CareerProfile(
                name = profile.name,
                direction = profile.role,
                skills = skills,
                experience = profile.summary,
                city = profile.city,
                salary = profile.desiredSalary,
                schedule = profile.workFormat,
            ),
        resumes =
            if (profile.resumeText.isBlank()) emptyList()
            else
                listOf(
                    Resume(
                        title = profile.role.ifBlank { "Моё резюме" },
                        name = profile.name,
                        summary = profile.summary,
                        skills = skills,
                        experience = profile.resumeText,
                    )
                ),
        jobs =
            jobs
                .filterNot { it.demo }
                .map {
                    Vacancy(
                        title = it.title,
                        company = it.company,
                        description = it.description,
                        requirements = it.requirements,
                        url = it.sourceUrl,
                    )
                },
    )
}
