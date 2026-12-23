package ru.offer.app

import java.io.InputStream
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import ru.offer.app.data.AiResult
import ru.offer.app.data.ApiException
import ru.offer.app.data.Auth
import ru.offer.app.data.CareerState
import ru.offer.app.data.Catalog
import ru.offer.app.data.ImportResult
import ru.offer.app.data.OfferApi
import ru.offer.app.data.Resume
import ru.offer.app.data.SessionStore
import ru.offer.app.data.UsageInfo
import ru.offer.app.data.VacancyPage
import ru.offer.app.data.VacancyQuery
import ru.offer.app.data.WireJson

/** In-memory server: stores profile and resume commands; AI is not configured. */
class FakeOfferApi(private val catalog: Catalog) : OfferApi {
    var saved = CareerState()
        private set

    var aiCalls = 0
        private set

    override fun catalog() = catalog

    override fun vacancies(query: VacancyQuery, page: Int) = VacancyPage(emptyList(), 0, page, 20)

    override fun signIn(login: String, password: String, register: Boolean) =
        Auth("test-token", "ui-test", login)

    override fun signOut(token: String) {}

    override fun deleteAccount(token: String) {}

    override fun state(token: String) = saved

    override fun usage(token: String) = UsageInfo()

    override fun command(token: String, kind: String, body: JsonObject): CareerState {
        val next = saved.revision + 1
        saved =
            when (kind) {
                "profile" ->
                    saved.copy(
                        revision = next,
                        profile = WireJson.decodeFromJsonElement(body.getValue("profile")),
                    )
                "resume" -> {
                    val resume = WireJson.decodeFromJsonElement<Resume>(body.getValue("resume"))
                    val stored =
                        resume.copy(
                            id = resume.id.ifBlank { "resume-test" },
                            version = resume.version + 1,
                        )
                    saved.copy(revision = next, resumes = saved.resumes + stored)
                }
                else -> throw ApiException(400, "Команда $kind не поддерживается в тесте")
            }
        return saved
    }

    override fun ai(
        token: String,
        kind: String,
        idempotencyKey: String,
        body: JsonObject,
    ): AiResult {
        aiCalls++
        throw ApiException(503, "ИИ пока не подключён")
    }

    override fun importResume(token: String, fileName: String, content: InputStream): ImportResult =
        throw ApiException(503, "Тест без сети")
}

class MemorySessionStore(private var auth: Auth?) : SessionStore {
    override fun read() = auth

    override fun write(auth: Auth?) {
        this.auth = auth
    }
}
