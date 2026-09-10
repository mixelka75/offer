package ru.offer.core

import java.time.LocalDate

object DemoData {
    fun create(): OfferState = OfferState(
        demo = true,
        profile = Profile(
            name = "Александр", role = "Android-разработчик", city = "Москва",
            desiredSalary = "от 180 000 ₽", workFormat = "Удалённо",
            summary = "Разрабатываю Android-приложения на Kotlin. Мне интересно делать продукты, которыми удобно пользоваться каждый день.",
            skills = listOf("Kotlin", "Jetpack Compose", "Coroutines", "Room", "Git"),
            resumeText = "Демонстрационный профиль. Замените его своим опытом в разделе «Профиль»."
        ),
        facts = listOf(
            ExperienceFact("fact-compose", "Перевёл каталог на Compose", "Переписал каталог товаров на Jetpack Compose, выделил общие компоненты и добавил состояния загрузки и ошибок.", listOf("Jetpack Compose", "Kotlin"), true),
            ExperienceFact("fact-offline", "Добавил работу без интернета", "Настроил локальный кеш на Room и синхронизацию через Coroutines. Пользователи могут открывать сохранённые данные без сети.", listOf("Room", "Coroutines"), true),
            ExperienceFact("fact-team", "Помогал новым разработчикам", "Проводил ревью и помогал новым участникам команды разобраться в проекте.", listOf("Наставничество"), false)
        ),
        jobs = listOf(
            Job("job-line", "Android-разработчик", "Линия", "180 000 – 230 000 ₽", "Удалённо",
                "Демонстрационная вакансия. Команда развивает мобильный сервис для повседневных задач. Предстоит создавать экраны на Compose, работать с сетью и локальными данными, участвовать в ревью.",
                listOf("Kotlin", "Jetpack Compose", "Coroutines", "CI/CD"), Stage.INTERVIEW,
                nextAction = "Подготовить два примера проектов", dueDate = LocalDate.now().plusDays(1).toString(), demo = true),
            Job("job-sphere", "Kotlin-разработчик", "Сфера", "160 000 – 210 000 ₽", "Москва · гибрид",
                "Демонстрационная вакансия. Разработка клиентского приложения: новые пользовательские сценарии, работа с Room, поддержка модульной архитектуры.",
                listOf("Kotlin", "Room", "Git", "Тестирование"), Stage.SAVED, demo = true),
            Job("job-orbit", "Android-разработчик", "Орбита", "200 000 – 260 000 ₽", "Удалённо",
                "Демонстрационная вакансия. Продуктовая команда ищет разработчика для развития приложения, работы с Compose и улучшения качества релизов.",
                listOf("Kotlin", "Jetpack Compose", "Coroutines", "Английский"), Stage.APPLIED,
                nextAction = "Уточнить следующие этапы", dueDate = LocalDate.now().plusDays(3).toString(), demo = true)
        )
    )
}
