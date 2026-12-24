package ru.offer.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.components.ReportPreviewCard
import ru.offer.app.ui.components.ScreenColumn
import ru.offer.app.ui.components.SectionTitle
import ru.offer.app.ui.components.StepCheckbox
import ru.offer.app.ui.theme.OfferTokens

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

    ScreenColumn(modifier) {
        HomeHeader(auth = auth, busy = busy, onRefresh = onRefresh, onOpenProfile = onOpenProfile)

        if (hasProfile) {
            ProfileSummary(profile, busy, onDiscoverDirections, onEditProfile)
        } else {
            CareerStart(onEditProfile)
        }
        val direction = catalog.directions.find { it.id == profile.direction }
        OfferCard(contentPadding = PaddingValues(0.dp), verticalSpacing = 0.dp) {
            HomeLink(
                icon = Icons.Outlined.NearMe,
                title = direction?.title ?: "Уже выбрал направление",
                detail =
                    when {
                        auth == null -> "Войти и указать профессию"
                        direction == null -> "Выбрать сферу работы"
                        else -> "Изменить направление"
                    },
                onClick = onChooseDirection,
            )
            HomeLink(
                icon = Tab.Jobs.icon,
                title = "Вакансии",
                detail = "Реальные вакансии и учебные примеры",
                onClick = { onOpenTab(Tab.Jobs) },
            )
            HomeLink(
                icon = Tab.Resumes.icon,
                title = if (resumeCount == 0) "Примеры резюме" else "Мои резюме",
                detail =
                    if (resumeCount == 0) "Посмотреть, как описать опыт"
                    else "Сохранено: $resumeCount",
                onClick = { onOpenTab(Tab.Resumes) },
            )
            HomeLink(
                icon = Tab.Applications.icon,
                title = if (simulationCount == 0) "Пробное собеседование" else "Собеседования",
                detail =
                    if (simulationCount == 0) "Для тренировки выбери вакансию"
                    else "Мои тренировки: $simulationCount",
                onClick = { onOpenTab(if (simulationCount == 0) Tab.Jobs else Tab.Applications) },
            )
        }

        state.reports
            .lastOrNull { it.kind == "discovery" }
            ?.let { report -> DiscoveryReport(report) { onOpenReport(report) } }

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

@Composable
internal fun OfferWordmark() {
    val extra = OfferTokens.colors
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
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun HomeHeader(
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
        OfferWordmark()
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
                        Icon(Icons.Outlined.PersonOutline, null, Modifier.size(17.dp))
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
private fun CareerStart(onEditProfile: () -> Unit) {
    val colors = OfferTokens.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.heroContainer,
        contentColor = colors.onHeroContainer,
    ) {
        Box {
            OrbitalBackdrop(colors.heroAccent.copy(alpha = 0.12f), Modifier.matchParentSize())
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Не знаю, кем работать", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Расскажи, что тебе нравится делать. По ответам подберём несколько профессий.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.heroMuted,
                )
                PrimaryButton(
                    text = "Рассказать о себе",
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = colors.heroAccent,
                    contentColor = colors.onHeroAccent,
                    onClick = onEditProfile,
                )
            }
        }
    }
}

@Composable
private fun ProfileSummary(
    profile: CareerProfile,
    busy: Boolean,
    onDiscoverDirections: () -> Unit,
    onEditProfile: () -> Unit,
) {
    val colors = OfferTokens.colors
    OfferCard(color = colors.heroContainer, contentColor = colors.onHeroContainer, border = null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                profile.name.ifBlank { "Мои навыки" },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
            )
            IconButton(onClick = onEditProfile) {
                Icon(Icons.Outlined.Edit, contentDescription = "Изменить анкету")
            }
        }
        val location =
            listOf(profile.city, profile.schedule).filter(String::isNotBlank).joinToString(" · ")
        if (location.isNotEmpty()) {
            Text(location, style = MaterialTheme.typography.bodySmall, color = colors.heroMuted)
        }
        Text(
            profile.skills.ifBlank { profile.experience },
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        PrimaryButton(
            text = "Подобрать направления с ИИ",
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
            containerColor = colors.heroAccent,
            contentColor = colors.onHeroAccent,
            onClick = onDiscoverDirections,
        )
    }
}

@Composable
private fun HomeLink(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, null, Modifier.size(22.dp), tint = colors.primary)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        Icon(
            Icons.Outlined.ChevronRight,
            null,
            Modifier.size(20.dp),
            tint = colors.onSurfaceVariant,
        )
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
private fun DiscoveryReport(report: Report, onClick: () -> Unit) {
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
                Icon(Icons.Outlined.NearMe, null, Modifier.size(19.dp), tint = colors.onPrimary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Какие профессии тебе подходят", style = MaterialTheme.typography.titleSmall)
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
