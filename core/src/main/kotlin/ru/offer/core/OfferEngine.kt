package ru.offer.core

/** Deterministic, offline assistance. It never claims to be a generative model or a hiring prediction. */
object OfferEngine {
    private fun normalized(value: String): String = value.lowercase().replace('ё', 'е').trim()

    private fun containsSkill(text: String, skill: String): Boolean {
        val needle = normalized(skill).removePrefix("jetpack ")
        if (needle.isBlank()) return false
        val pattern = "(?<![\\p{L}\\p{N}])${Regex.escape(needle)}(?![\\p{L}\\p{N}])"
        return Regex(pattern).containsMatchIn(normalized(text))
    }

    fun analyze(profile: Profile, facts: List<ExperienceFact>, job: Job): Analysis {
        val confirmed = facts.filter { it.confirmed }
        val matches = job.requirements.filter { it.isNotBlank() }.distinctBy { normalized(it) }.map { requirement ->
            val example = confirmed.firstOrNull { fact ->
                fact.skills.any { normalized(it) == normalized(requirement) } || containsSkill(fact.detail, requirement)
            }
            val declared = profile.skills.any { normalized(it).removePrefix("jetpack ") == normalized(requirement).removePrefix("jetpack ") }
            when {
                example != null -> RequirementMatch(requirement, EvidenceKind.EXAMPLE, "${example.title}: ${example.detail}")
                declared -> RequirementMatch(requirement, EvidenceKind.DECLARED, "Указано в ваших навыках. Добавьте рабочий пример, чтобы раскрыть опыт.")
                else -> RequirementMatch(requirement, EvidenceKind.MISSING, "В профиле нет явного упоминания. Это не означает, что у вас нет такого опыта.")
            }
        }
        val relevant = confirmed.filter { fact -> job.requirements.any { r -> fact.skills.any { normalized(it) == normalized(r) } || containsSkill(fact.detail, r) } }
        val coverLetter = buildString {
            append("Здравствуйте! Меня заинтересовала вакансия «${job.title}» в компании ${job.company}.")
            if (profile.summary.isNotBlank()) append("\n\n${profile.summary.trim()}")
            relevant.take(2).forEach { append("\n\n${it.detail.trim()}") }
            append("\n\nБуду рад обсудить задачи команды и подробнее рассказать о своём опыте.")
            if (profile.name.isNotBlank()) append("\n${profile.name}")
        }
        val resume = buildString {
            append(profile.name.ifBlank { "Моё резюме" })
            if (profile.role.isNotBlank()) append("\n${profile.role}")
            append("\n${listOf(profile.city, profile.workFormat).filter { it.isNotBlank() }.joinToString(" · ")}")
            if (profile.summary.isNotBlank()) append("\n\nО СЕБЕ\n${profile.summary}")
            val orderedSkills = profile.skills.sortedByDescending { s -> job.requirements.any { normalized(it) == normalized(s) } }
            if (orderedSkills.isNotEmpty()) append("\n\nНАВЫКИ\n${orderedSkills.joinToString(", ")}")
            if (confirmed.isNotEmpty()) {
                append("\n\nПРОЕКТЫ И РЕЗУЛЬТАТЫ")
                (relevant + confirmed).distinctBy { it.id }.forEach { append("\n\n${it.title}\n${it.detail}") }
            }
            if (profile.resumeText.isNotBlank()) append("\n\nОПЫТ И ОБРАЗОВАНИЕ\n${profile.resumeText}")
        }
        val nextSteps = buildList {
            if (job.requirements.isEmpty()) add("Добавьте ключевые требования вакансии для сопоставления.")
            matches.filter { it.kind == EvidenceKind.MISSING }.take(2).forEach { add("Уточните свой опыт: ${it.requirement}.") }
            matches.firstOrNull { it.kind == EvidenceKind.DECLARED }?.let { add("Подготовьте пример работы с ${it.requirement}.") }
            add("Перечитайте черновик письма и проверьте факты перед отправкой.")
        }
        return Analysis(job.id, matches, coverLetter, resume, nextSteps)
    }

    fun questions(profile: Profile, job: Job): List<String> = listOf(
        "Расскажите о себе и об опыте, который пригодится на позиции «${job.title}».",
        "Вспомните проект, которым вы гордитесь. Какую задачу вы решали и что сделали лично?",
        job.requirements.firstOrNull()?.let { "Расскажите о рабочем примере с ${it}. Как вы выбирали решение и проверяли результат?" }
            ?: "Расскажите о сложной рабочей ситуации. Какие варианты решения вы рассматривали?",
        "Почему вам интересна эта работа в компании ${job.company}? Какие задачи вы хотели бы решать?",
        "Какие вопросы вы зададите руководителю о задачах, команде и критериях успеха?"
    )

    fun feedback(answer: String): String {
        val words = answer.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size < 12) return "Ответ пока короткий. Добавьте контекст, ваше действие и результат. Затем попробуйте ответить ещё раз вслух."
        val hints = buildList {
            if (!Regex("(?i)(я |мной|мне |мой|моя|лично)").containsMatchIn(answer)) add("Уточните ваш личный вклад: что именно сделали вы.")
            if (!Regex("(?i)(результат|итог|получил|снизил|увеличил|вырос|сократил|удалось|решил|добил|достиг|\\d)").containsMatchIn(answer)) add("Добавьте наблюдаемый результат. Числа используйте, только если помните их.")
            if (words.size > 220) add("Попробуйте сократить ответ до двух минут, сохранив главное.")
        }
        return hints.ifEmpty { listOf("В ответе есть признаки личного вклада и результата. Проверьте, понятны ли контекст и связь действий с итогом.") }.joinToString("\n\n")
    }
}

/** Pure state transitions used by Android and covered by domain tests. */
object OfferActions {
    fun analyze(state: OfferState, jobId: String): OfferState {
        require(state.canAnalyze) { "Лимит разборов исчерпан. Выберите другой тестовый тариф в профиле." }
        val job = requireNotNull(state.jobs.find { it.id == jobId }) { "Вакансия не найдена" }
        val usage = state.usage.current()
        return state.copy(analyses = state.analyses + (jobId to OfferEngine.analyze(state.profile, state.facts, job)), usage = usage.copy(analyses = usage.analyses + 1))
    }

    fun startInterview(state: OfferState, jobId: String): OfferState {
        val existing = state.sessions.find { it.jobId == jobId && !it.finished }
        if (existing != null) return state
        require(state.canInterview) { "Лимит тренировок исчерпан. Выберите другой тестовый тариф в профиле." }
        val job = requireNotNull(state.jobs.find { it.id == jobId })
        val session = InterviewSession(jobId = job.id, jobTitle = job.title, company = job.company, questions = OfferEngine.questions(state.profile, job))
        val usage = state.usage.current()
        return state.copy(sessions = listOf(session) + state.sessions, usage = usage.copy(interviews = usage.interviews + 1))
    }

    fun answer(state: OfferState, sessionId: String, answer: String): OfferState {
        require(answer.trim().length >= 10) { "Добавьте чуть больше деталей — хотя бы 10 символов." }
        return state.copy(sessions = state.sessions.map { s ->
            if (s.id != sessionId || s.finished) s else {
                val turns = s.turns + InterviewTurn(s.questions[s.turns.size], answer.trim(), OfferEngine.feedback(answer))
                s.copy(turns = turns, finished = turns.size == s.questions.size)
            }
        })
    }

    fun deleteJob(state: OfferState, jobId: String): OfferState = state.copy(
        jobs = state.jobs.filterNot { it.id == jobId },
        analyses = state.analyses - jobId,
        sessions = state.sessions.filterNot { it.jobId == jobId }
    )
}
