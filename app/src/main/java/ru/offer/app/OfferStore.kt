package ru.offer.app

import android.app.Application
import android.util.AtomicFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import ru.offer.core.*
import java.io.File

class OfferStore(private val directory: File) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file = AtomicFile(File(directory, "offer-state.json"))

    fun read(): OfferState {
        if (!file.baseFile.exists() && !File(file.baseFile.path + ".bak").exists()) return DemoData.create()
        val loaded = json.decodeFromString<OfferState>(file.openRead().bufferedReader().use { it.readText() })
        require(loaded.schemaVersion == 1) { "Неподдерживаемая версия данных" }
        return loaded
    }

    fun write(state: OfferState) {
        directory.mkdirs()
        val stream = file.startWrite()
        try {
            stream.write(json.encodeToString(OfferState.serializer(), state).toByteArray(Charsets.UTF_8))
            file.finishWrite(stream)
        } catch (error: Exception) {
            file.failWrite(stream)
            throw error
        }
    }
}

class OfferViewModel(application: Application) : AndroidViewModel(application) {
    private val store = OfferStore(application.filesDir)
    private val mutex = Mutex()
    private val _state = MutableStateFlow<OfferState?>(null)
    val state = _state.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _loadError = MutableStateFlow(false)
    val loadError = _loadError.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch(Dispatchers.IO) {
            try { _state.value = store.read(); _loadError.value = false }
            catch (_: Exception) { _loadError.value = true; _message.value = "Не удалось прочитать сохранённые данные. Они не перезаписаны." }
        }
    }

    fun dismissMessage() { _message.value = null }

    private fun update(success: String? = null, transform: (OfferState) -> OfferState) {
        viewModelScope.launch(Dispatchers.IO) {
            mutex.withLock {
                val current = _state.value ?: return@withLock
                _busy.value = true
                try {
                    val updated = transform(current)
                    store.write(updated)
                    _state.value = updated
                    if (success != null) _message.value = success
                } catch (e: IllegalArgumentException) { _message.value = e.message }
                catch (_: Exception) { _message.value = "Не удалось сохранить изменения. Попробуйте ещё раз." }
                finally { _busy.value = false }
            }
        }
    }

    fun saveProfile(profile: Profile) = update("Профиль сохранён") { it.copy(profile = profile, analyses = emptyMap()) }
    fun saveFact(fact: ExperienceFact) = update("Опыт сохранён") { s -> s.copy(facts = s.facts.filterNot { it.id == fact.id } + fact, analyses = emptyMap()) }
    fun confirmFact(id: String) = update { s -> s.copy(facts = s.facts.map { if (it.id == id) it.copy(confirmed = !it.confirmed) else it }, analyses = emptyMap()) }
    fun deleteFact(id: String) = update("Запись удалена") { s -> s.copy(facts = s.facts.filterNot { it.id == id }, analyses = emptyMap()) }
    fun saveJob(job: Job) = update("Вакансия сохранена") { s -> s.copy(jobs = if (s.jobs.any { it.id == job.id }) s.jobs.map { if (it.id == job.id) job else it } else listOf(job) + s.jobs, analyses = s.analyses - job.id) }
    fun changeStage(id: String, stage: Stage) = update("Этап обновлён") { s -> s.copy(jobs = s.jobs.map { if (it.id == id) it.copy(stage = stage) else it }) }
    fun deleteJob(id: String) = update("Вакансия удалена") { OfferActions.deleteJob(it, id) }
    fun analyze(id: String) = update { OfferActions.analyze(it, id) }
    fun startInterview(id: String) = update { OfferActions.startInterview(it, id) }
    fun answer(sessionId: String, text: String) = update { OfferActions.answer(it, sessionId, text) }
    fun changePlan(plan: Plan) = update("Тестовый тариф «${plan.title}» включён. Оплаты нет.") { it.copy(plan = plan) }
    fun resetUsage() = update("Тестовые лимиты сброшены") { it.copy(usage = Usage()) }
    fun reset(demo: Boolean) = update(if (demo) "Демопример загружен" else "Можно добавить свой опыт и вакансии") { if (demo) DemoData.create() else OfferState() }
}
