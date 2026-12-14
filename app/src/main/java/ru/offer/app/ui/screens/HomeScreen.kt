package ru.offer.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ArrowOutward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.offer.app.data.Auth
import ru.offer.app.data.CareerProfile
import ru.offer.app.data.CareerState
import ru.offer.app.data.Catalog
import ru.offer.app.data.Report
import ru.offer.app.data.latestResumes
import ru.offer.app.ui.Tab
import ru.offer.app.ui.components.MetricRing
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.Pill
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.components.ReportPreviewCard
import ru.offer.app.ui.components.ScreenColumn
import ru.offer.app.ui.components.SectionTitle
import ru.offer.app.ui.components.StepCheckbox
import ru.offer.app.ui.components.directionIcon
import ru.offer.app.ui.theme.OfferTokens

/**
 * "Мой путь" tab: editorial bento studio with custom Canvas readiness visuals, asymmetric start
 * tiles, 3-up journey strip, action checklist and saved AI insights.
 */
@Composable
fun HomeScreen(
    state: CareerState,
    catalog: Catalog,
    auth: Auth?,
    busy: Boolean,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit,
    onOpenProfile: () -> Unit,
    onEditProfile: () -> Unit,
    onChooseDirection: () -> Unit,
    onDiscoverDirections: () -> Unit,
    onOpenTab: (Tab) -> Unit,
    onOpenReport: (Report) -> Unit,
    onToggleStep: (String) -> Unit,
) {
    val profile = state.profile
    val hasProfile = profile.skills.isNotBlank() || profile.experience.isNotBlank()
    val resumeCount = state.latestResumes().size
    val simulationCount = state.simulations.size
    val totalJobs = catalog.jobs.size + state.jobs.size

    ScreenColumn(modifier) {
        HomeMasthead(auth = auth, busy = busy, onRefresh = onRefresh, onOpenProfile = onOpenProfile)

        if (!hasProfile) {
            GuestEditorialStage(
                directionCount = catalog.directions.size,
                totalJobs = totalJobs,
                exampleResumesCount = catalog.resumes.size,
                onEditProfile = onEditProfile,
                onChooseDirection = onChooseDirection,
                onOpenJobs = { onOpenTab(Tab.Jobs) },
            )
        } else {
            val directionTitle =
                catalog.directions.find { it.id == profile.direction }?.title
                    ?: profile.direction.ifBlank { "Выбираю" }
            ActiveBentoStage(
                profile = profile,
                directionTitle = directionTitle,
                resumeCount = resumeCount,
                simulationCount = simulationCount,
                busy = busy,
                onDiscoverDirections = onDiscoverDirections,
                onEditProfile = onEditProfile,
                onChooseDirection = onChooseDirection,
            )
        }

        state.reports
            .lastOrNull { it.kind == "discovery" }
            ?.let { discovery -> DiscoveryHighlightBanner(discovery) { onOpenReport(discovery) } }

        SectionTitle("Маршрут")
        JourneyBentoStrip(
            totalJobs = totalJobs,
            resumeCount = resumeCount,
            exampleResumesCount = catalog.resumes.size,
            simulationCount = simulationCount,
            onOpenTab = onOpenTab,
        )

        val steps = state.reports.flatMap { it.steps }.distinct()
        if (steps.isNotEmpty()) {
            val doneCount = steps.count { it in state.completedSteps }
            SectionTitle("Следующие шаги", badge = "$doneCount / ${steps.size}")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.forEach { step ->
                    StepCheckbox(step, done = step in state.completedSteps, enabled = !busy) {
                        onToggleStep(step)
                    }
                }
            }
        }

        if (state.reports.isNotEmpty()) {
            SectionTitle("Разборы ИИ", badge = "${state.reports.size}")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.reports.takeLast(3).reversed().forEach { report ->
                    ReportPreviewCard(report, title = reportTitle(report.kind)) {
                        onOpenReport(report)
                    }
                }
            }
        }
    }
}

/** Integrated lightweight masthead on the canvas — replaces the generic AppBar. */
@Composable
private fun HomeMasthead(
    auth: Auth?,
    busy: Boolean,
    onRefresh: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Row(
        Modifier.fillMaxWidth().padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = extra.heroContainer,
                contentColor = extra.heroAccent,
            ) {
                Icon(Icons.Outlined.NorthEast, null, Modifier.padding(8.dp).size(18.dp))
            }
            Text(
                "оффер",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp,
                color = colors.onSurface,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                onClick = onRefresh,
                enabled = !busy,
                shape = CircleShape,
                color = extra.cardSurface,
                contentColor = colors.onSurfaceVariant,
                border = BorderStroke(1.dp, extra.cardBorder),
            ) {
                Icon(Icons.Outlined.Refresh, "Обновить данные", Modifier.padding(9.dp).size(18.dp))
            }
            Surface(
                onClick = onOpenProfile,
                shape = CircleShape,
                color = if (auth == null) extra.cardSurface else extra.mintTile,
                contentColor = if (auth == null) colors.onSurface else colors.primary,
                border =
                    BorderStroke(
                        1.dp,
                        if (auth == null) extra.cardBorder else colors.primary.copy(alpha = 0.2f),
                    ),
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (auth == null) {
                        Icon(Icons.Outlined.PersonOutline, "Войти", Modifier.size(17.dp))
                        Text("Войти", style = MaterialTheme.typography.labelMedium)
                    } else {
                        Text(
                            auth.login.take(1).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            auth.login,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestEditorialStage(
    directionCount: Int,
    totalJobs: Int,
    exampleResumesCount: Int,
    onEditProfile: () -> Unit,
    onChooseDirection: () -> Unit,
    onOpenJobs: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors

    // Statement dark editorial hero with subtle Canvas geometric orbital rings
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = extra.heroContainer,
        contentColor = extra.onHeroContainer,
    ) {
        Box(Modifier.fillMaxWidth()) {
            OrbitalBackdrop(
                ringColor = extra.heroAccent.copy(alpha = 0.14f),
                modifier = Modifier.matchParentSize(),
            )
            Column(
                Modifier.fillMaxWidth().padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Pill(
                        "Без опыта и профессии",
                        color = extra.onHeroContainer.copy(alpha = 0.12f),
                        textColor = extra.heroAccent,
                        icon = Icons.Outlined.AutoAwesome,
                    )
                    Text(
                        "Старт с нуля",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.heroMuted,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Не знаю, кем работать",
                        style = MaterialTheme.typography.displaySmall,
                        color = extra.onHeroContainer,
                    )
                    Text(
                        "Начни с того, что умеешь и любишь. Поможем выбрать направление и собрать резюме.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.heroMuted,
                    )
                }
                PrimaryButton(
                    text = "Разобраться в себе",
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.AutoMirrored.Outlined.ArrowForward,
                    containerColor = extra.heroAccent,
                    contentColor = extra.onHeroAccent,
                    onClick = onEditProfile,
                )
            }
        }
    }

    // Asymmetric 2-column Bento row right below hero
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            onClick = onChooseDirection,
            modifier = Modifier.weight(1.15f).fillMaxHeight(),
            shape = RoundedCornerShape(26.dp),
            color = extra.warmTile,
            contentColor = colors.onSurface,
        ) {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape).background(extra.cardSurface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.NearMe,
                            null,
                            Modifier.size(19.dp),
                            tint = colors.tertiary,
                        )
                    }
                    Icon(
                        Icons.Outlined.ArrowOutward,
                        null,
                        Modifier.size(18.dp),
                        tint = colors.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Уже выбрал направление", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "$directionCount сфер · от общепита до IT",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        Surface(
            onClick = onOpenJobs,
            modifier = Modifier.weight(0.85f).fillMaxHeight(),
            shape = RoundedCornerShape(26.dp),
            color = extra.mintTile,
            contentColor = colors.onSurface,
        ) {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        "$totalJobs",
                        style = MaterialTheme.typography.displayMedium,
                        color = colors.primary,
                    )
                    Icon(
                        Icons.Outlined.ArrowOutward,
                        null,
                        Modifier.size(18.dp),
                        tint = colors.primary,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Вакансий", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "и $exampleResumesCount примера резюме",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveBentoStage(
    profile: CareerProfile,
    directionTitle: String,
    resumeCount: Int,
    simulationCount: Int,
    busy: Boolean,
    onDiscoverDirections: () -> Unit,
    onEditProfile: () -> Unit,
    onChooseDirection: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val readinessSteps =
        1 +
            (if (profile.direction.isNotBlank()) 1 else 0) +
            (if (resumeCount > 0) 1 else 0) +
            (if (simulationCount > 0) 1 else 0)
    val readiness = readinessSteps / 4f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = extra.heroContainer,
        contentColor = extra.onHeroContainer,
    ) {
        Box(Modifier.fillMaxWidth()) {
            OrbitalBackdrop(
                ringColor = extra.heroAccent.copy(alpha = 0.1f),
                modifier = Modifier.matchParentSize(),
            )
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Личный маршрут",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.heroAccent,
                        )
                        Text(
                            profile.name.ifBlank { "Твой профиль" },
                            style = MaterialTheme.typography.headlineLarge,
                            color = extra.onHeroContainer,
                        )
                        if (profile.city.isNotBlank() || profile.schedule.isNotBlank()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (profile.city.isNotBlank()) {
                                    Pill(
                                        profile.city,
                                        color = extra.onHeroContainer.copy(alpha = 0.1f),
                                        textColor = extra.onHeroContainer,
                                        icon = Icons.Outlined.LocationOn,
                                    )
                                }
                                if (profile.schedule.isNotBlank()) {
                                    Pill(
                                        profile.schedule,
                                        color = extra.onHeroContainer.copy(alpha = 0.1f),
                                        textColor = extra.onHeroContainer,
                                        icon = Icons.Outlined.Schedule,
                                    )
                                }
                            }
                        }
                    }
                    MetricRing(
                        progress = readiness,
                        centerText = "${(readiness * 100).toInt()}%",
                        caption = "путь",
                        size = 76.dp,
                        strokeWidth = 7.dp,
                        trackColor = extra.onHeroContainer.copy(alpha = 0.14f),
                        progressColor = extra.heroAccent,
                        textColor = extra.onHeroContainer,
                        captionColor = extra.heroMuted,
                    )
                }

                val summaryText = profile.skills.ifBlank { profile.experience }
                if (summaryText.isNotBlank()) {
                    Text(
                        summaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.heroMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                PrimaryButton(
                    text = "Подобрать направления с ИИ",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy,
                    icon = Icons.Outlined.AutoAwesome,
                    containerColor = extra.heroAccent,
                    contentColor = extra.onHeroAccent,
                    onClick = onDiscoverDirections,
                )
            }
        }
    }

    // 2-column Bento quick actions
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            onClick = onChooseDirection,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = RoundedCornerShape(24.dp),
            color = extra.mintTile,
            contentColor = colors.onSurface,
        ) {
            Column(
                Modifier.fillMaxSize().padding(15.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(extra.cardSurface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            directionIcon(profile.direction),
                            null,
                            Modifier.size(18.dp),
                            tint = colors.primary,
                        )
                    }
                    Icon(
                        Icons.Outlined.ChevronRight,
                        null,
                        Modifier.size(18.dp),
                        tint = colors.primary,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Направление",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        directionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Surface(
            onClick = onEditProfile,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = RoundedCornerShape(24.dp),
            color = extra.cardSurface,
            contentColor = colors.onSurface,
            border = BorderStroke(1.dp, extra.cardBorder),
        ) {
            Column(
                Modifier.fillMaxSize().padding(15.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(extra.softTile),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.Edit, null, Modifier.size(17.dp), tint = colors.primary)
                    }
                    Icon(
                        Icons.Outlined.ChevronRight,
                        null,
                        Modifier.size(18.dp),
                        tint = colors.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Анкета",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text("Навыки и опыт", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun OrbitalBackdrop(ringColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val cx = size.width * 0.92f
        val cy = size.height * 0.14f
        drawCircle(
            color = ringColor,
            radius = size.minDimension * 0.34f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5.dp.toPx()),
        )
        drawCircle(
            color = ringColor.copy(alpha = ringColor.alpha * 0.65f),
            radius = size.minDimension * 0.56f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx()),
        )
        drawCircle(
            color = ringColor.copy(alpha = ringColor.alpha * 0.4f),
            radius = size.minDimension * 0.78f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

@Composable
private fun DiscoveryHighlightBanner(report: Report, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    OfferCard(
        color = extra.mintTile,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.22f)),
        contentPadding = PaddingValues(16.dp),
        verticalSpacing = 6.dp,
        onClick = onClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.AutoAwesome,
                    null,
                    Modifier.size(19.dp),
                    tint = colors.onPrimary,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Рекомендации профессий", style = MaterialTheme.typography.titleSmall)
                if (report.summary.isNotBlank()) {
                    Text(
                        report.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(Icons.Outlined.ChevronRight, null, Modifier.size(20.dp), tint = colors.primary)
        }
    }
}

private data class BentoStep(
    val number: String,
    val title: String,
    val meta: String,
    val icon: ImageVector,
    val tab: Tab,
)

/** 3-up horizontal Bento strip replacing the old stacked 3-row list. */
@Composable
private fun JourneyBentoStrip(
    totalJobs: Int,
    resumeCount: Int,
    exampleResumesCount: Int,
    simulationCount: Int,
    onOpenTab: (Tab) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val steps =
        listOf(
            BentoStep("01", "Вакансии", "$totalJobs шт", Icons.Outlined.WorkOutline, Tab.Jobs),
            BentoStep(
                "02",
                "Моё резюме",
                if (resumeCount > 0) "Своих: $resumeCount" else "$exampleResumesCount прим.",
                Icons.Outlined.Description,
                Tab.Resumes,
            ),
            BentoStep(
                "03",
                "HR-чат",
                if (simulationCount > 0) "Игр: $simulationCount" else "Практика",
                Icons.Outlined.Forum,
                Tab.Applications,
            ),
        )
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        steps.forEach { step ->
            Surface(
                onClick = { onOpenTab(step.tab) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                shape = RoundedCornerShape(22.dp),
                color = extra.cardSurface,
                contentColor = colors.onSurface,
                border = BorderStroke(1.dp, extra.cardBorder),
            ) {
                Column(
                    Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(extra.softTile),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(step.icon, null, Modifier.size(17.dp), tint = colors.primary)
                        }
                        Text(
                            step.number,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            step.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            step.meta,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
