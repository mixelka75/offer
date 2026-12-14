package ru.offer.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowOutward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.offer.app.data.Catalog
import ru.offer.app.data.Resume
import ru.offer.app.ui.components.Chips
import ru.offer.app.ui.components.FloatingDockBottomPadding
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.Pill
import ru.offer.app.ui.components.SectionTitle
import ru.offer.app.ui.components.directionIcon
import ru.offer.app.ui.theme.OfferTokens

/**
 * "Резюме" tab: studio bento creation hub, document cards, local drafts and skill-tagged examples.
 */
@Composable
fun ResumesScreen(
    catalog: Catalog,
    resumes: List<Resume>,
    drafts: List<Pair<String, Resume>>,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    onNew: () -> Unit,
    onImport: () -> Unit,
    onOpen: (Resume) -> Unit,
    onContinueDraft: (draftKey: String, Resume) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    var direction by rememberSaveable { mutableStateOf("") }
    val latest =
        remember(resumes) {
            resumes
                .groupBy { it.id }
                .values
                .mapNotNull { versions -> versions.maxByOrNull { it.version } }
        }
    val examples =
        remember(catalog.resumes, direction) {
            catalog.resumes.filter { direction.isEmpty() || it.direction == direction }
        }

    LazyColumn(
        modifier.testTag("resumes-list"),
        state = listState,
        contentPadding =
            PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = FloatingDockBottomPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item("header", "header") {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "Резюме",
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onSurface,
                )
                Pill(
                    if (latest.isNotEmpty()) "Своих: ${latest.size}"
                    else "${catalog.resumes.size} примера",
                    color = extra.softTile,
                    textColor = colors.onSurfaceVariant,
                )
            }
        }

        // Asymmetric 2-column Studio Bento for creating / importing resumes
        item("studio-actions", "actions") {
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    onClick = onNew,
                    modifier = Modifier.weight(1.15f).fillMaxHeight(),
                    shape = RoundedCornerShape(26.dp),
                    color = extra.heroContainer,
                    contentColor = extra.onHeroContainer,
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(40.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(extra.heroAccent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.EditNote,
                                    null,
                                    Modifier.size(22.dp),
                                    tint = extra.onHeroAccent,
                                )
                            }
                            Icon(
                                Icons.Outlined.ArrowOutward,
                                null,
                                Modifier.size(18.dp),
                                tint = extra.heroAccent,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Составить резюме", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Пошаговый мастер · без опыта",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.heroMuted,
                            )
                        }
                    }
                }

                Surface(
                    onClick = onImport,
                    modifier = Modifier.weight(0.85f).fillMaxHeight(),
                    shape = RoundedCornerShape(26.dp),
                    color = extra.warmTile,
                    contentColor = colors.onSurface,
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(extra.cardSurface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Outlined.UploadFile,
                                null,
                                Modifier.size(20.dp),
                                tint = colors.tertiary,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Импорт файла", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "PDF, DOCX, TXT · до 5 МБ",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (latest.isNotEmpty()) {
            item("own-heading", "heading") { SectionTitle("Мои резюме", badge = "${latest.size}") }
        }
        items(latest, key = { "own-${it.id}" }, contentType = { "own-resume" }) { resume ->
            OwnResumeCard(resume) { onOpen(resume) }
        }

        if (drafts.isNotEmpty()) {
            item("drafts", "heading") {
                SectionTitle("Черновики на устройстве", badge = "${drafts.size}")
            }
        }
        items(drafts, key = { "draft-${it.first}" }, contentType = { "draft" }) { (key, draft) ->
            DraftResumeCard(draft) { onContinueDraft(key, draft) }
        }

        item("examples", "heading") {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SectionTitle("Как пишут другие", badge = "${examples.size}")
                Text(
                    "Вымышленные примеры для разных профессий и опыта.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        item("directions", "chips") {
            Chips(
                options = listOf("" to "Все") + catalog.directions.map { it.id to it.title },
                selected = direction,
                iconForId = ::directionIcon,
            ) {
                direction = it
            }
        }
        items(examples, key = { "example-${it.id}" }, contentType = { "example-resume" }) {
            ExampleResumeCard(it) { onOpen(it) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OwnResumeCard(resume: Resume, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val accentColor = if (resume.confirmed) colors.primary else colors.tertiary
    val tags =
        remember(resume.skills) {
            resume.skills
                .split(",", ";", "\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() && it.length <= 32 }
                .take(3)
        }

    Surface(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = extra.cardSurface,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, extra.cardBorder),
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(accentColor))
            Column(
                Modifier.weight(1f).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        resume.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Pill("v${resume.version}", color = extra.mintTile, textColor = colors.primary)
                }
                Pill(
                    text =
                        if (resume.confirmed) "Факты подтверждены" else "Черновик · проверь факты",
                    color =
                        if (resume.confirmed) extra.successContainer else extra.warningContainer,
                    textColor =
                        if (resume.confirmed) extra.onSuccessContainer
                        else extra.onWarningContainer,
                    icon =
                        if (resume.confirmed) Icons.Outlined.CheckCircle
                        else Icons.Outlined.Schedule,
                )
                if (tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        tags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = extra.softTile,
                                contentColor = colors.onSurfaceVariant,
                            ) {
                                Text(
                                    tag,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraftResumeCard(draft: Resume, onContinue: () -> Unit) {
    val extra = OfferTokens.colors
    OfferCard(
        color = extra.warningContainer.copy(alpha = 0.65f),
        contentColor = extra.onWarningContainer,
        border = BorderStroke(1.dp, extra.onWarningContainer.copy(alpha = 0.18f)),
        contentPadding = PaddingValues(14.dp),
        verticalSpacing = 6.dp,
        shape = RoundedCornerShape(20.dp),
        onClick = onContinue,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(extra.cardSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Edit,
                    null,
                    Modifier.size(18.dp),
                    tint = extra.onWarningContainer,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    draft.title.ifBlank { "Незавершённое резюме" } + " · продолжить",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    "Локальный черновик · нажми, чтобы продолжить",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.onWarningContainer.copy(alpha = 0.85f),
                )
            }
            Icon(Icons.Outlined.ChevronRight, null, Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExampleResumeCard(resume: Resume, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val tags =
        remember(resume.skills) {
            resume.skills
                .split(",", ";", "\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() && it.length <= 34 }
                .take(3)
        }
    OfferCard(
        onClick = onOpen,
        contentPadding = PaddingValues(16.dp),
        verticalSpacing = 10.dp,
        shape = RoundedCornerShape(22.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(extra.mintTile),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    directionIcon(resume.direction),
                    null,
                    Modifier.size(20.dp),
                    tint = colors.primary,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(resume.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Учебный пример",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary,
                )
            }
            Icon(
                Icons.Outlined.ChevronRight,
                null,
                Modifier.size(20.dp),
                tint = colors.onSurfaceVariant,
            )
        }
        if (tags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = extra.softTile,
                        contentColor = colors.onSurfaceVariant,
                    ) {
                        Text(
                            tag,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        } else if (resume.skills.isNotBlank()) {
            Text(
                resume.skills,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
