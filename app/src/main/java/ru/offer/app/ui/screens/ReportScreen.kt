package ru.offer.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.offer.app.data.Catalog
import ru.offer.app.data.ChatMessage
import ru.offer.app.data.Finding
import ru.offer.app.data.Recommendation
import ru.offer.app.data.Report
import ru.offer.app.data.WireJson
import ru.offer.app.ui.components.DetailTopBar
import ru.offer.app.ui.components.InfoNote
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.Pill
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.components.ScreenColumn
import ru.offer.app.ui.components.SectionTitle
import ru.offer.app.ui.components.StepCheckbox
import ru.offer.app.ui.components.TonalActionButton
import ru.offer.app.ui.components.directionIcon
import ru.offer.app.ui.components.reportIcon
import ru.offer.app.ui.theme.OfferTokens

@Composable
fun ReportScreen(
    report: Report,
    catalog: Catalog,
    completedSteps: List<String>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onSelectDirection: (String) -> Unit,
    onToggleStep: (String) -> Unit,
    onAnswerQuestions: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Column(modifier.fillMaxSize()) {
        DetailTopBar(
            backText = "← Назад",
            onBack = onBack,
            trailing = {
                Pill(
                    reportTitle(report.kind),
                    color = extra.mintTile,
                    textColor = colors.primary,
                    icon = reportIcon(report.kind),
                )
            },
        )
        ScreenColumn(Modifier.weight(1f)) {
            ReportContent(report, catalog, completedSteps, onSelectDirection, onToggleStep)
            if (report.questions.isNotEmpty()) {
                PrimaryButton(
                    "Ответить на вопросы",
                    Modifier.fillMaxWidth(),
                    icon = Icons.Outlined.QuestionAnswer,
                    onClick = onAnswerQuestions,
                )
            }
        }
    }
}

@Composable
fun ReportContent(
    report: Report,
    catalog: Catalog,
    completedSteps: List<String>,
    onSelectDirection: (String) -> Unit,
    onToggleStep: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val hasOutcome = report.outcome.isNotBlank()
    val invited = report.outcome == "invitation"

    OfferCard(
        color =
            when {
                hasOutcome && !invited -> extra.warmTile
                else -> extra.heroContainer
            },
        contentColor =
            when {
                hasOutcome && !invited -> extra.onWarningContainer
                else -> extra.onHeroContainer
            },
        border = null,
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(20.dp),
        verticalSpacing = 12.dp,
    ) {
        val darkHero = !(hasOutcome && !invited)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (darkHero) extra.heroAccent else extra.cardSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (hasOutcome && invited) Icons.Outlined.CheckCircle
                    else reportIcon(report.kind),
                    null,
                    Modifier.size(21.dp),
                    tint = if (darkHero) extra.onHeroAccent else extra.onWarningContainer,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    when {
                        hasOutcome && invited -> "Учебное приглашение"
                        hasOutcome -> "Учебный отказ"
                        else -> "Твой разбор ИИ"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (darkHero) extra.heroAccent else extra.onWarningContainer,
                )
                Text(reportTitle(report.kind), style = MaterialTheme.typography.headlineSmall)
            }
        }

        if (report.summary.isNotBlank()) {
            Text(
                report.summary,
                style = MaterialTheme.typography.bodyMedium,
                color =
                    if (darkHero) extra.heroMuted else extra.onWarningContainer.copy(alpha = 0.85f),
            )
        }

        val stats =
            listOf(
                    "Направлений" to report.recommendations.size,
                    "Наблюдений" to report.findings.size,
                    "Шагов" to report.steps.size,
                )
                .filter { it.second > 0 }

        if (stats.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (darkHero) extra.onHeroContainer.copy(alpha = 0.08f)
                        else extra.cardSurface.copy(alpha = 0.65f)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                stats.forEach { (label, count) ->
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("$count", style = MaterialTheme.typography.titleMedium)
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            color =
                                if (darkHero) extra.heroMuted
                                else extra.onWarningContainer.copy(alpha = 0.75f),
                        )
                    }
                }
            }
        }
    }

    if (report.kind == "hint" && report.message.isNotBlank()) {
        InfoNote(
            text = report.message,
            icon = Icons.Outlined.Lightbulb,
            color = extra.warmTile,
            contentColor = extra.onWarningContainer,
        )
    }

    if (report.questions.isNotEmpty()) {
        OfferCard(verticalSpacing = 12.dp) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Outlined.TipsAndUpdates,
                    null,
                    Modifier.size(20.dp),
                    tint = colors.primary,
                )
                Text("Уточняющие вопросы", style = MaterialTheme.typography.titleMedium)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                report.questions.forEachIndexed { index, question ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            Modifier.size(24.dp).clip(CircleShape).background(extra.mintTile),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                            )
                        }
                        Text(
                            question,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    if (report.recommendations.isNotEmpty()) {
        SectionTitle("Рекомендуемые направления", badge = "${report.recommendations.size}")
        report.recommendations.forEach { recommendation ->
            val directionTitle =
                catalog.directions.find { it.id == recommendation.direction }?.title
                    ?: recommendation.direction
            RecommendationCard(recommendation, directionTitle) {
                onSelectDirection(recommendation.direction)
            }
        }
    }

    if (report.findings.isNotEmpty()) {
        SectionTitle("Ключевые наблюдения", badge = "${report.findings.size}")
        report.findings.forEach { FindingCard(it, report.sourceTexts) }
    }

    if (report.steps.isNotEmpty()) {
        val doneCount = report.steps.count { it in completedSteps }
        SectionTitle("Что сделать дальше", badge = "$doneCount / ${report.steps.size}")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            report.steps.forEach { step ->
                StepCheckbox(step, done = step in completedSteps) { onToggleStep(step) }
            }
        }
    }
}

@Composable
private fun RecommendationCard(
    recommendation: Recommendation,
    directionTitle: String,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val readyNow = recommendation.readiness == "now"

    OfferCard(
        contentPadding = PaddingValues(18.dp),
        verticalSpacing = 12.dp,
        border =
            BorderStroke(
                if (readyNow) 1.5.dp else 1.dp,
                if (readyNow) colors.primary.copy(alpha = 0.35f) else extra.cardBorder,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (readyNow) extra.mintTile else extra.warmTile),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    directionIcon(recommendation.direction),
                    null,
                    Modifier.size(21.dp),
                    tint = if (readyNow) colors.primary else colors.tertiary,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(directionTitle, style = MaterialTheme.typography.titleLarge)
                Pill(
                    text = if (readyNow) "Можно пробовать сейчас" else "Нужна подготовка",
                    color = if (readyNow) extra.successContainer else extra.warningContainer,
                    textColor = if (readyNow) extra.onSuccessContainer else extra.onWarningContainer,
                )
            }
        }

        if (recommendation.reason.isNotBlank()) {
            Text(recommendation.reason, style = MaterialTheme.typography.bodyMedium)
        }
        if (recommendation.tasks.isNotBlank() || recommendation.gaps.isNotBlank()) {
            HorizontalDivider(color = extra.cardBorder)
        }
        if (recommendation.tasks.isNotBlank()) {
            LabeledBlock("Типовые задачи", recommendation.tasks)
        }
        if (recommendation.gaps.isNotBlank()) {
            LabeledBlock("Что освоить", recommendation.gaps)
        }

        if (readyNow) {
            PrimaryButton(
                "Выбрать направление",
                Modifier.fillMaxWidth(),
                icon = Icons.AutoMirrored.Outlined.ArrowForward,
                onClick = onSelect,
            )
        } else {
            TonalActionButton(
                "Выбрать направление",
                Modifier.fillMaxWidth(),
                icon = Icons.AutoMirrored.Outlined.ArrowForward,
                onClick = onSelect,
            )
        }
    }
}

@Composable
private fun LabeledBlock(label: String, text: String) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.primary)
        Text(text, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun findingColors(kind: String): Pair<Color, Color> {
    val extra = OfferTokens.colors
    return when (kind) {
        "evidence",
        "resolved" -> extra.successContainer to extra.onSuccessContainer
        "weak_description",
        "remaining" -> extra.warningContainer to extra.onWarningContainer
        else -> extra.infoContainer to extra.onInfoContainer
    }
}

@Composable
private fun FindingCard(finding: Finding, sourceTexts: Map<String, String>) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val (pillBg, pillFg) = findingColors(finding.kind)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = extra.cardSurface,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, extra.cardBorder),
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(pillFg.copy(alpha = 0.7f)))
            Column(
                Modifier.weight(1f).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Pill(findingLabel(finding.kind), color = pillBg, textColor = pillFg)
                Text(finding.title, style = MaterialTheme.typography.titleMedium)
                if (finding.detail.isNotBlank()) {
                    Text(finding.detail, style = MaterialTheme.typography.bodyMedium)
                }
                if (finding.sources.isNotEmpty()) {
                    val sources =
                        finding.sources.joinToString("\n") { ref ->
                            val quote = sourceQuote(ref, sourceTexts[ref])?.let { ": $it" }
                            sourceLabel(ref) + quote.orEmpty()
                        }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = extra.softTile,
                        contentColor = colors.onSurfaceVariant,
                    ) {
                        Column(
                            Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text("Основание", style = MaterialTheme.typography.labelSmall)
                            Text(sources, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

fun reportTitle(kind: String) =
    when (kind) {
        "discovery" -> "Подходящие направления"
        "compare" -> "Сравнение с вакансией"
        "resume" -> "Разбор резюме"
        "rejection" -> "Разбор отказа"
        "hint" -> "Подсказка тренера"
        else -> "Разбор тренировки"
    }

private fun findingLabel(kind: String) =
    when (kind) {
        "evidence" -> "Есть подтверждение"
        "weak_description" -> "Нужно раскрыть опыт"
        "unknown" -> "Не хватает сведений"
        "gap" -> "Потребуется подготовка"
        "hypothesis" -> "Возможная причина"
        "resolved" -> "Стало лучше"
        "remaining" -> "Ещё стоит улучшить"
        else -> "Наблюдение"
    }

/** Chat evidence may be a serialized message. Other sources contain plain text. */
internal fun sourceQuote(ref: String, raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val quote =
        if (ref.startsWith("messages.") && raw.trimStart().startsWith("{")) {
            runCatching { WireJson.decodeFromString<ChatMessage>(raw).text }
                .getOrNull()
                ?.takeIf { it.isNotBlank() } ?: raw
        } else raw
    return quote.take(300)
}

/** Human-readable name of a finding source such as `job.requirements.2` or `resume.skills`. */
private fun sourceLabel(source: String): String {
    fun number() = (source.substringAfterLast('.').toIntOrNull() ?: 0) + 1
    return when {
        source.startsWith("job.requirements.") -> "требование №${number()}"
        source.startsWith("messages.") -> "сообщение №${number()}"
        source == "previousReport" -> "предыдущая попытка"
        source == "employerResponse" -> "ответ работодателя"
        source == "coverLetter" -> "сопроводительное сообщение"
        source == "answer" -> "текущий ответ"
        source.startsWith("resume.") -> "резюме: " + fieldLabel(source.substringAfter('.'))
        source.startsWith("profile.") -> "профиль: " + fieldLabel(source.substringAfter('.'))
        source == "clarifications" -> "твои уточнения"
        else -> "описание вакансии"
    }
}

private val fieldLabels =
    mapOf(
        "skills" to "навыки",
        "experience" to "опыт",
        "summary" to "о себе",
        "education" to "образование",
        "direction" to "направление",
        "interests" to "интересы",
        "city" to "город",
        "schedule" to "график",
        "salary" to "зарплата",
        "learning" to "готовность учиться",
        "title" to "название",
    )

private fun fieldLabel(field: String) = fieldLabels[field] ?: field
