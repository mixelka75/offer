package ru.offer.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.put
import ru.offer.app.data.ApiException
import ru.offer.app.data.Auth
import ru.offer.app.data.CareerProfile
import ru.offer.app.data.CareerState
import ru.offer.app.data.Catalog
import ru.offer.app.data.DraftStore
import ru.offer.app.data.HttpOfferApi
import ru.offer.app.data.JobAction
import ru.offer.app.data.KeystoreSessionStore
import ru.offer.app.data.Listing
import ru.offer.app.data.LocalStore
import ru.offer.app.data.OfferApi
import ru.offer.app.data.RealApplication
import ru.offer.app.data.Report
import ru.offer.app.data.Resume
import ru.offer.app.data.SessionStore
import ru.offer.app.data.UsageInfo
import ru.offer.app.data.Vacancy
import ru.offer.app.data.VacancyQuery
import ru.offer.app.data.WireJson
import ru.offer.app.data.withUpdatedExamples
import ru.offer.app.legacy.LegacyDataReader
import ru.offer.app.legacy.LegacyState
import ru.offer.app.legacy.toCareerState

/**
 * The single source of UI state. The server owns the user's data: every change is sent as a command
 * and the screen shows the full state the server returns.
 *
 * Only one action runs at a time; while it runs [busy] is true and new actions are ignored. Errors
 * end up in [message].
 */
class OfferViewModel
@JvmOverloads
constructor(
    app: Application,
    private val local: LocalStore = LocalStore(app),
    private val session: SessionStore = KeystoreSessionStore(app),
    private val api: OfferApi = HttpOfferApi { local.serverUrl },
) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(CareerState())
    val state: StateFlow<CareerState> = _state.asStateFlow()

    private val bundledCatalog = local.bundledCatalog()
    private val _catalog = MutableStateFlow(bundledCatalog)
    val catalog: StateFlow<Catalog> = _catalog.asStateFlow()

    data class SearchResults(
        val query: VacancyQuery? = null,
        val items: List<Listing> = emptyList(),
        val total: Int = 0,
        val nextPage: Int? = 0,
        val loading: Boolean = false,
        val failed: Boolean = false,
    )

    private val _results = MutableStateFlow(SearchResults())
    val results = _results.asStateFlow()
    private var searchJob: Job? = null

    fun searchVacancies(query: VacancyQuery, more: Boolean = false) {
        val current = _results.value
        if (more && (query != current.query || current.loading)) return
        if (!more && query == current.query && !current.failed) return
        val base = if (more) current else SearchResults(query)
        val page = base.nextPage ?: return
        searchJob?.cancel()
        _results.value = base.copy(loading = true, failed = false)
        searchJob =
            viewModelScope.launch {
                try {
                    if (page == 0 && query.search.isNotEmpty()) delay(300)
                    val response = withContext(Dispatchers.IO) { api.vacancies(query, page) }
                    val next = response.page + 1
                    _results.value =
                        SearchResults(
                            query = query,
                            items = (base.items + response.items).distinctBy { it.id },
                            total = response.total,
                            nextPage =
                                next.takeIf {
                                    response.items.isNotEmpty() &&
                                        next * response.perPage < response.total
                                },
                        )
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    _results.value = base.copy(loading = false, failed = true)
                }
            }
    }

    private val _auth = MutableStateFlow(session.read())
    val auth: StateFlow<Auth?> = _auth.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _usage = MutableStateFlow(UsageInfo())
    val usage: StateFlow<UsageInfo> = _usage.asStateFlow()

    /** A failed AI request can be repeated with [retryAi]. */
    private val _retryAvailable = MutableStateFlow(false)
    val retryAvailable: StateFlow<Boolean> = _retryAvailable.asStateFlow()
    private var retryAction: (() -> Unit)? = null

    /** Resume extracted from an imported file, waiting to be opened in the editor. */
    private val _importedResume = MutableStateFlow<Resume?>(null)
    val importedResume: StateFlow<Resume?> = _importedResume.asStateFlow()

    /** Own data from version 0.1 that can be transferred to the server, if any. */
    val legacyData: LegacyState? = runCatching { LegacyDataReader(app.filesDir).read() }.getOrNull()

    var serverUrl: String
        get() = local.serverUrl
        set(value) {
            local.serverUrl = value
            searchJob?.cancel()
            _results.value = SearchResults()
        }

    init {
        _auth.value?.let { auth -> local.cachedState(auth.userId)?.let { _state.value = it } }
        refresh(silentIfGuest = true)
    }

    fun drafts(owner: String): DraftStore = local.drafts(owner)

    fun dismissMessage() {
        _message.value = null
    }

    fun consumeImportedResume() {
        _importedResume.value = null
    }

    fun refresh(silentIfGuest: Boolean = false) =
        runAction(silentFailure = silentIfGuest && _auth.value == null) {
            _catalog.value = api.catalog().withUpdatedExamples(bundledCatalog)
            val auth = _auth.value ?: return@runAction
            applyState(api.state(auth.token))
            _usage.value = api.usage(auth.token)
        }

    // region Account

    fun signIn(login: String, password: String, register: Boolean, onDone: () -> Unit) =
        runAction(onSuccess = { onDone() }) {
            val auth = api.signIn(login, password, register)
            session.write(auth)
            _auth.value = auth
            applyState(api.state(auth.token))
            _usage.value = runCatching { api.usage(auth.token) }.getOrDefault(UsageInfo())
        }

    fun signOut() = endSession(deleteAccount = false)

    fun deleteAccount() = endSession(deleteAccount = true)

    private fun endSession(deleteAccount: Boolean) = runAction {
        val auth = _auth.value ?: return@runAction
        if (deleteAccount) {
            api.deleteAccount(auth.token)
            local.clearUser(auth.userId)
        } else {
            runCatching { api.signOut(auth.token) }
        }
        session.write(null)
        _auth.value = null
        _state.value = CareerState()
        _usage.value = UsageInfo()
    }

    // endregion

    // region Changes of the user's data

    fun saveProfile(profile: CareerProfile, onDone: () -> Unit = {}) =
        sendCommand("profile", "profile" to WireJson.encodeToJsonElement(profile), onDone)

    fun selectDirection(directionId: String, onDone: () -> Unit = {}) =
        saveProfile(_state.value.profile.copy(direction = directionId), onDone)

    fun saveResume(resume: Resume, onDone: () -> Unit = {}) =
        sendCommand("resume", "resume" to WireJson.encodeToJsonElement(resume), onDone)

    fun saveJob(job: Vacancy, onDone: () -> Unit = {}) =
        sendCommand("job", "job" to WireJson.encodeToJsonElement(job), onDone)

    fun saveApplication(application: RealApplication, onDone: () -> Unit = {}) =
        sendCommand(
            "application",
            "application" to WireJson.encodeToJsonElement(application),
            onDone,
        )

    /** Marks a next step as done, or as not done again. */
    fun toggleStep(step: String) = sendCommand("step", "step" to JsonPrimitive(step))

    fun importLegacyData() {
        val legacy = legacyData ?: return
        sendCommand("legacy", "legacy" to WireJson.encodeToJsonElement(legacy.toCareerState()))
    }

    fun importResumeFile(uri: Uri, fileName: String) = runAction {
        val auth = requireAuth()
        val input =
            checkNotNull(getApplication<Application>().contentResolver.openInputStream(uri)) {
                "Не удалось открыть файл"
            }
        _importedResume.value = input.use { api.importResume(auth.token, fileName, it) }.resume
    }

    private fun sendCommand(
        kind: String,
        field: Pair<String, JsonElement>,
        onDone: () -> Unit = {},
    ) =
        runAction(onSuccess = { onDone() }) {
            val auth = requireAuth()
            val body = JsonObject(mapOf(field, "revision" to JsonPrimitive(_state.value.revision)))
            applyState(api.command(auth.token, kind, body))
        }

    // endregion

    // region AI scenarios

    /** Suggests directions from the profile, optionally with answers to clarifying questions. */
    fun discoverDirections(clarifications: String? = null, onDone: (Report) -> Unit) =
        runAi("discovery", buildJsonObject { clarifications?.let { put("text", it) } }, onDone)

    fun reviewResume(resume: Resume, onDone: (Report) -> Unit) =
        runAi(
            "resume",
            buildJsonObject {
                put("resumeId", resume.id)
                put("resumeVersion", resume.version)
            },
            onDone,
        )

    /**
     * Runs [action] (anything but [JobAction.TrackApplication]) for a vacancy. For
     * [JobAction.Practice] the result's id is the new [ru.offer.app.data.Simulation].
     */
    fun runJobAction(
        action: JobAction,
        jobId: String,
        resume: Resume,
        letter: String,
        response: String,
        previousSimulationId: String,
        onDone: (Report) -> Unit,
    ) {
        require(action != JobAction.TrackApplication) { "Реальный отклик сохраняется без ИИ" }
        runAi(
            action.wireName,
            buildJsonObject {
                put("jobId", jobId)
                put("resumeId", resume.id)
                put("resumeVersion", resume.version)
                put("letter", letter)
                put("response", response)
                if (action == JobAction.Practice) put("previousId", previousSimulationId)
            },
            onDone,
        )
    }

    fun reviewRejection(application: RealApplication, onDone: (Report) -> Unit) =
        runAi(
            JobAction.ReviewRejection.wireName,
            buildJsonObject {
                put("jobId", application.jobId)
                put("resumeId", application.resumeId)
                put("resumeVersion", application.resumeVersion)
                put("letter", application.letter)
                put("response", application.response)
            },
            onDone,
        )

    fun sendInterviewAnswer(simulationId: String, text: String, onDone: () -> Unit) =
        runAi(
            "message",
            buildJsonObject {
                put("sessionId", simulationId)
                put("text", text)
            },
        ) {
            onDone()
        }

    fun requestHint(simulationId: String, onDone: (Report) -> Unit) =
        runAi("hint", buildJsonObject { put("sessionId", simulationId) }, onDone)

    fun retryAi() {
        val action = retryAction ?: return
        clearRetry()
        action()
    }

    /**
     * Sends an AI request with an idempotency key. The key is kept in drafts together with the
     * request body: pressing the button again after a timeout or an app restart repeats the same
     * request, so the server returns the stored answer instead of paying for a second one.
     */
    private fun runAi(kind: String, fields: JsonObject, onDone: (Report) -> Unit): Unit =
        runAction(onSuccess = onDone) {
            val auth = requireAuth()
            val body =
                JsonObject(mapOf("revision" to JsonPrimitive(_state.value.revision)) + fields)
            val drafts = local.drafts(auth.userId)
            val draftKey = "request-$kind"
            val key = idempotencyKey(drafts, draftKey, body)
            try {
                val response = api.ai(auth.token, kind, key, body)
                applyState(response.state)
                drafts.write(draftKey, null)
                response.result
            } catch (e: ApiException) {
                when (e.code) {
                    // The model or provider failed: offer an explicit new attempt with a new key.
                    502,
                    503 ->
                        if (!e.message.orEmpty().contains("не подключён", ignoreCase = true)) {
                            offerRetry {
                                drafts.write(draftKey, null)
                                runAi(kind, fields, onDone)
                            }
                        } else {
                            drafts.write(draftKey, null)
                        }
                    // The request itself was rejected: repeating it unchanged is pointless.
                    400,
                    401,
                    413,
                    429 -> drafts.write(draftKey, null)
                }
                throw e
            }
        }

    private fun idempotencyKey(drafts: DraftStore, draftKey: String, body: JsonObject): String {
        val fingerprint = body.toString()
        val pending =
            drafts.read(draftKey)?.let {
                runCatching { WireJson.decodeFromString<PendingAiRequest>(it) }.getOrNull()
            }
        val key = pending?.takeIf { it.body == fingerprint }?.key ?: UUID.randomUUID().toString()
        drafts.write(draftKey, WireJson.encodeToString(PendingAiRequest(key, fingerprint)))
        return key
    }

    @Serializable private data class PendingAiRequest(val key: String, val body: String)

    private fun offerRetry(action: () -> Unit) {
        retryAction = action
        _retryAvailable.value = true
    }

    private fun clearRetry() {
        retryAction = null
        _retryAvailable.value = false
    }

    // endregion

    /** Runs [action] on the IO dispatcher unless another action is running. */
    private fun <T> runAction(
        silentFailure: Boolean = false,
        onSuccess: (T) -> Unit = {},
        action: suspend () -> T,
    ) {
        if (_busy.value) return
        _busy.value = true
        clearRetry()
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { action() }
                onSuccess(result)
            } catch (e: Exception) {
                if (!silentFailure) handleFailure(e)
            } finally {
                _busy.value = false
            }
        }
    }

    private suspend fun handleFailure(error: Exception) {
        if (error is ApiException && error.code == 409) reloadState()
        if (error is ApiException && error.code == 401) forgetSession()
        val canEditServer =
            ru.offer.app.BuildConfig.DEBUG || ru.offer.app.BuildConfig.BUILD_TYPE == "phone"
        _message.value =
            when (error) {
                is ApiException -> error.message
                is ConnectException ->
                    if (canEditServer) {
                        "Сервер недоступен. Проверь адрес в профиле. Черновики сохранены."
                    } else {
                        "Сервер недоступен. Попробуй позже. Черновики сохранены."
                    }
                is SocketTimeoutException ->
                    "Сервер не ответил вовремя. Обнови данные, чтобы проверить результат."
                else -> error.message ?: "Не удалось выполнить действие"
            }
    }

    /** After a 409 the local revision is stale: load the current state, keep the drafts. */
    private suspend fun reloadState() {
        val auth = _auth.value ?: return
        runCatching { withContext(Dispatchers.IO) { applyState(api.state(auth.token)) } }
    }

    private fun forgetSession() {
        session.write(null)
        _auth.value = null
        _state.value = CareerState()
    }

    private fun requireAuth(): Auth = _auth.value ?: throw ApiException(401, "Войди в аккаунт")

    private fun applyState(state: CareerState) {
        _auth.value?.let { local.cacheState(it.userId, state) }
        _state.value = state
    }
}
