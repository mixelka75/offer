package ru.offer.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.offer.core.*
import java.time.LocalDate

@Composable
private fun EditorPage(title: String, onDismiss: () -> Unit, onSave: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize(), color = Paper) {
            Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, "Закрыть") }
                    Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
                PrimaryButton("Сохранить", Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), icon = Icons.Outlined.Check, onClick = onSave)
            }
        }
    }
}

@Composable
private fun Input(value: String, onChange: (String) -> Unit, label: String, lines: Int = 1, placeholder: String = "", error: Boolean = false) {
    OutlinedTextField(value, onChange, label = { Text(label) }, placeholder = { Text(placeholder) }, singleLine = lines == 1, minLines = lines, maxLines = if (lines == 1) 1 else 12, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), isError = error)
}

private fun splitSkills(value: String) = value.split(',', ';', '\n').map { it.trim() }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }

@Composable
fun JobEditor(existing: Job?, initialText: String = "", onDismiss: () -> Unit, onSave: (Job) -> Unit) {
    val initialIsUrl = initialText.trim().matches(Regex("https?://\\S+"))
    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var company by rememberSaveable { mutableStateOf(existing?.company.orEmpty()) }
    var salary by rememberSaveable { mutableStateOf(existing?.salary.orEmpty()) }
    var location by rememberSaveable { mutableStateOf(existing?.location ?: "Удалённо") }
    var description by rememberSaveable { mutableStateOf(existing?.description ?: if (initialIsUrl) "" else initialText) }
    var requirements by rememberSaveable { mutableStateOf(existing?.requirements?.joinToString(", ").orEmpty()) }
    var url by rememberSaveable { mutableStateOf(existing?.sourceUrl ?: if (initialIsUrl) initialText.trim() else "") }
    var note by rememberSaveable { mutableStateOf(existing?.note.orEmpty()) }
    var next by rememberSaveable { mutableStateOf(existing?.nextAction.orEmpty()) }
    var date by rememberSaveable { mutableStateOf(existing?.dueDate.orEmpty()) }
    var error by rememberSaveable { mutableStateOf("") }
    EditorPage(if (existing == null) "Новая вакансия" else "Изменить вакансию", onDismiss, onSave = {
        error = when {
            title.isBlank() || company.isBlank() -> "Укажите должность и компанию."
            date.isNotBlank() && runCatching { LocalDate.parse(date.trim()) }.isFailure -> "Дата должна быть в формате ГГГГ-ММ-ДД, например 2026-10-15."
            url.isNotBlank() && !url.trim().matches(Regex("https?://\\S+")) -> "Ссылка должна начинаться с https:// или http:// и не содержать пробелов."
            else -> ""
        }
        if (error.isEmpty()) onSave(Job(existing?.id ?: newId(), title.trim(), company.trim(), salary.trim().ifBlank { "Зарплата не указана" }, location.trim(), description.trim(), splitSkills(requirements), existing?.stage ?: Stage.SAVED, url.trim(), note.trim(), next.trim(), date.trim(), existing?.demo ?: false))
    }) {
        InfoNote("Добавьте текст вакансии и ключевые требования. Автоматический импорт с hh.ru пока не подключён.")
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        Input(title, { title = it }, "Должность *", error = error.isNotEmpty() && title.isBlank())
        Input(company, { company = it }, "Компания *", error = error.isNotEmpty() && company.isBlank())
        Input(salary, { salary = it }, "Зарплата", placeholder = "180 000 – 230 000 ₽")
        Input(location, { location = it }, "Город и формат работы")
        Input(description, { description = it }, "Описание вакансии", lines = 4)
        Input(requirements, { requirements = it }, "Требования через запятую", lines = 2, placeholder = "Kotlin, Jetpack Compose, Room")
        Input(url, { url = it }, "Ссылка на источник")
        HorizontalDivider(color = Line)
        Text("Следующий шаг", style = MaterialTheme.typography.titleLarge)
        Input(next, { next = it }, "Что нужно сделать", placeholder = "Подготовить примеры проектов")
        Input(date, { date = it }, "Дата · ГГГГ-ММ-ДД", placeholder = "2026-10-15")
        Input(note, { note = it }, "Мои заметки", lines = 3)
    }
}

@Composable
fun FactEditor(existing: ExperienceFact?, onDismiss: () -> Unit, onSave: (ExperienceFact) -> Unit) {
    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var detail by rememberSaveable { mutableStateOf(existing?.detail.orEmpty()) }
    var skills by rememberSaveable { mutableStateOf(existing?.skills?.joinToString(", ").orEmpty()) }
    var confirmed by rememberSaveable { mutableStateOf(existing?.confirmed ?: false) }
    var error by rememberSaveable { mutableStateOf(false) }
    EditorPage("Рабочий пример", onDismiss, onSave = {
        error = title.isBlank() || detail.trim().length < 20
        if (!error) onSave(ExperienceFact(existing?.id ?: newId(), title.trim(), detail.trim(), splitSkills(skills), confirmed))
    }) {
        InfoNote("Вспомни ситуацию, свои действия и результат. Используй только те факты и цифры, в которых уверен.", Icons.Outlined.AutoAwesome, Lilac)
        if (error) Text("Добавьте название и описание хотя бы из 20 символов.", color = MaterialTheme.colorScheme.error)
        Input(title, { title = it }, "Как назовём этот пример? *", placeholder = "Ускорил оформление заказа")
        Input(detail, { detail = it }, "Что сделал и что получилось? *", lines = 6)
        Input(skills, { skills = it }, "Навыки через запятую", lines = 2)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(confirmed, { confirmed = it })
            Text("Подтверждаю, что это мой опыт и факты верны", style = MaterialTheme.typography.bodyMedium)
        }
        Text("Неподтверждённые записи сохраняются как заметки, но не попадут в черновики откликов.", color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ProfileEditor(profile: Profile, demo: Boolean, onDismiss: () -> Unit, onSave: (Profile) -> Unit) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var role by rememberSaveable { mutableStateOf(profile.role) }
    var city by rememberSaveable { mutableStateOf(profile.city) }
    var salary by rememberSaveable { mutableStateOf(profile.desiredSalary) }
    var format by rememberSaveable { mutableStateOf(profile.workFormat) }
    var summary by rememberSaveable { mutableStateOf(profile.summary) }
    var skills by rememberSaveable { mutableStateOf(profile.skills.joinToString(", ")) }
    var resume by rememberSaveable { mutableStateOf(profile.resumeText) }
    var error by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val importText = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val buffer = ByteArray(262145)
                        var count = 0
                        while (count < buffer.size) {
                            val read = stream.read(buffer, count, buffer.size - count)
                            if (read < 0) break
                            count += read
                        }
                        require(count <= 262144) { "Файл больше 256 КБ. Вставьте нужную часть текста вручную." }
                        String(buffer, 0, count, Charsets.UTF_8)
                    } ?: throw IllegalStateException("Не удалось открыть файл")
                }
            }
            result.onSuccess { resume = it; error = "" }.onFailure { error = it.message ?: "Не удалось прочитать файл" }
        }
    }
    EditorPage("Мой профиль", onDismiss, onSave = {
        error = if (name.isBlank() || role.isBlank()) "Укажите имя и желаемую должность." else ""
        if (error.isEmpty()) onSave(Profile(name.trim(), role.trim(), city.trim(), salary.trim(), summary.trim(), splitSkills(skills), format.trim(), resume.trim()))
    }) {
        if (demo) InfoNote("Вы редактируете демопример. Чтобы убрать все вымышленные записи и вакансии, выберите «Начать свой поиск» в профиле.")
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        Input(name, { name = it }, "Имя *")
        Input(role, { role = it }, "Желаемая должность *")
        Input(city, { city = it }, "Город")
        Input(salary, { salary = it }, "Желаемая зарплата", placeholder = "от 180 000 ₽")
        Input(format, { format = it }, "Формат работы", placeholder = "Удалённо / гибрид / офис")
        Input(summary, { summary = it }, "О себе и своих задачах", lines = 4)
        Input(skills, { skills = it }, "Навыки через запятую", lines = 3)
        HorizontalDivider(color = Line)
        Text("Опыт и образование", style = MaterialTheme.typography.titleLarge)
        Text("Вставьте текст резюме или загрузите UTF-8 .txt. Импорт PDF и DOCX будет отдельным этапом.", style = MaterialTheme.typography.bodySmall, color = Muted)
        OutlinedButton(onClick = { importText.launch(arrayOf("text/plain")) }, shape = RoundedCornerShape(12.dp)) { Icon(Icons.Outlined.UploadFile, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Загрузить текстовый файл") }
        Input(resume, { resume = it }, "Текст резюме", lines = 5)
    }
}
