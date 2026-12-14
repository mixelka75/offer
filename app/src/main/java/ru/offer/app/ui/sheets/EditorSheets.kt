package ru.offer.app.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.offer.app.data.CareerProfile
import ru.offer.app.data.Direction
import ru.offer.app.data.DraftStore
import ru.offer.app.data.Vacancy
import ru.offer.app.ui.components.SecondaryButton
import ru.offer.app.ui.components.directionIcon
import ru.offer.app.ui.theme.OfferTokens

/** "Что тебе подходит": skills, experience and wishes. Nothing here is required. */
@Composable
fun ProfileSheet(
    profile: CareerProfile,
    busy: Boolean,
    message: String?,
    drafts: DraftStore,
    onSave: (profile: CareerProfile, onSaved: () -> Unit) -> Unit,
    onClose: () -> Unit,
) {
    val draftKey = "profile"
    FormSheet(
        "Что тебе подходит",
        listOf(
            Field("name", "Как тебя зовут?", profile.name, multiline = false),
            Field("skills", "Что умеешь — своими словами", profile.skills),
            Field("experience", "Работа, учёба, проекты, помощь другим", profile.experience),
            Field("interests", "Какие задачи нравятся?", profile.interests),
            Field("city", "Город", profile.city, multiline = false),
            Field("schedule", "График и формат работы", profile.schedule, multiline = false),
            Field("salary", "Ожидания по зарплате", profile.salary, multiline = false),
            Field("learning", "Чему и сколько готов учиться?", profile.learning),
        ),
        busy,
        message,
        drafts,
        draftKey,
        onClose,
        note =
            "Профессия и опыт работы необязательны. Достаточно рассказать, что тебе уже доводилось делать.",
    ) { values ->
        val changed =
            profile.copy(
                name = values["name"].orEmpty(),
                skills = values["skills"].orEmpty(),
                experience = values["experience"].orEmpty(),
                interests = values["interests"].orEmpty(),
                city = values["city"].orEmpty(),
                schedule = values["schedule"].orEmpty(),
                salary = values["salary"].orEmpty(),
                learning = values["learning"].orEmpty(),
            )
        onSave(changed) { drafts.clearDraft(draftKey) }
    }
}

/** 2-column Bento grid of catalog directions, or "not sure yet" leading to the profile form. */
@Composable
fun DirectionSheet(
    directions: List<Direction>,
    busy: Boolean,
    onSelect: (Direction) -> Unit,
    onNotSure: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    OfferSheet(
        title = "Выбери направление",
        subtitle = "Можно поменять в любой момент",
        busy = busy,
        onClose = onClose,
        actions = {
            SecondaryButton(
                "Пока не знаю — расскажу о себе",
                Modifier.fillMaxWidth(),
                enabled = !busy,
                icon = Icons.Outlined.AutoAwesome,
                onClick = onNotSure,
            )
        },
    ) {
        directions.chunked(2).forEach { pair ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { direction ->
                    Surface(
                        onClick = { onSelect(direction) },
                        enabled = !busy,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        shape = RoundedCornerShape(20.dp),
                        color = extra.cardSurface,
                        contentColor = colors.onSurface,
                        border = BorderStroke(1.dp, extra.cardBorder),
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                Modifier.size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(extra.mintTile),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    directionIcon(direction.id),
                                    null,
                                    Modifier.size(20.dp),
                                    tint = colors.primary,
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    direction.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    direction.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Answers to the questions the AI asked before suggesting directions. */
@Composable
fun ClarificationsSheet(
    questions: List<String>,
    busy: Boolean,
    message: String?,
    drafts: DraftStore,
    onSubmit: (answers: String, onSaved: () -> Unit) -> Unit,
    onClose: () -> Unit,
) {
    val draftKey = "clarifications"
    FormSheet(
        "Немного уточнений",
        questions.mapIndexed { i, question -> Field("q$i", question) },
        busy,
        message,
        drafts,
        draftKey,
        onClose,
        button = "Подобрать направления",
    ) { values ->
        val answers =
            questions
                .mapIndexed { i, question -> "$question\n${values["q$i"].orEmpty()}" }
                .joinToString("\n\n")
        onSubmit(answers) { drafts.clearDraft(draftKey) }
    }
}

/**
 * A vacancy the user found elsewhere. [seed] is text shared from another app: a link goes to the
 * link field, anything else to the description.
 */
@Composable
fun NewJobSheet(
    seed: String,
    busy: Boolean,
    message: String?,
    drafts: DraftStore,
    onSave: (job: Vacancy, onSaved: () -> Unit) -> Unit,
    onClose: () -> Unit,
) {
    val draftKey = "job"
    val seedIsLink = seed.startsWith("http")
    FormSheet(
        "Твоя вакансия",
        listOf(
            Field("title", "Должность *", multiline = false),
            Field("company", "Компания", multiline = false),
            Field("description", "Описание вакансии *", if (seedIsLink) "" else seed),
            Field("requirements", "Ключевые требования (по одному на строку)"),
            Field("url", "Ссылка hh / Авито", if (seedIsLink) seed else "", multiline = false),
        ),
        busy,
        message,
        drafts,
        draftKey,
        onClose,
        note = "Скопируй текст реальной вакансии. Страница по ссылке автоматически не загружается.",
    ) { values ->
        val job =
            Vacancy(
                title = values["title"].orEmpty(),
                company = values["company"].orEmpty(),
                description = values["description"].orEmpty(),
                requirements =
                    values["requirements"]
                        .orEmpty()
                        .lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() },
                url = values["url"].orEmpty(),
            )
        onSave(job) { drafts.clearDraft(draftKey) }
    }
}

/** API address for test builds. Only http(s) URLs are accepted. */
@Composable
fun ServerAddressSheet(
    current: String,
    busy: Boolean,
    message: String?,
    drafts: DraftStore,
    onSave: (url: String) -> Unit,
    onClose: () -> Unit,
) {
    FormSheet(
        "Адрес тестового сервера",
        listOf(Field("url", "Адрес", current, multiline = false)),
        busy,
        message,
        drafts,
        draftKey = "server",
        onClose,
    ) { values ->
        val url = values["url"].orEmpty()
        if (url.startsWith("http://") || url.startsWith("https://")) onSave(url)
    }
}

@Composable
fun DeleteAccountDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = extra.cardSurface,
        icon = { Icon(Icons.Outlined.DeleteOutline, null, tint = colors.error) },
        title = { Text("Удалить аккаунт?", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Text(
                "Профиль, резюме, тренировки и отклики будут удалены. Это действие нельзя отменить.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
            ) {
                Text("Удалить")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
