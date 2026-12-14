package ru.offer.app.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.offer.app.data.ApplicationStages
import ru.offer.app.data.DraftStore
import ru.offer.app.data.JobAction
import ru.offer.app.data.RealApplication
import ru.offer.app.data.Resume
import ru.offer.app.ui.components.Chips
import ru.offer.app.ui.components.InfoNote
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.OfferTextField
import ru.offer.app.ui.components.Pill
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.theme.OfferTokens

/** What the user filled in [JobActionSheet]. */
data class JobActionInput(
    val resume: Resume,
    val letter: String,
    val response: String,
    val stage: String,
    val note: String,
)

/**
 * Picks a resume version (plus a cover letter, the employer's answer, a stage) for [action] on the
 * vacancy [jobId]. [existing] is the real application being edited, if any.
 *
 * Text fields are kept as drafts until the submission succeeds.
 */
@Composable
fun JobActionSheet(
    action: JobAction,
    jobId: String,
    existing: RealApplication?,
    resumes: List<Resume>,
    latestResumes: List<Resume>,
    busy: Boolean,
    message: String?,
    drafts: DraftStore,
    onSubmit: (input: JobActionInput, onSaved: () -> Unit) -> Unit,
    onWriteResume: () -> Unit,
    onClose: () -> Unit,
) {
    val extra = OfferTokens.colors
    val formKey = "${action.wireName}-$jobId-${existing?.id.orEmpty()}"
    var selected by
        remember(formKey) {
            mutableStateOf(
                existing?.let { application ->
                    resumes.find {
                        it.id == application.resumeId && it.version == application.resumeVersion
                    }
                } ?: latestResumes.firstOrNull()
            )
        }
    var letter by rememberDraft(drafts, "$formKey-letter", existing?.letter.orEmpty())
    var response by rememberDraft(drafts, "$formKey-response", existing?.response.orEmpty())
    var note by rememberDraft(drafts, "$formKey-note", existing?.note.orEmpty())
    var stage by rememberSaveable(existing?.id) { mutableStateOf(existing?.stage ?: "Отклик") }
    val usesAi = action != JobAction.TrackApplication
    val canSubmit = selected?.let { !usesAi || it.confirmed } ?: false

    OfferSheet(
        title = action.title(),
        subtitle = action.subtitle(),
        busy = busy,
        onClose = onClose,
        actions = {
            if (latestResumes.isNotEmpty()) {
                PrimaryButton(
                    action.buttonLabel(),
                    Modifier.fillMaxWidth(),
                    enabled = !busy && canSubmit,
                    onClick = {
                        val input = JobActionInput(selected!!, letter, response, stage, note)
                        onSubmit(input) {
                            listOf("letter", "response", "note").forEach {
                                drafts.clearDraft("$formKey-$it")
                            }
                        }
                    },
                )
            }
        },
    ) {
        if (latestResumes.isEmpty()) {
            InfoNote(
                "Сначала составь своё резюме. Даже без опыта можно описать навыки и учебные задачи.",
                color = extra.infoContainer,
                contentColor = extra.onInfoContainer,
            )
            PrimaryButton(
                "Составить резюме",
                Modifier.fillMaxWidth(),
                icon = Icons.Outlined.EditNote,
                onClick = onWriteResume,
            )
        } else {
            Text("Выбери версию своего резюме", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                resumes
                    .sortedByDescending { it.version }
                    .forEach { resume ->
                        ResumeOptionCard(
                            resume = resume,
                            selected =
                                selected?.id == resume.id && selected?.version == resume.version,
                        ) {
                            selected = resume
                        }
                    }
            }
            if (action != JobAction.Compare) {
                OfferTextField(
                    value = letter,
                    onValueChange = { letter = it },
                    label = "Сопроводительное сообщение",
                    minLines = 3,
                )
            }
            if (action == JobAction.ReviewRejection || action == JobAction.TrackApplication) {
                OfferTextField(
                    value = response,
                    onValueChange = { response = it },
                    label = "Ответ работодателя (если есть)",
                    minLines = 3,
                )
                InfoNote(
                    "Без ответа работодателя причины отказа неизвестны. ИИ проверит несоответствия и предложит гипотезы."
                )
            }
            if (action == JobAction.TrackApplication) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Этап отклика",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Chips(ApplicationStages.map { it to it }, stage) { stage = it }
                }
                OfferTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Заметки и следующий шаг",
                    minLines = 2,
                )
            }
            if (usesAi && selected?.confirmed != true) {
                InfoNote(
                    "Для ИИ открой резюме, проверь факты и сохрани подтверждённую версию.",
                    color = extra.warningContainer,
                    contentColor = extra.onWarningContainer,
                )
            }
            SheetError(message)
        }
    }
}

private fun JobAction.title() =
    when (this) {
        JobAction.Compare -> "Сравнить с требованиями"
        JobAction.Practice -> "Пробный отклик"
        JobAction.ReviewRejection -> "Разбор отказа"
        JobAction.TrackApplication -> "Реальный отклик"
    }

private fun JobAction.subtitle() =
    when (this) {
        JobAction.Compare -> "Проверим совпадения и пробелы по требованиям вакансии"
        JobAction.Practice -> "Симуляция собеседования в чате с ИИ-рекрутером"
        JobAction.ReviewRejection -> "Найдём возможные причины и подскажем, что улучшить"
        JobAction.TrackApplication -> "Личный журнал: сообщения работодателю не отправляются"
    }

private fun JobAction.buttonLabel() =
    when (this) {
        JobAction.TrackApplication -> "Сохранить отклик"
        JobAction.Practice -> "Отправить учебный отклик"
        else -> "Получить разбор"
    }

@Composable
private fun ResumeOptionCard(resume: Resume, selected: Boolean, onSelect: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    OfferCard(
        color = if (selected) colors.primaryContainer.copy(alpha = 0.45f) else extra.cardSurface,
        border =
            BorderStroke(
                if (selected) 1.5.dp else 1.dp,
                if (selected) colors.primary else extra.cardBorder,
            ),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalSpacing = 4.dp,
        onClick = onSelect,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RadioButton(selected = selected, onClick = onSelect)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        resume.title,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Pill(
                        "v${resume.version}",
                        color = extra.neutralContainer,
                        textColor = extra.onNeutralContainer,
                    )
                }
                Pill(
                    text = if (resume.confirmed) "Подтверждено" else "Черновик",
                    color =
                        if (resume.confirmed) extra.successContainer else extra.warningContainer,
                    textColor =
                        if (resume.confirmed) extra.onSuccessContainer
                        else extra.onWarningContainer,
                    icon =
                        if (resume.confirmed) Icons.Outlined.CheckCircle
                        else Icons.Outlined.Schedule,
                )
            }
        }
    }
}
