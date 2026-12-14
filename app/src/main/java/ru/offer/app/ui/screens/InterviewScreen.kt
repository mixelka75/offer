package ru.offer.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.offer.app.data.Catalog
import ru.offer.app.data.ChatMessage
import ru.offer.app.data.DraftStore
import ru.offer.app.data.Simulation
import ru.offer.app.ui.components.CompanyMark
import ru.offer.app.ui.components.MetricRing
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.theme.OfferTokens

/**
 * Practice interview: flagship full-height messenger with inline capsule composer & ring counter.
 */
@Composable
fun InterviewScreen(
    simulation: Simulation,
    catalog: Catalog,
    completedSteps: List<String>,
    busy: Boolean,
    drafts: DraftStore,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onSendAnswer: (text: String, onSent: () -> Unit) -> Unit,
    onHint: () -> Unit,
    onSelectDirection: (String) -> Unit,
    onToggleStep: (String) -> Unit,
    onRetry: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val scroll = rememberScrollState()
    val answers = simulation.messages.count { it.role == "user" }

    LaunchedEffect(simulation.messages.size, busy) {
        withFrameNanos {}
        scroll.animateScrollTo(scroll.maxValue)
    }

    Column(modifier.fillMaxSize().background(colors.surface)) {
        // Unified compact messenger top bar
        Surface(color = extra.cardSurface, contentColor = colors.onSurface) {
            Column {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = extra.softTile,
                        contentColor = colors.onSurface,
                    ) {
                        Text(
                            "← К откликам",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    CompanyMark(simulation.job.company, size = 34.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            simulation.job.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                Modifier.size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (simulation.finished) colors.outline else colors.primary
                                    )
                            )
                            Text(
                                if (simulation.finished) "Интервью завершено" else "HR · симуляция",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                    MetricRing(
                        progress =
                            if (simulation.finished) 1f else (answers / 7f).coerceIn(0.1f, 0.95f),
                        centerText = if (simulation.finished) "✓" else "$answers/7",
                        size = 40.dp,
                        strokeWidth = 3.5.dp,
                        progressColor = colors.primary,
                        textColor = colors.onSurface,
                    )
                }
                HorizontalDivider(color = extra.cardBorder)
            }
        }

        // Scrollable chat thread
        Column(
            Modifier.weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = CircleShape,
                    color = extra.softTile,
                    contentColor = colors.onSurfaceVariant,
                ) {
                    Text(
                        "Симуляция · сообщения не уходят работодателю",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            simulation.messages.forEach { ChatBubble(it) }

            if (busy && !simulation.finished) {
                TypingBubble()
            }

            if (simulation.finished) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalDivider(Modifier.weight(1f), color = extra.cardBorder)
                    Text(
                        "Итоги интервью",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    HorizontalDivider(Modifier.weight(1f), color = extra.cardBorder)
                }
                simulation.report?.let {
                    ReportContent(it, catalog, completedSteps, onSelectDirection, onToggleStep)
                }
                PrimaryButton(
                    "Попробовать ещё раз",
                    Modifier.fillMaxWidth()
                        .padding(top = 6.dp)
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
                        ),
                    enabled = !busy,
                    icon = Icons.Outlined.Replay,
                    onClick = onRetry,
                )
            }
        }

        if (!simulation.finished) {
            MessengerComposer(simulation, busy, drafts, onSendAnswer, onHint)
        }
    }
}

/** Sleek modern inline messenger composer — frees ~120dp of chat viewport vs stacked forms. */
@Composable
private fun MessengerComposer(
    simulation: Simulation,
    busy: Boolean,
    drafts: DraftStore,
    onSendAnswer: (text: String, onSent: () -> Unit) -> Unit,
    onHint: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val draftKey = "answer-${simulation.id}"
    var answer by
        remember(simulation.id, simulation.messages.size) {
            mutableStateOf(drafts.read(draftKey).orEmpty())
        }
    val canSend = !busy && answer.isNotBlank()

    Column(
        Modifier.fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                )
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Floating coach quick-action chip
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Surface(
                onClick = onHint,
                enabled = !busy,
                shape = CircleShape,
                color = extra.warmTile,
                contentColor = extra.onWarningContainer,
                border = BorderStroke(1.dp, extra.onWarningContainer.copy(alpha = 0.16f)),
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Outlined.Lightbulb, null, Modifier.size(15.dp))
                    Text("Нужна подсказка", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Inline pill input + circular send button
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = extra.cardSurface,
            contentColor = colors.onSurface,
            border = BorderStroke(1.dp, extra.cardBorder),
            shadowElevation = 2.dp,
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = answer,
                    onValueChange = {
                        answer = it
                        drafts.write(draftKey, it)
                    },
                    placeholder = { Text("Ответ HR…", color = colors.onSurfaceVariant) },
                    modifier = Modifier.weight(1f),
                    enabled = !busy,
                    minLines = 1,
                    maxLines = 5,
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            disabledBorderColor = Color.Transparent,
                        ),
                )
                Surface(
                    onClick = {
                        if (!canSend) return@Surface
                        onSendAnswer(answer) {
                            drafts.write(draftKey, null)
                            answer = ""
                        }
                    },
                    enabled = canSend,
                    modifier =
                        Modifier.padding(bottom = 4.dp).size(44.dp).semantics {
                            contentDescription = "Отправить ответ"
                        },
                    shape = CircleShape,
                    color = if (canSend) extra.heroContainer else extra.softTile,
                    contentColor =
                        if (canSend) extra.heroAccent
                        else colors.onSurfaceVariant.copy(alpha = 0.5f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Outlined.Send, null, Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!isUser) {
            Box(
                Modifier.padding(end = 8.dp, bottom = 2.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(extra.mintTile),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.SupportAgent, null, Modifier.size(16.dp), tint = colors.primary)
            }
        }
        Column(
            Modifier.fillMaxWidth(if (isUser) 0.85f else 0.84f),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(
                color = if (isUser) extra.heroContainer else extra.cardSurface,
                contentColor = if (isUser) extra.onHeroContainer else colors.onSurface,
                border = if (isUser) null else BorderStroke(1.dp, extra.cardBorder),
                shape =
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomEnd = if (isUser) 6.dp else 20.dp,
                        bottomStart = if (isUser) 20.dp else 6.dp,
                    ),
            ) {
                Text(
                    message.text,
                    Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(extra.mintTile),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.SupportAgent, null, Modifier.size(16.dp), tint = colors.primary)
        }
        Surface(
            color = extra.cardSurface,
            contentColor = colors.onSurface,
            border = BorderStroke(1.dp, extra.cardBorder),
            shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp),
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(15.dp),
                    strokeWidth = 2.dp,
                    color = colors.primary,
                )
                Text(
                    "HR печатает…",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}
