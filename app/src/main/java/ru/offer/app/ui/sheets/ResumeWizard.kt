package ru.offer.app.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.serialization.encodeToString
import ru.offer.app.data.DraftStore
import ru.offer.app.data.Resume
import ru.offer.app.data.WireJson
import ru.offer.app.ui.components.InfoNote
import ru.offer.app.ui.components.OfferTextField
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.components.ResumeDocumentCard
import ru.offer.app.ui.components.SecondaryButton
import ru.offer.app.ui.theme.OfferTokens

private val stepTitles =
    listOf("Начнём с основ", "Что ты умеешь", "Опыт и обучение", "Проверь результат")

private val stepShortNames = listOf("Основы", "Навыки", "Опыт", "Итог")

/**
 * Step-by-step resume editor with a connected circular stepper and editorial CV preview on step 4.
 * Progress is kept as a draft on the device; saving creates a new version on the server.
 */
@Composable
fun ResumeWizard(
    initial: Resume,
    savedResumes: List<Resume>,
    busy: Boolean,
    message: String?,
    drafts: DraftStore,
    draftKey: String? = null,
    onSave: (resume: Resume, onSaved: () -> Unit) -> Unit,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val key = draftKey ?: "${DraftStore.RESUME_PREFIX}${initial.id}-${initial.version}"
    var resume by
        remember(key) {
            mutableStateOf(
                runCatching { WireJson.decodeFromString<Resume>(drafts.read(key).orEmpty()) }
                    .getOrDefault(initial)
            )
        }
    var step by rememberSaveable(key) { mutableIntStateOf(0) }
    val latest = savedResumes.filter { it.id == resume.id }.maxByOrNull { it.version }
    val newerOnServer = latest != null && latest.version > resume.version

    fun update(changed: Resume) {
        resume = changed
        drafts.write(key, WireJson.encodeToString(changed))
    }

    LaunchedEffect(key) { drafts.write(key, WireJson.encodeToString(resume)) }

    OfferSheet(
        title = "Мастер резюме",
        subtitle = "Шаг ${step + 1} из ${stepTitles.size} · ${stepShortNames[step]}",
        busy = busy,
        onClose = onClose,
        scrollKey = step,
        actions = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (step > 0) {
                    SecondaryButton("Назад", onClick = { step-- })
                }
                if (step < stepTitles.lastIndex) {
                    PrimaryButton(
                        text = "Дальше",
                        modifier = Modifier.weight(1f),
                        enabled = step != 0 || resume.title.isNotBlank(),
                        icon = Icons.AutoMirrored.Outlined.ArrowForward,
                        onClick = { step++ },
                    )
                } else {
                    PrimaryButton(
                        text = "Сохранить версию",
                        modifier = Modifier.weight(1f),
                        enabled = !busy && !newerOnServer && resume.title.isNotBlank(),
                        icon = Icons.Outlined.Check,
                        onClick = {
                            onSave(resume) {
                                drafts.clearDraft(key)
                                onClose()
                            }
                        },
                    )
                }
            }
        },
    ) {
        ConnectedStepper(current = step)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stepTitles[step],
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface,
            )
            Text(
                "Можно начать без профессии и опыта. Черновик сохраняется на устройстве.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        when (step) {
            0 -> {
                WizardField("Название резюме *", resume.title, singleLine = true) {
                    update(resume.copy(title = it))
                }
                WizardField("Имя", resume.name, singleLine = true) {
                    update(resume.copy(name = it))
                }
                WizardField("Направление (необязательно)", resume.direction, singleLine = true) {
                    update(resume.copy(direction = it))
                }
                WizardField("Контакты для работодателя", resume.contacts, singleLine = true) {
                    update(resume.copy(contacts = it))
                }
            }
            1 -> {
                WizardField("О себе и интересных задачах", resume.summary) {
                    update(resume.copy(summary = it))
                }
                WizardField("Навыки — своими словами", resume.skills) {
                    update(resume.copy(skills = it))
                }
                InfoNote(
                    "Навыки бывают не только профессиональными: объяснять, договариваться, организовывать, чинить."
                )
            }
            2 -> {
                WizardField("Опыт, проекты, помощь другим", resume.experience) {
                    update(resume.copy(experience = it))
                }
                WizardField("Образование и курсы", resume.education) {
                    update(resume.copy(education = it))
                }
                InfoNote(
                    "Если опыта работы нет, можно описать учебную задачу или волонтёрство. Не добавляй выдуманные достижения."
                )
            }
            else -> {
                ResumeDocumentCard(resume)
                ConfirmationCard(
                    confirmed = resume.confirmed,
                    onToggle = { update(resume.copy(confirmed = !resume.confirmed)) },
                )
            }
        }
        if (newerOnServer) {
            InfoNote(
                "На сервере уже есть версия ${latest!!.version}. Твой черновик сохранён. Сверь изменения перед созданием новой версии.",
                color = extra.warningContainer,
                contentColor = extra.onWarningContainer,
            )
            ResumeDocumentCard(latest)
            SecondaryButton(
                "Использовать мой черновик для новой версии",
                Modifier.fillMaxWidth(),
                onClick = { update(resume.copy(version = latest.version)) },
            )
        }
        SheetError(message)
    }
}

@Composable
private fun ConnectedStepper(current: Int) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            stepShortNames.forEachIndexed { index, _ ->
                val done = index < current
                val active = index == current
                Box(
                    Modifier.size(28.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                active -> extra.heroContainer
                                done -> colors.primary
                                else -> extra.softTile
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (done) {
                        Icon(
                            Icons.Outlined.Check,
                            null,
                            Modifier.size(15.dp),
                            tint = colors.onPrimary,
                        )
                    } else {
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) extra.heroAccent else colors.onSurfaceVariant,
                        )
                    }
                }
                if (index < stepShortNames.lastIndex) {
                    Box(
                        Modifier.weight(1f)
                            .padding(horizontal = 4.dp)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(
                                if (index < current) colors.primary
                                else colors.surfaceContainerHighest
                            )
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            stepShortNames.forEachIndexed { index, label ->
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (index == current) FontWeight.Bold else FontWeight.Medium,
                    color = if (index == current) colors.primary else colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ConfirmationCard(confirmed: Boolean, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Surface(
        modifier =
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onToggle),
        shape = RoundedCornerShape(20.dp),
        color = if (confirmed) extra.successContainer else extra.cardSurface,
        contentColor = if (confirmed) extra.onSuccessContainer else colors.onSurface,
        border =
            BorderStroke(
                if (confirmed) 1.5.dp else 1.dp,
                if (confirmed) extra.onSuccessContainer.copy(alpha = 0.4f) else extra.cardBorder,
            ),
    ) {
        Row(
            Modifier.padding(PaddingValues(14.dp)),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.padding(top = 2.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (confirmed) colors.primary else Color.Transparent)
                    .border(1.5.dp, if (confirmed) colors.primary else colors.outline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (confirmed) {
                    Icon(Icons.Outlined.Check, null, Modifier.size(15.dp), tint = colors.onPrimary)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Проверил факты: это мой опыт", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Без подтверждения можно сохранить черновик. Для разбора ИИ и тренировки нужно подтвердить факты.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WizardField(
    label: String,
    value: String,
    singleLine: Boolean = false,
    onChange: (String) -> Unit,
) {
    OfferTextField(
        value = value,
        onValueChange = onChange,
        label = label,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        maxLines = if (singleLine) 1 else 8,
    )
}
