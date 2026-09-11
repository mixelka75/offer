package ru.offer.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.offer.core.Job
import ru.offer.core.Stage
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun Pill(text: String, color: Color = MaterialTheme.colorScheme.secondaryContainer, textColor: Color = MaterialTheme.colorScheme.onSecondaryContainer, icon: ImageVector? = null) {
    Row(Modifier.clip(CircleShape).background(color).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (icon != null) Icon(icon, null, Modifier.size(13.dp), textColor)
        Text(text, style = MaterialTheme.typography.labelMedium, color = textColor)
    }
}

fun stageColor(stage: Stage): Color = when (stage) {
    Stage.INTERVIEW -> Lilac
    Stage.OFFER -> Lime
    Stage.APPLIED -> Color(0xFFE1EBF3)
    Stage.TASK -> Color(0xFFFFEDD2)
    Stage.REJECTED -> Color(0xFFF3E2DE)
    Stage.SAVED -> Color(0xFFECEEE5)
}

@Composable
fun OfferCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val body: @Composable () -> Unit = {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
    if (onClick == null) {
        Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = color, content = body)
    } else {
        Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), enabled = enabled,
            shape = RoundedCornerShape(28.dp), color = color, content = body)
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, icon: ImageVector? = Icons.Outlined.ArrowOutward, onClick: () -> Unit) {
    Button(onClick, modifier.heightIn(min = 56.dp), enabled = enabled, shape = CircleShape, contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)) {
        Text(text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
        if (icon != null) { Spacer(Modifier.width(10.dp)); Icon(icon, null, Modifier.size(20.dp)) }
    }
}

@Composable
fun SectionTitle(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        if (action != null) TextButton(onClick = onAction, contentPadding = PaddingValues(start = 12.dp)) { Text(action, fontSize = 13.sp) }
    }
}

@Composable
fun PageTitle(eyebrow: String, title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(eyebrow, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.headlineLarge)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun EmptyState(title: String, body: String, action: String, icon: ImageVector = Icons.Outlined.WorkOutline, onAction: () -> Unit) {
    OfferCard {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(17.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(26.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        PrimaryButton(action, Modifier.fillMaxWidth(), onClick = onAction)
    }
}

@Composable
fun CompanyMark(company: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val colors = listOf(scheme.secondaryContainer to scheme.onSecondaryContainer, scheme.tertiaryContainer to scheme.onTertiaryContainer, scheme.primaryContainer to scheme.onPrimaryContainer)
    val (container, foreground) = colors[(company.hashCode() and Int.MAX_VALUE) % colors.size]
    Box(modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(container), contentAlignment = Alignment.Center) {
        Text(company.substringAfter('«').take(1).uppercase(), color = foreground, fontWeight = FontWeight.Medium, fontSize = 23.sp)
    }
}

@Composable
fun JobCard(job: Job, onClick: () -> Unit) {
    OfferCard(Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CompanyMark(job.company)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(job.company, style = MaterialTheme.typography.titleMedium)
                Text(job.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Outlined.NorthEast, null, Modifier.size(19.dp), Muted)
        }
        Text(job.title, style = MaterialTheme.typography.titleLarge)
        Text(job.salary, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Pill(job.stage.title, stageColor(job.stage))
            if (job.demo) Text("Демовакансия", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun InfoNote(text: String, icon: ImageVector = Icons.Outlined.Info, color: Color = MaterialTheme.colorScheme.surfaceContainerHigh) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(color).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, Modifier.size(20.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

fun friendlyDate(value: String): String {
    val date = runCatching { LocalDate.parse(value) }.getOrNull() ?: return value
    return when (date) {
        LocalDate.now() -> "Сегодня"
        LocalDate.now().plusDays(1) -> "Завтра"
        else -> date.format(DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru")))
    }
}

fun counted(count: Int, one: String, few: String, many: String): String {
    val ending = when {
        count % 100 in 11..14 -> many
        count % 10 == 1 -> one
        count % 10 in 2..4 -> few
        else -> many
    }
    return "$count $ending"
}
