package ru.offer.app.simulator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.offer.app.ui.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobsCatalog(
    catalog: Catalog, ownJobs: List<Vacancy>, preferredDirection: String, modifier: Modifier = Modifier, listState: LazyListState = rememberLazyListState(),
    onOpen: (Vacancy) -> Unit, onAdd: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var search by rememberSaveable { mutableStateOf("") }
    var direction by rememberSaveable(preferredDirection) {
        mutableStateOf(preferredDirection.takeIf { value -> catalog.directions.any { it.id == value } }.orEmpty())
    }
    var experience by rememberSaveable { mutableStateOf("") }
    var format by rememberSaveable { mutableStateOf("") }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    val jobs = remember(catalog.jobs, ownJobs) { catalog.jobs + ownJobs }
    val filtered = remember(jobs, search, direction, experience, format) {
        jobs.filter {
            (direction.isEmpty() || it.direction == direction) &&
                (experience.isEmpty() || it.experience == experience) &&
                (format.isEmpty() || it.format == format) &&
                (it.title + it.company + it.requirements.joinToString()).contains(search, true)
        }
    }
    LazyColumn(modifier.testTag("jobs-list"), state = listState, contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item("intro", "intro") { PageTitle("Исследуй возможности", "Работы для тебя", "От первой подработки до смены профессии.") }
        item("search", "search") {
            TextField(search, { search = it }, placeholder = { Text("Профессия или навык") }, modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = { if (search.isNotEmpty()) IconButton(onClick = { search = "" }) { Icon(Icons.Outlined.Close, "Очистить поиск") } },
                singleLine = true, shape = CircleShape,
                colors = TextFieldDefaults.colors(focusedContainerColor = colors.surfaceContainerHigh, unfocusedContainerColor = colors.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
        }
        item("directions", "chips") { Chips(listOf("" to "Все направления") + catalog.directions.map { it.id to it.title }, direction) { direction = it } }
        item("actions", "actions") {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { filtersOpen = !filtersOpen }) {
                    Icon(Icons.Outlined.Tune, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                    Text(if (filtersOpen) "Скрыть фильтры" else "Фильтры" + if (experience.isNotEmpty() || format.isNotEmpty()) " · выбраны" else "")
                }
                TextButton(onClick = onAdd) { Icon(Icons.Outlined.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Своя вакансия") }
            }
        }
        if (filtersOpen) item("filters", "chips") {
            Column {
                Chips(listOf("" to "Любой опыт", "Без опыта" to "Без опыта", "До 1 года" to "До 1 года", "1–3 года" to "1–3 года"), experience) { experience = it }
                Chips(listOf("" to "Любой формат", "Удалённо" to "Удалённо", "Сменный график" to "Сменный график", "Офис" to "Офис"), format) { format = it }
            }
        }
        item("count", "text") { Text("${filtered.size} вакансий · для твоей практики", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge) }
        if (filtered.isEmpty()) item("empty", "note") { InfoNote("Ничего не найдено. Измени фильтры или добавь свою вакансию.") }
        items(filtered, key = { "job-${it.id}" }, contentType = { "vacancy" }) { job -> VacancyCard(job) { onOpen(job) } }
    }
}

@Composable
fun ResumesCatalog(
    catalog: Catalog, resumes: List<Resume>, drafts: List<Pair<String, Resume>>, modifier: Modifier = Modifier, listState: LazyListState = rememberLazyListState(),
    onNew: () -> Unit, onImport: () -> Unit, onOpen: (Resume) -> Unit, onDraft: (String, Resume) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var direction by rememberSaveable { mutableStateOf("") }
    val latest = remember(resumes) { resumes.groupBy { it.id }.values.mapNotNull { versions -> versions.maxByOrNull { it.version } } }
    val examples = remember(catalog.resumes, direction) { catalog.resumes.filter { direction.isEmpty() || it.direction == direction } }
    LazyColumn(modifier.testTag("resumes-list"), state = listState, contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item("intro", "intro") { PageTitle("Покажи свои сильные стороны", "Твои резюме", "Начни с чистого листа или загрузи готовое.") }
        item("create", "button") { PrimaryButton("Составить резюме", Modifier.fillMaxWidth(), onClick = onNew) }
        item("import", "button") { OutlinedButton(onClick = onImport) { Text("Импорт PDF, DOCX, TXT") } }
        item("limits", "text") { Text("До 5 МБ и 20 страниц. После импорта проверь и распредели текст по разделам.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
        items(latest, key = { "own-${it.id}" }, contentType = { "own-resume" }) { resume ->
            OfferCard(onClick = { onOpen(resume) }) {
                Text(resume.title, style = MaterialTheme.typography.titleLarge)
                Pill("Версия ${resume.version}", colors.primaryContainer)
                Text(if (resume.confirmed) "Факты подтверждены тобой" else "Черновик · проверь факты", color = colors.onSurfaceVariant)
            }
        }
        if (drafts.isNotEmpty()) item("drafts", "heading") { SectionTitle("Черновики на устройстве") }
        items(drafts, key = { "draft-${it.first}" }, contentType = { "draft" }) { (key, draft) ->
            TextButton(onClick = { onDraft(key, draft) }) { Text(draft.title.ifBlank { "Незавершённое резюме" } + " · продолжить") }
        }
        item("examples", "heading") { SectionTitle("Как пишут другие") }
        item("examples-note", "text") { Text("Вымышленные примеры для разных профессий и опыта.", color = colors.onSurfaceVariant) }
        item("directions", "chips") { Chips(listOf("" to "Все") + catalog.directions.map { it.id to it.title }, direction) { direction = it } }
        items(examples, key = { "example-${it.id}" }, contentType = { "example-resume" }) { resume ->
            OfferCard(onClick = { onOpen(resume) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(16.dp), color = colors.secondaryContainer) {
                        Icon(Icons.Outlined.Description, null, Modifier.padding(12.dp), tint = colors.onSecondaryContainer)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Учебное резюме", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                        Text(resume.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = colors.onSurfaceVariant)
                }
                Text(resume.skills, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
