package ru.offer.app.data

// Older servers built the examples from direction descriptions. Match whole fields so a
// change to even one sentence on the server takes precedence over the bundled wording.
internal fun Catalog.withUpdatedExamples(bundled: Catalog): Catalog {
    val directionsById = bundled.directions.associateBy { it.id }
    val jobsById = bundled.jobs.associateBy { it.id }
    val resumesById = bundled.resumes.associateBy { it.id }
    return copy(
        jobs =
            jobs.map { job ->
                val local = jobsById[job.id] ?: return@map job
                val direction = directionsById[job.direction] ?: return@map job
                if (
                    job.educational &&
                        local.educational &&
                        job.title == local.title &&
                        job.direction == local.direction &&
                        job.description == local.originalDescription(direction)
                )
                    job.copy(description = local.description)
                else job
            },
        resumes =
            resumes.map { resume ->
                val local = resumesById[resume.id] ?: return@map resume
                val direction = directionsById[resume.direction] ?: return@map resume
                if (
                    !resume.isExample ||
                        resume.version != local.version ||
                        resume.title != local.title ||
                        resume.name != local.name ||
                        resume.direction != local.direction
                )
                    return@map resume
                resume.updateExample(local, direction)
            },
    )
}

private fun Vacancy.originalDescription(direction: Direction): String? {
    val ending =
        when (id) {
            "${direction.id}-1" ->
                "Наставник помогает освоить процессы. Важно объяснить, как вы учитесь и проверяете свою работу."
            "${direction.id}-2" ->
                "Потребуется самостоятельно решать типовые задачи и обращаться за помощью в сложных случаях."
            "${direction.id}-3" ->
                "Нужно разбирать нестандартные ситуации, планировать задачи и помогать коллегам."
            else -> return null
        }
    return "${direction.description}. $ending"
}

private fun Resume.updateExample(local: Resume, field: Direction): Resume {
    val ending =
        when (id) {
            "example-$direction-0" -> "Готов учиться под руководством наставника."
            "example-$direction-1" ->
                "Умею самостоятельно выполнять типовые задачи и объяснять свои решения."
            else -> return this
        }
    val oldSummary = "Хочу работать в сфере «${field.title.lowercase()}». $ending"
    val oldExperience =
        "Учебная компания «Пример», 2024–2026. ${field.description}. " +
            "Вёл список задач, согласовывал результат с руководителем и документировал сложные случаи."
    val oldEducation = "Учебный пример: укажите своё образование и релевантные курсы."
    val oldSkills =
        local.skills.split(", ").joinToString(", ") { it.replaceFirstChar(Char::uppercaseChar) }
    return copy(
        summary = if (summary == oldSummary) local.summary else summary,
        experience =
            if (id.endsWith("-1") && experience == oldExperience) local.experience else experience,
        education = if (education == oldEducation) local.education else education,
        skills = if (skills == oldSkills) local.skills else skills,
    )
}
