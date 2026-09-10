package ru.offer.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.offer.core.*

@Composable
fun JobDetailScreen(job: Job, analysis: Analysis?, state: OfferState, busy: Boolean, onBack: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, onStage: (Stage) -> Unit, onAnalyze: () -> Unit, onTrain: () -> Unit, onPlans: () -> Unit) {
    var deleteDialog by remember { mutableStateOf(false) }
    var resultTab by rememberSaveable(job.id) { mutableIntStateOf(0) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    LazyColumn(contentPadding = PaddingValues(24.dp, 4.dp, 24.dp, 28.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Icon(Icons.Outlined.ArrowBack, null, Modifier.size(18.dp)); Spacer(Modifier.width(7.dp)); Text("Назад") }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, "Редактировать вакансию") }
                IconButton(onClick = { deleteDialog = true }) { Icon(Icons.Outlined.DeleteOutline, "Удалить вакансию") }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) { CompanyMark(job.company); Text(job.company, style = MaterialTheme.typography.titleLarge); if (job.demo) Pill("Демо", Line) }
                Text(job.title, style = MaterialTheme.typography.headlineLarge)
                Text(job.salary, style = MaterialTheme.typography.titleLarge)
                Text(job.location, color = Muted)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Этап поиска", style = MaterialTheme.typography.labelLarge)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Stage.entries.forEach { stage -> FilterChip(selected = job.stage == stage, onClick = { onStage(stage) }, label = { Text(stage.title) }) }
                }
            }
        }
        if (job.nextAction.isNotBlank()) item {
            OfferCard(color = Lilac) {
                Text("СЛЕДУЮЩИЙ ШАГ", style = MaterialTheme.typography.labelMedium)
                Text(job.nextAction, style = MaterialTheme.typography.titleMedium)
                if (job.dueDate.isNotBlank()) Text(friendlyDate(job.dueDate), style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Text("О вакансии", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(9.dp))
            Text(job.description.ifBlank { "Добавьте описание вакансии через кнопку редактирования." }, style = MaterialTheme.typography.bodyMedium)
            if (job.requirements.isNotEmpty()) Text(job.requirements.joinToString(" · "), Modifier.padding(top = 12.dp), color = Forest, style = MaterialTheme.typography.labelLarge)
        }
        if (job.sourceUrl.isNotBlank()) item {
            TextButton(onClick = { clipboard.setText(AnnotatedString(job.sourceUrl)); copied = true }, contentPadding = PaddingValues(0.dp)) { Text("Скопировать ссылку на источник"); Spacer(Modifier.width(8.dp)); Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp)) }
        }
        if (job.note.isNotBlank()) item { OfferCard { Text("Мои заметки", style = MaterialTheme.typography.titleMedium); Text(job.note, style = MaterialTheme.typography.bodyMedium) } }
        item { HorizontalDivider(color = Line) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Подготовь сильный отклик")
                Text("Сопоставим требования с твоим профилем и подготовим черновики на основе подтверждённого опыта.", style = MaterialTheme.typography.bodyMedium, color = Muted)
                PrimaryButton(if (analysis == null) "Разобрать вакансию" else "Обновить разбор", Modifier.fillMaxWidth(), enabled = !busy && state.canAnalyze, icon = Icons.Outlined.AutoAwesome, onClick = onAnalyze)
                if (!state.canAnalyze) TextButton(onClick = onPlans) { Text("Лимит разборов исчерпан · сменить тестовый тариф") }
            }
        }
        if (analysis != null) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Требования", "Письмо", "Резюме").forEachIndexed { index, title -> FilterChip(resultTab == index, { resultTab = index; copied = false }, label = { Text(title) }) }
                }
            }
            if (resultTab == 0) {
                if (analysis.matches.isEmpty()) item { InfoNote("Для сопоставления добавьте требования вакансии в её карточке.") }
                itemsIndexed(analysis.matches) { _, match ->
                    OfferCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(when (match.kind) { EvidenceKind.EXAMPLE -> Icons.Outlined.CheckCircle; EvidenceKind.DECLARED -> Icons.Outlined.RadioButtonUnchecked; EvidenceKind.MISSING -> Icons.Outlined.HelpOutline }, null, Modifier.size(21.dp), Forest)
                            Text(match.requirement, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        }
                        Pill(when (match.kind) { EvidenceKind.EXAMPLE -> "Есть рабочий пример"; EvidenceKind.DECLARED -> "Указано в профиле"; EvidenceKind.MISSING -> "Нужно уточнить" }, if (match.kind == EvidenceKind.EXAMPLE) Lime else Line)
                        Text(match.evidence, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                item { InfoNote("Это локальное сопоставление явных навыков. Оно не определяет вероятность найма и не заменяет профессиональную оценку.") }
                item { OfferCard { Text("Что сделать дальше", style = MaterialTheme.typography.titleMedium); analysis.nextSteps.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) } } }
            } else {
                item {
                    val text = if (resultTab == 1) analysis.coverLetter else analysis.resume
                    OfferCard {
                        Pill("ЧЕРНОВИК", Lilac)
                        Text(text, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(text)); copied = true }, shape = RoundedCornerShape(12.dp)) { Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp)); Spacer(Modifier.width(7.dp)); Text(if (copied) "Скопировано" else "Копировать") }
                            OutlinedButton(onClick = { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "Поделиться черновиком")) }, shape = RoundedCornerShape(12.dp)) { Icon(Icons.Outlined.Share, "Поделиться", Modifier.size(18.dp)) }
                        }
                    }
                }
                item { InfoNote("Черновик собран шаблоном из вашего профиля и подтверждённых записей. Перечитайте его перед отправкой. Автоматических откликов нет.") }
            }
        }
        item {
            OfferCard(color = Lilac) {
                Text("Проговори свой опыт", style = MaterialTheme.typography.titleLarge)
                Text("Пять вопросов помогут подготовиться к разговору о себе и своих проектах.", style = MaterialTheme.typography.bodyMedium)
                val pending = state.sessions.any { it.jobId == job.id && !it.finished }
                PrimaryButton(if (pending) "Продолжить тренировку" else "Пройти тренировку", Modifier.fillMaxWidth(), enabled = !busy && (state.canInterview || pending), icon = Icons.Outlined.PlayArrow, onClick = onTrain)
                if (!state.canInterview && !pending) TextButton(onClick = onPlans) { Text("Выбрать другой тестовый тариф") }
            }
        }
    }
    if (deleteDialog) AlertDialog(onDismissRequest = { deleteDialog = false }, title = { Text("Удалить вакансию?") }, text = { Text("Её разбор, заметки и связанные тренировки также будут удалены.") }, confirmButton = { TextButton(onClick = { deleteDialog = false; onDelete() }) { Text("Удалить") } }, dismissButton = { TextButton(onClick = { deleteDialog = false }) { Text("Отмена") } })
}

@Composable
fun InterviewScreen(session: InterviewSession, busy: Boolean, onBack: () -> Unit, onAnswer: (String) -> Unit) {
    var answer by rememberSaveable(session.id, session.turns.size) { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    LazyColumn(contentPadding = PaddingValues(24.dp, 4.dp, 24.dp, 28.dp), verticalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.imePadding()) {
        item { TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Icon(Icons.Outlined.ArrowBack, null, Modifier.size(18.dp)); Spacer(Modifier.width(7.dp)); Text("Вернуться") } }
        item { PageTitle(session.company, if (session.finished) "Ты уже\nна шаг увереннее." else "Давай\nпорепетируем.", session.jobTitle) }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Pill(if (session.finished) "ТРЕНИРОВКА ЗАВЕРШЕНА" else "ВОПРОС ${session.turns.size + 1} ИЗ ${session.questions.size}", if (session.finished) Lime else Lilac)
                Spacer(Modifier.weight(1f))
                Text("${session.turns.size}/${session.questions.size}", style = MaterialTheme.typography.labelLarge, color = Muted)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(progress = { session.turns.size.toFloat() / session.questions.size }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)), color = Forest, trackColor = Line)
        }
        if (!session.finished) {
            val last = session.turns.lastOrNull()
            if (last != null) item { OfferCard(color = Lilac) { Text("Подсказка к предыдущему ответу", style = MaterialTheme.typography.titleMedium); Text(last.feedback, style = MaterialTheme.typography.bodyMedium) } }
            item {
                OfferCard {
                    Icon(Icons.Outlined.Forum, null, tint = Forest)
                    Text(session.questions[session.turns.size], style = MaterialTheme.typography.titleLarge)
                }
            }
            item {
                OutlinedTextField(answer, { answer = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Твой ответ") }, placeholder = { Text("Ситуация → мои действия → результат") }, minLines = 5, maxLines = 12, shape = RoundedCornerShape(18.dp), supportingText = { Text("Ответ сохранится после нажатия кнопки. Можно вернуться к тренировке позже.") })
            }
            item { PrimaryButton(if (session.turns.size + 1 == session.questions.size) "Завершить и получить разбор" else "Сохранить ответ и продолжить", Modifier.fillMaxWidth(), enabled = answer.trim().length >= 10 && !busy, onClick = { onAnswer(answer) }) }
            item { InfoNote("Это текстовая репетиция. Локальные подсказки оценивают форму ответа по простым правилам, а не ваши профессиональные навыки.") }
        } else {
            item { InfoNote("Все 5 ответов сохранены. Перечитайте подсказки и попробуйте проговорить примеры вслух перед реальной встречей.", Icons.Outlined.CheckCircle, Lime) }
            itemsIndexed(session.turns) { index, turn ->
                OfferCard {
                    Text("${index + 1}. ${turn.question}", style = MaterialTheme.typography.titleMedium)
                    Text(turn.answer, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = Line)
                    Text("Что можно улучшить", style = MaterialTheme.typography.labelLarge, color = Forest)
                    Text(turn.feedback, style = MaterialTheme.typography.bodyMedium, color = Forest)
                }
            }
            item { PrimaryButton(if (copied) "Разбор скопирован" else "Скопировать разбор", Modifier.fillMaxWidth(), icon = Icons.Outlined.ContentCopy, onClick = { clipboard.setText(AnnotatedString(session.turns.joinToString("\n\n") { "${it.question}\n${it.answer}\n\nПодсказка: ${it.feedback}" })); copied = true }) }
        }
    }
}
