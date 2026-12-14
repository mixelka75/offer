package ru.offer.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.offer.app.data.RealApplication
import ru.offer.app.data.Simulation
import ru.offer.app.data.Vacancy
import ru.offer.app.ui.components.CompanyMark
import ru.offer.app.ui.components.EmptyState
import ru.offer.app.ui.components.MetricRing
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.Pill
import ru.offer.app.ui.components.ScreenColumn
import ru.offer.app.ui.components.SecondaryButton
import ru.offer.app.ui.components.TonalActionButton
import ru.offer.app.ui.theme.OfferTokens

private val pipelineSteps =
    listOf("Сохранено", "Отклик", "Тестовое", "Собеседование", "Предложение")

/** "Отклики" tab: chat-style interview previews and visual funnel tracker for real applications. */
@Composable
fun ApplicationsScreen(
    simulations: List<Simulation>,
    applications: List<RealApplication>,
    jobs: List<Vacancy>,
    busy: Boolean,
    modifier: Modifier = Modifier,
    onOpenSimulation: (Simulation) -> Unit,
    onFindJob: () -> Unit,
    onEditApplication: (RealApplication) -> Unit,
    onReviewRejection: (RealApplication) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    var showReal by rememberSaveable { mutableStateOf(false) }

    ScreenColumn(modifier) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Отклики", style = MaterialTheme.typography.displaySmall, color = colors.onSurface)
            Pill(
                "${simulations.size + applications.size} всего",
                color = extra.softTile,
                textColor = colors.onSurfaceVariant,
            )
        }

        PracticeOrRealSwitch(
            showReal = showReal,
            practiceCount = simulations.size,
            realCount = applications.size,
            onSelect = { showReal = it },
        )

        if (!showReal) {
            if (simulations.isEmpty()) {
                EmptyState(
                    "Первый отклик без риска",
                    "Выбери работу и своё резюме. HR проведёт учебное собеседование в чате.",
                    "Выбрать работу",
                    icon = Icons.Outlined.Forum,
                    onAction = onFindJob,
                )
            } else {
                simulations.reversed().forEach { SimulationChatCard(it) { onOpenSimulation(it) } }
            }
        } else {
            if (applications.isEmpty()) {
                EmptyState(
                    "Журнал реальных откликов",
                    "Добавь настоящую вакансию в «Работы» и отмечай этапы. Автоматической отправки работодателю нет.",
                    "Перейти к работам",
                    icon = Icons.Outlined.WorkOutline,
                    onAction = onFindJob,
                )
            } else {
                applications.reversed().forEach { application ->
                    val job = jobs.find { it.id == application.jobId }
                    ApplicationFunnelCard(
                        application = application,
                        jobTitle = job?.title ?: "Вакансия",
                        company = job?.company.orEmpty(),
                        busy = busy,
                        onEdit = { onEditApplication(application) },
                        onReviewRejection = { onReviewRejection(application) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeOrRealSwitch(
    showReal: Boolean,
    practiceCount: Int,
    realCount: Int,
    onSelect: (Boolean) -> Unit,
) {
    val extra = OfferTokens.colors
    Surface(modifier = Modifier.fillMaxWidth(), shape = CircleShape, color = extra.softTile) {
        Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SegmentTab(
                label = "Учебные",
                count = practiceCount,
                selected = !showReal,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(false) },
            )
            SegmentTab(
                label = "Реальные",
                count = realCount,
                selected = showReal,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(true) },
            )
        }
    }
}

@Composable
private fun SegmentTab(
    label: String,
    count: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Surface(
        modifier = modifier.clip(CircleShape).clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) extra.heroContainer else Color.Transparent,
        contentColor = if (selected) extra.onHeroContainer else colors.onSurfaceVariant,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
            if (count > 0) {
                Box(
                    Modifier.padding(start = 6.dp)
                        .clip(CircleShape)
                        .background(if (selected) extra.heroAccent else colors.surfaceContainerHigh)
                        .padding(horizontal = 7.dp, vertical = 1.dp)
                ) {
                    Text(
                        "$count",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) extra.onHeroAccent else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Chat-preview interview card with circular progress ring and last message excerpt. */
@Composable
private fun SimulationChatCard(simulation: Simulation, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val answers = simulation.messages.count { it.role == "user" }
    val lastMessage = simulation.messages.lastOrNull()

    OfferCard(
        onClick = onOpen,
        contentPadding = PaddingValues(16.dp),
        verticalSpacing = 12.dp,
        shape = RoundedCornerShape(24.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CompanyMark(simulation.job.company, size = 44.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    simulation.job.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    simulation.job.company,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            MetricRing(
                progress = if (simulation.finished) 1f else (answers / 7f).coerceIn(0.1f, 0.95f),
                centerText = if (simulation.finished) "✓" else "$answers/7",
                size = 48.dp,
                strokeWidth = 4.5.dp,
                progressColor = if (simulation.finished) colors.primary else extra.onInfoContainer,
                textColor = colors.onSurface,
            )
        }

        if (lastMessage != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = extra.softTile,
                contentColor = colors.onSurface,
            ) {
                Column(
                    Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        if (lastMessage.role == "user") "Твой последний ответ"
                        else "Последний вопрос HR",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                    )
                    Text(
                        lastMessage.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill(
                    text = if (simulation.finished) "Есть разбор" else "Продолжить беседу",
                    color =
                        if (simulation.finished) extra.successContainer else extra.infoContainer,
                    textColor =
                        if (simulation.finished) extra.onSuccessContainer
                        else extra.onInfoContainer,
                    icon =
                        if (simulation.finished) Icons.Outlined.CheckCircle
                        else Icons.Outlined.Forum,
                )
                if (simulation.previousId.isNotBlank()) {
                    Pill(
                        "Повтор",
                        color = extra.warningContainer,
                        textColor = extra.onWarningContainer,
                        icon = Icons.Outlined.Replay,
                    )
                }
            }
            Text(
                "v${simulation.resume.version}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun stageColors(stage: String): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    return when (stage) {
        "Предложение" -> extra.successContainer to extra.onSuccessContainer
        "Собеседование" -> extra.mintTile to colors.primary
        "Тестовое" -> extra.infoContainer to extra.onInfoContainer
        "Отклик" -> extra.infoContainer to extra.onInfoContainer
        "Отказ" -> colors.errorContainer to colors.onErrorContainer
        else -> extra.neutralContainer to extra.onNeutralContainer
    }
}

/** Real application card featuring a 5-step visual pipeline funnel bar. */
@Composable
private fun ApplicationFunnelCard(
    application: RealApplication,
    jobTitle: String,
    company: String,
    busy: Boolean,
    onEdit: () -> Unit,
    onReviewRejection: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val (stageBg, stageFg) = stageColors(application.stage)
    val isRejected = application.stage == "Отказ"
    val stageIndex = pipelineSteps.indexOf(application.stage).coerceAtLeast(0)

    OfferCard(
        contentPadding = PaddingValues(18.dp),
        verticalSpacing = 12.dp,
        shape = RoundedCornerShape(24.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(jobTitle, style = MaterialTheme.typography.titleLarge)
                if (company.isNotBlank()) {
                    Text(
                        company,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Pill(application.stage, color = stageBg, textColor = stageFg)
        }

        // Visual 5-step funnel stepper
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            pipelineSteps.forEachIndexed { idx, _ ->
                val active = !isRejected && idx <= stageIndex
                Box(
                    Modifier.weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isRejected && idx <= 1 -> colors.error.copy(alpha = 0.75f)
                                active -> colors.primary
                                else -> colors.surfaceContainerHighest
                            }
                        )
                )
            }
        }

        if (application.note.isNotBlank()) {
            Text(application.note, style = MaterialTheme.typography.bodyMedium)
        }

        if (application.response.isNotBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = extra.softTile,
                contentColor = colors.onSurface,
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "Ответ работодателя",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        application.response,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton(
                "Этап и ответ",
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Edit,
                onClick = onEdit,
            )
            TonalActionButton(
                "Разбор отказа",
                modifier = Modifier.weight(1f),
                enabled = !busy,
                icon = Icons.Outlined.AutoAwesome,
                onClick = onReviewRejection,
            )
        }
    }
}
