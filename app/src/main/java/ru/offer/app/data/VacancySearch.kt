package ru.offer.app.data

import java.net.URLEncoder
import kotlinx.serialization.Serializable

data class VacancyQuery(val search: String, val direction: String, val noExperience: Boolean) {
    fun path(page: Int): String =
        "/v1/vacancies?page=$page&perPage=20" +
            "&q=" +
            URLEncoder.encode(search, "UTF-8") +
            "&direction=" +
            URLEncoder.encode(direction, "UTF-8") +
            "&noExperience=$noExperience"
}

@Serializable
data class VacancyPage(
    val items: List<Listing> = emptyList(),
    val total: Int,
    val page: Int,
    val perPage: Int,
)

// The server only accepts the career.Job fields when saving a listing to an account.
@Serializable
data class Listing(
    val id: String,
    val title: String,
    val company: String = "",
    val direction: String = "",
    val description: String = "",
    val requirements: List<String> = emptyList(),
    val experience: String = "",
    val format: String = "",
    val salary: String = "",
    val url: String = "",
    val regionName: String = "",
    val location: String = "",
) {
    fun toVacancy() =
        Vacancy(
            id = id,
            title = title,
            company = company,
            direction = direction,
            description =
                listOf(location.ifBlank { regionName }, description)
                    .filter { it.isNotBlank() }
                    .joinToString("\n\n")
                    .ifBlank { title },
            requirements = requirements,
            experience = experience,
            format = format,
            salary = salary,
            url = url,
        )
}
