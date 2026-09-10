package ru.offer.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.offer.core.*

private val pagePadding = PaddingValues(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 28.dp)

@Composable
fun TodayScreen(state: OfferState, onJob: (String) -> Unit, onJobs: () -> Unit, onTrain: (String) -> Unit, onAddJob: () -> Unit, onExperience: () -> Unit, onProfile: () -> Unit) {
    val tasks = state.jobs.filter { it.nextAction.isNotBlank() && it.stage !in listOf(Stage.OFFER, Stage.REJECTED) }.sortedBy { it.dueDate.ifBlank { "9999" } }
    val nextInterview = state.jobs.firstOrNull { it.stage == Stage.INTERVIEW }
    val milestones = listOf(state.profile.role.isNotBlank(), state.facts.any { it.confirmed }, state.jobs.isNotEmpty(), state.jobs.any { it.stage != Stage.SAVED }, state.sessions.any { it.finished }, state.jobs.any { it.stage == Stage.OFFER })
    LazyColumn(contentPadding = pagePadding, verticalArrangement = Arrangement.spacedBy(22.dp)) {
        item {
            PageTitle(if (state.profile.name.isBlank()) "Начнём знакомство" else "Привет, ${state.profile.name.split(" ").first()}", "Работа, к которой\nхочется двигаться.")
        }
        item {
            OfferCard(color = Ink) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Pill("ТВОЙ СЛЕДУЮЩИЙ ШАГ", Forest, Lime)
                    Icon(Icons.Outlined.NorthEast, null, Modifier.size(26.dp), Lime)
                }
                Spacer(Modifier.height(4.dp))
                Text(if (nextInterview != null) "Покажи, на что\nты способен." else "Большие перемены\nначинаются с тебя.", style = MaterialTheme.typography.headlineMedium, color = White)
                Text(if (nextInterview != null) "${nextInterview.company} · ${nextInterview.title}\n${nextInterview.dueDate.takeIf { it.isNotBlank() }?.let(::friendlyDate) ?: "Подготовка к встрече"}" else "Собери опыт, выбери вакансии\nи подготовься к следующей встрече.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBFCABA))
                Button(onClick = { if (nextInterview != null) onTrain(nextInterview.id) else if (state.profile.role.isBlank()) onProfile() else onAddJob() }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)) {
                    Text(if (nextInterview != null) "Подготовиться к встрече" else if (state.profile.role.isBlank()) "Рассказать о себе" else "Добавить вакансию", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Outlined.ArrowForward, null, Modifier.size(18.dp))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("В поиске" to state.jobs.count { it.stage !in listOf(Stage.REJECTED, Stage.OFFER) }, "Интервью" to state.jobs.count { it.stage == Stage.INTERVIEW }, "Предложения" to state.jobs.count { it.stage == Stage.OFFER }).forEach { (label, count) ->
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(White).padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(count.toString().padStart(2, '0'), style = MaterialTheme.typography.headlineMedium)
                        Text(label, fontSize = 10.sp, color = Muted)
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Ближайшие шаги", "Все", onJobs)
                if (tasks.isEmpty()) {
                    Text("Добавьте следующий шаг и дату в карточке вакансии. Здесь появится ваш план.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                } else tasks.take(3).forEach { job ->
                    Row(Modifier.fillMaxWidth().clickable { onJob(job.id) }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(if (job.stage == Stage.INTERVIEW) Lilac else Line), contentAlignment = Alignment.Center) { Icon(if (job.stage == Stage.INTERVIEW) Icons.Outlined.Forum else Icons.Outlined.Schedule, null, Modifier.size(20.dp)) }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(job.nextAction, style = MaterialTheme.typography.titleMedium)
                            Text(listOf(job.company, friendlyDate(job.dueDate)).filter { it.isNotBlank() }.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        Icon(Icons.Outlined.ChevronRight, null, tint = Muted)
                    }
                }
            }
        }
        item {
            OfferCard(color = Color(0xFFECEEE5)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Твой путь к офферу", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("${milestones.count { it }} / 6", style = MaterialTheme.typography.labelLarge, color = Forest)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    milestones.forEach { done -> Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(8.dp)).background(if (done) Forest else Color(0xFFD3D8CA))) }
                }
                Text("Профиль · опыт · вакансии · отклики · тренировка · предложение", style = MaterialTheme.typography.bodySmall, color = Forest)
                TextButton(onClick = onExperience, contentPadding = PaddingValues(0.dp)) { Text("Дополнить мой опыт"); Spacer(Modifier.width(8.dp)); Icon(Icons.Outlined.ArrowForward, null, Modifier.size(17.dp)) }
            }
        }
        if (state.demo) item { InfoNote("Это демонстрационный поиск: профиль, компании и вакансии вымышлены. Начать свой можно в профиле.") }
    }
}

@Composable
fun JobsScreen(state: OfferState, onJob: (String) -> Unit, onAdd: () -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    val jobs = state.jobs.filter { (filter == null || it.stage.name == filter) && (it.title.contains(search, true) || it.company.contains(search, true)) }
    LazyColumn(contentPadding = pagePadding, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { PageTitle("Твоя подборка", "Возможности\nв одном месте.", "Сохраняй интересное и следи за каждым этапом.") }
        item {
            OutlinedTextField(search, { search = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Должность или компания") }, leadingIcon = { Icon(Icons.Outlined.Search, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(filter == null, { filter = null }, label = { Text("Все · ${state.jobs.size}") })
                Stage.entries.forEach { stage -> FilterChip(filter == stage.name, { filter = stage.name }, label = { Text("${stage.title} · ${state.jobs.count { it.stage == stage }}") }) }
            }
        }
        item { PrimaryButton("Добавить вакансию", Modifier.fillMaxWidth(), icon = Icons.Outlined.Add, onClick = onAdd) }
        if (jobs.isEmpty()) item { Text(if (state.jobs.isEmpty()) "Добавьте первую вакансию: вставьте описание или поделитесь им из браузера." else "По этим условиям вакансий нет. Попробуйте другой поиск или этап.", style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.padding(vertical = 20.dp)) }
        items(jobs, key = { it.id }) { JobCard(it) { onJob(it.id) } }
    }
}

@Composable
fun PreparationScreen(state: OfferState, onTrain: (String) -> Unit, onSession: (String) -> Unit, onAdd: () -> Unit, onPlans: () -> Unit) {
    LazyColumn(contentPadding = pagePadding, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item { PageTitle("Практика даёт уверенность", "Твои истории.\nУверенные ответы.", "Репетиция интервью под конкретную вакансию.") }
        item {
            OfferCard(color = Lilac) {
                Icon(Icons.Outlined.Forum, null, Modifier.size(30.dp))
                Text("Знакомые вопросы.\nТвой собственный ответ.", style = MaterialTheme.typography.titleLarge)
                Text("5 вопросов о твоём опыте, решениях и мотивации. Ответы можно писать в своём темпе.", style = MaterialTheme.typography.bodyMedium)
                Pill("ТЕКСТОВАЯ ТРЕНИРОВКА", White)
            }
        }
        item { InfoNote("Сейчас работает локальный тренажёр с заданными вопросами. Подсказки проверяют структуру ответа; профессиональные знания и достоверность фактов он не оценивает.") }
        if (!state.canInterview) item { TextButton(onClick = onPlans) { Text("Лимит новых тренировок исчерпан → сменить тариф") } }
        item { SectionTitle("Выбери вакансию") }
        if (state.jobs.isEmpty()) item { EmptyState("Начнём с вакансии", "Вопросы будут связаны с должностью и её требованиями.", "Добавить вакансию", onAction = onAdd) }
        items(state.jobs.filter { it.stage != Stage.REJECTED }, key = { "training-${it.id}" }) { job ->
            val pending = state.sessions.find { it.jobId == job.id && !it.finished }
            OfferCard {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    CompanyMark(job.company)
                    Column(Modifier.weight(1f)) { Text(job.title, style = MaterialTheme.typography.titleMedium); Text(job.company, color = Muted, style = MaterialTheme.typography.bodySmall) }
                }
                PrimaryButton(if (pending != null) "Продолжить · ${pending.turns.size}/5" else "Начать тренировку", Modifier.fillMaxWidth(), enabled = state.canInterview || pending != null, icon = Icons.Outlined.PlayArrow, onClick = { if (pending != null) onSession(pending.id) else onTrain(job.id) })
            }
        }
        val finished = state.sessions.filter { it.finished }
        if (finished.isNotEmpty()) item { SectionTitle("Твои тренировки") }
        items(finished, key = { it.id }) { session ->
            OfferCard(Modifier.clickable { onSession(session.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(session.jobTitle, style = MaterialTheme.typography.titleMedium); Text("${session.company} · ${friendlyDate(session.date)}", style = MaterialTheme.typography.bodySmall, color = Muted) }
                    Icon(Icons.Outlined.CheckCircle, null, tint = Forest)
                }
                Text("Посмотреть ответы и подсказки →", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ExperienceScreen(state: OfferState, onAdd: () -> Unit, onEdit: (String) -> Unit, onConfirm: (String) -> Unit, onDelete: (String) -> Unit) {
    var deleteId by remember { mutableStateOf<String?>(null) }
    LazyColumn(contentPadding = pagePadding, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item { PageTitle("Основа сильного резюме", "Твой опыт\nимеет значение.", "Сохрани проекты, решения и результаты. Они пригодятся в откликах и на интервью.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(counted(state.facts.size, "запись", "записи", "записей"), Lilac)
                Pill("${state.facts.count { it.confirmed }} подтверждено тобой", Lime)
            }
        }
        item { PrimaryButton("Добавить рабочий пример", Modifier.fillMaxWidth(), icon = Icons.Outlined.Add, onClick = onAdd) }
        if (state.facts.isEmpty()) item { EmptyState("Вспомни один проект", "Что нужно было сделать? Что сделал именно ты? Какой результат получил?", "Записать пример", Icons.Outlined.AutoAwesome, onAdd) }
        items(state.facts, key = { it.id }) { fact ->
            OfferCard {
                Row(verticalAlignment = Alignment.Top) {
                    Text(fact.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onEdit(fact.id) }, modifier = Modifier.size(28.dp)) { Icon(Icons.Outlined.Edit, "Изменить ${fact.title}", Modifier.size(18.dp), Muted) }
                }
                Text(fact.detail, style = MaterialTheme.typography.bodyMedium)
                if (fact.skills.isNotEmpty()) Text(fact.skills.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = Forest)
                HorizontalDivider(color = Line)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(fact.confirmed, { onConfirm(fact.id) }, colors = CheckboxDefaults.colors(checkedColor = Forest))
                    Text(if (fact.confirmed) "Подтверждено мной" else "Подтвердить факты", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = { deleteId = fact.id }, modifier = Modifier.size(32.dp)) { Icon(Icons.Outlined.DeleteOutline, "Удалить ${fact.title}", Modifier.size(18.dp), Muted) }
                }
            }
        }
        item { InfoNote("В черновики писем и резюме попадают только подтверждённые тобой записи. Проверки работодателем здесь нет.") }
    }
    deleteId?.let { id -> AlertDialog(onDismissRequest = { deleteId = null }, title = { Text("Удалить запись?") }, text = { Text("Рабочий пример исчезнет из профиля. Сохранённые разборы вакансий будут сброшены.") }, confirmButton = { TextButton(onClick = { onDelete(id); deleteId = null }) { Text("Удалить") } }, dismissButton = { TextButton(onClick = { deleteId = null }) { Text("Отмена") } }) }
}

@Composable
fun ProfileScreen(state: OfferState, onEdit: () -> Unit, onPlan: (Plan) -> Unit, onResetUsage: () -> Unit, onReset: (Boolean) -> Unit) {
    var resetDemo by remember { mutableStateOf<Boolean?>(null) }
    val usage = state.usage.current()
    LazyColumn(contentPadding = pagePadding, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item { PageTitle("Твоя точка опоры", "Профиль и планы.") }
        item {
            OfferCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(58.dp).clip(RoundedCornerShape(20.dp)).background(Lime), contentAlignment = Alignment.Center) { Text(state.profile.name.take(1).ifBlank { "Я" }, fontSize = 28.sp, fontWeight = FontWeight.SemiBold) }
                    Column(Modifier.weight(1f)) { Text(state.profile.name.ifBlank { "Как тебя зовут?" }, style = MaterialTheme.typography.titleLarge); Text(state.profile.role.ifBlank { "Добавь карьерную цель" }, style = MaterialTheme.typography.bodyMedium, color = Muted) }
                }
                if (state.profile.city.isNotBlank()) Text("${state.profile.city} · ${state.profile.workFormat}", style = MaterialTheme.typography.bodyMedium)
                if (state.profile.desiredSalary.isNotBlank()) Text(state.profile.desiredSalary, style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("Редактировать профиль") }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle("Тестовая подписка")
                Text("Переключай тарифы свободно. Оплата не подключена, деньги не списываются.", style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
        }
        items(Plan.entries.toList(), key = { it.name }) { plan ->
            val selected = state.plan == plan
            OfferCard(Modifier.clickable { onPlan(plan) }, color = if (selected) Lime else White) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RadioButton(selected, { onPlan(plan) }, colors = RadioButtonDefaults.colors(selectedColor = Ink))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(plan.title, style = MaterialTheme.typography.titleLarge)
                        Text("${counted(plan.analyses, "разбор", "разбора", "разборов")} · ${counted(plan.interviews, "тренировка", "тренировки", "тренировок")} / месяц", style = MaterialTheme.typography.bodySmall)
                    }
                    if (selected) Icon(Icons.Outlined.Check, null, Modifier.size(21.dp))
                }
            }
        }
        item {
            OfferCard {
                Text("Использовано в этом месяце", style = MaterialTheme.typography.titleMedium)
                Text("Разборы: ${usage.analyses} из ${state.plan.analyses}\nТренировки: ${usage.interviews} из ${state.plan.interviews}", style = MaterialTheme.typography.bodyMedium)
                Text("Переключение тарифа сохраняет расход. Открытые тренировки можно продолжать.", style = MaterialTheme.typography.bodySmall, color = Muted)
                TextButton(onClick = onResetUsage, contentPadding = PaddingValues(0.dp)) { Text("Сбросить тестовые лимиты") }
            }
        }
        item {
            OfferCard {
                Text("Данные на этом устройстве", style = MaterialTheme.typography.titleMedium)
                Text("Профиль, вакансии и ответы сохраняются локально. Внешний ИИ и hh.ru пока не подключены.", style = MaterialTheme.typography.bodyMedium, color = Muted)
                OutlinedButton(onClick = { resetDemo = false }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text(if (state.demo) "Начать свой поиск" else "Удалить все мои данные") }
                TextButton(onClick = { resetDemo = true }, modifier = Modifier.fillMaxWidth()) { Text("Загрузить демопример") }
            }
        }
        item { Text("ОФФЕР / 0.1.0\nТвой следующий карьерный шаг.", style = MaterialTheme.typography.bodySmall, color = Muted, lineHeight = 21.sp) }
    }
    resetDemo?.let { demo ->
        AlertDialog(onDismissRequest = { resetDemo = null }, title = { Text(if (demo) "Загрузить демопример?" else if (state.demo) "Начать свой поиск?" else "Удалить все данные?") }, text = { Text("Текущий профиль, вакансии, разборы и тренировки будут удалены с этого устройства. ${if (demo) "Вместо них появятся вымышленные примеры." else "Откроется пустой профиль."}") }, confirmButton = { TextButton(onClick = { onReset(demo); resetDemo = null }) { Text("Продолжить") } }, dismissButton = { TextButton(onClick = { resetDemo = null }) { Text("Отмена") } })
    }
}
