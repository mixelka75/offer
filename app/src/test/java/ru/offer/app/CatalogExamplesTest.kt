package ru.offer.app

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.offer.app.data.Catalog
import ru.offer.app.data.Direction
import ru.offer.app.data.Resume
import ru.offer.app.data.Vacancy
import ru.offer.app.data.withUpdatedExamples

class CatalogExamplesTest {
    private val direction = Direction("food", "Общепит", "Готовить заказы")
    private val job =
        Vacancy(
            id = "food-2",
            direction = direction.id,
            title = "Бариста",
            description = "Готовь кофе по рецептам кофейни.",
            educational = true,
        )
    private val resume =
        Resume(
            id = "example-food-1",
            version = 1,
            direction = direction.id,
            title = "Бариста",
            name = "Ирина",
            summary = "Работала за стойкой кофейни.",
            experience = "Готовила эспрессо.",
            skills = "Касса, санитарные правила",
            education = "Прошла курс для бариста.",
        )
    private val bundled = Catalog(listOf(direction), listOf(job), listOf(resume))
    private val oldJob =
        job.copy(
            description =
                "Готовить заказы. Потребуется самостоятельно решать типовые задачи и обращаться за помощью в сложных случаях."
        )
    private val oldResume =
        resume.copy(
            summary =
                "Хочу работать в сфере «общепит». Умею самостоятельно выполнять типовые задачи и объяснять свои решения.",
            experience =
                "Учебная компания «Пример», 2024–2026. Готовить заказы. " +
                    "Вёл список задач, согласовывал результат с руководителем и документировал сложные случаи.",
            skills = "Касса, Санитарные правила",
            education = "Учебный пример: укажите своё образование и релевантные курсы.",
        )

    @Test
    fun updatesOnlyFieldsThatStillContainOriginalText() {
        val remote = bundled.copy(jobs = listOf(oldJob), resumes = listOf(oldResume))
        assertEquals(bundled, remote.withUpdatedExamples(bundled))

        val updated =
            remote.copy(
                jobs = listOf(oldJob.copy(salary = "80 000 ₽")),
                resumes = listOf(oldResume.copy(summary = "Работаю в кафе.", skills = "Латте-арт")),
            )
        val actual = updated.withUpdatedExamples(bundled)
        assertEquals(job.copy(salary = "80 000 ₽"), actual.jobs.single())
        assertEquals(
            resume.copy(summary = "Работаю в кафе.", skills = "Латте-арт"),
            actual.resumes.single(),
        )
    }

    @Test
    fun preservesServerOrderAndSkipsNewChangedAndPersonalRecords() {
        val remote =
            Catalog(
                jobs =
                    listOf(
                        oldJob.copy(id = "new"),
                        oldJob.copy(educational = false),
                        oldJob.copy(title = "Помощник бариста"),
                        oldJob.copy(description = oldJob.description + " Смена с 8 утра."),
                    ),
                resumes =
                    listOf(
                        oldResume.copy(id = "personal"),
                        oldResume.copy(version = 2),
                        oldResume.copy(name = "Анна"),
                        oldResume.copy(title = "Другая должность"),
                    ),
            )
        assertEquals(remote, remote.withUpdatedExamples(bundled))
        assertEquals(Catalog(), Catalog().withUpdatedExamples(bundled))
    }
}
