package ru.offer.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.offer.app.data.JobAction
import ru.offer.app.data.Report
import ru.offer.app.data.Resume
import ru.offer.app.data.Vacancy
import ru.offer.app.data.isExample
import ru.offer.app.ui.components.CompanyMark
import ru.offer.app.ui.components.DetailTopBar
import ru.offer.app.ui.components.InfoNote
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.Pill
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.components.ReportPreviewCard
import ru.offer.app.ui.components.ResumeDocumentCard
import ru.offer.app.ui.components.ScreenColumn
import ru.offer.app.ui.components.SecondaryButton
import ru.offer.app.ui.components.SectionTitle
import ru.offer.app.ui.components.TonalActionButton
import ru.offer.app.ui.shareResume
import ru.offer.app.ui.theme.OfferTokens

@Composable
fun JobDetailsScreen(
    job: Vacancy,
    reports: List<Report>,
    busy: Boolean,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onAction: (JobAction) -> Unit,
    onSave: (() -> Unit)?,
    onOpenReport: (Report) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val isOwn = !job.educational

    Column(modifier.fillMaxSize()) {
        DetailTopBar(
            backText = "← К работам",
            onBack = onBack,
            trailing = {
                Pill(
                    text =
                        when {
                            onSave != null -> "Работа России"
                            isOwn -> "Моя вакансия"
                            else -> "Учебная вакансия"
                        },
                    color = if (isOwn) extra.warningContainer else extra.infoContainer,
                    textColor = if (isOwn) extra.onWarningContainer else extra.onInfoContainer,
                )
            },
        )
        ScreenColumn(Modifier.weight(1f)) {
            OfferCard(
                color = extra.heroContainer,
                contentColor = extra.onHeroContainer,
                border = null,
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(20.dp),
                verticalSpacing = 14.dp,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CompanyMark(job.company, size = 44.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            job.company.ifBlank { "Своя вакансия" },
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.heroMuted,
                        )
                        Text(
                            job.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = extra.onHeroContainer,
                        )
                    }
                }

                if (job.salary.isNotBlank()) {
                    Text(
                        job.salary.removePrefix("Учебный пример · ").replaceFirstChar {
                            it.uppercase()
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = extra.heroAccent,
                    )
                }

                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(extra.onHeroContainer.copy(alpha = 0.08f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HeroFact("Опыт", job.experience.ifBlank { "Не указан" }, Modifier.weight(0.9f))
                    HeroFact("Формат", job.format.ifBlank { "Не указан" }, Modifier.weight(1.35f))
                    HeroFact("Режим", if (isOwn) "Реальная" else "Практика", Modifier.weight(0.85f))
                }

                PrimaryButton(
                    if (onSave != null) "Сохранить в мои вакансии" else "Пробный отклик и HR",
                    Modifier.fillMaxWidth(),
                    enabled = !busy,
                    icon = if (onSave != null) Icons.Outlined.BookmarkAdd else Icons.Outlined.Forum,
                    containerColor = extra.heroAccent,
                    contentColor = extra.onHeroAccent,
                    onClick = onSave ?: { onAction(JobAction.Practice) },
                )
            }

            if (onSave != null) {
                InfoNote(
                    "Сохрани вакансию, чтобы сравнить её с резюме или пройти пробное собеседование. Работодатель ничего не получит."
                )
            } else {
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        onClick = { onAction(JobAction.Compare) },
                        enabled = !busy,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        shape = RoundedCornerShape(22.dp),
                        color = extra.mintTile,
                        contentColor = colors.onSurface,
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(15.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                Modifier.size(36.dp)
                                    .clip(CircleShape)
                                    .background(extra.cardSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.AutoAwesome,
                                    null,
                                    Modifier.size(18.dp),
                                    tint = colors.primary,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "Чего мне не хватает?",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    "Сравнить с резюме",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { onAction(JobAction.ReviewRejection) },
                        enabled = !busy,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        shape = RoundedCornerShape(22.dp),
                        color = extra.warmTile,
                        contentColor = colors.onSurface,
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(15.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                Modifier.size(36.dp)
                                    .clip(CircleShape)
                                    .background(extra.cardSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.ReportProblem,
                                    null,
                                    Modifier.size(18.dp),
                                    tint = colors.tertiary,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Разобрать отказ", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Возможные причины",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                if (isOwn) {
                    SecondaryButton(
                        "Сохранить реальный отклик",
                        Modifier.fillMaxWidth(),
                        enabled = !busy,
                        icon = Icons.Outlined.BookmarkAdd,
                        onClick = { onAction(JobAction.TrackApplication) },
                    )
                }
            }

            if (job.description.isNotBlank()) {
                Column(
                    Modifier.padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "О вакансии",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                    Text(
                        job.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            if (job.requirements.isNotEmpty()) {
                OfferCard(verticalSpacing = 12.dp) {
                    Text("Что понадобится", style = MaterialTheme.typography.titleMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        job.requirements.forEach { requirement ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    Modifier.padding(top = 3.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(extra.mintTile),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        null,
                                        Modifier.size(12.dp),
                                        tint = colors.primary,
                                    )
                                }
                                Text(
                                    requirement,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }

            if (job.url.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extra.softTile,
                    contentColor = colors.primary,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.Link, null, Modifier.size(17.dp))
                        Text(
                            job.url,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (reports.isNotEmpty()) {
                SectionTitle("Сохранённые разборы", badge = "${reports.size}")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    reports.reversed().forEach { report ->
                        ReportPreviewCard(report, title = reportTitle(report.kind)) {
                            onOpenReport(report)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroFact(label: String, value: String, modifier: Modifier = Modifier) {
    val extra = OfferTokens.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = extra.heroMuted)
        Text(
            value,
            style = MaterialTheme.typography.labelLarge,
            color = extra.onHeroContainer,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ResumeDetailsScreen(
    resume: Resume,
    versions: List<Resume>,
    busy: Boolean,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onReview: () -> Unit,
    onOpenVersion: (Int) -> Unit,
    onWriteOwn: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors

    Column(modifier.fillMaxSize()) {
        DetailTopBar(
            backText = "← К резюме",
            onBack = onBack,
            trailing = {
                if (resume.isExample) {
                    Pill(
                        "Учебный пример",
                        color = extra.infoContainer,
                        textColor = extra.onInfoContainer,
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = { shareResume(context, resume, asPdf = true) },
                            shape = CircleShape,
                            color = extra.cardSurface,
                            contentColor = colors.onSurface,
                            border = BorderStroke(1.dp, extra.cardBorder),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.PictureAsPdf,
                                    null,
                                    Modifier.size(15.dp),
                                    tint = colors.primary,
                                )
                                Text("PDF", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Surface(
                            onClick = { shareResume(context, resume, asPdf = false) },
                            shape = CircleShape,
                            color = extra.cardSurface,
                            contentColor = colors.onSurface,
                            border = BorderStroke(1.dp, extra.cardBorder),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.Share,
                                    null,
                                    Modifier.size(15.dp),
                                    tint = colors.primary,
                                )
                                Text("Текст", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            },
        )
        ScreenColumn(Modifier.weight(1f)) {
            if (!resume.isExample && versions.size > 1) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    versions
                        .sortedByDescending { it.version }
                        .forEach { version ->
                            val isCurrent = version.version == resume.version
                            Surface(
                                onClick = { onOpenVersion(version.version) },
                                shape = CircleShape,
                                color = if (isCurrent) extra.heroContainer else extra.cardSurface,
                                contentColor =
                                    if (isCurrent) extra.onHeroContainer else colors.onSurface,
                                border =
                                    if (isCurrent) null else BorderStroke(1.dp, extra.cardBorder),
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text(
                                        "Версия ${version.version}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight =
                                            if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    )
                                    if (version.confirmed) {
                                        Icon(
                                            Icons.Outlined.CheckCircle,
                                            null,
                                            Modifier.size(14.dp),
                                            tint =
                                                if (isCurrent) extra.heroAccent else colors.primary,
                                        )
                                    }
                                }
                            }
                        }
                }
            }

            if (resume.isExample) {
                InfoNote(
                    "Это пример резюме вымышленного кандидата. В своём резюме опиши собственный опыт.",
                    color = extra.infoContainer,
                    contentColor = extra.onInfoContainer,
                )
            } else {
                InfoNote(
                    text =
                        if (resume.confirmed)
                            "Факты подтверждены. Эту версию можно использовать для разбора с ИИ и тренировки с HR."
                        else
                            "Чтобы начать разбор или тренировку, открой редактор и подтверди факты.",
                    icon =
                        if (resume.confirmed) Icons.Outlined.CheckCircle
                        else Icons.Outlined.Schedule,
                    color =
                        if (resume.confirmed) extra.successContainer else extra.warningContainer,
                    contentColor =
                        if (resume.confirmed) extra.onSuccessContainer else extra.onWarningContainer,
                )
            }

            ResumeDocumentCard(resume)

            if (resume.isExample) {
                PrimaryButton(
                    "Составить своё резюме",
                    Modifier.fillMaxWidth(),
                    icon = Icons.Outlined.EditNote,
                    onClick = onWriteOwn,
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TonalActionButton(
                        "Новая версия",
                        Modifier.weight(1f),
                        icon = Icons.Outlined.Edit,
                        onClick = onEdit,
                    )
                    PrimaryButton(
                        "Разбор ИИ",
                        Modifier.weight(1.15f),
                        enabled = !busy,
                        icon = Icons.Outlined.AutoAwesome,
                        onClick = onReview,
                    )
                }
            }
        }
    }
}
