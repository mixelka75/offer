package ru.offer.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.offer.app.data.Report
import ru.offer.app.data.Resume
import ru.offer.app.ui.theme.OfferTokens

/** Extra scroll space to keep the last item above the navigation bar. */
val FloatingDockBottomPadding = 104.dp

fun directionIcon(id: String): ImageVector =
    when (id) {
        "food" -> Icons.Outlined.Restaurant
        "retail" -> Icons.Outlined.Storefront
        "warehouse" -> Icons.Outlined.Inventory2
        "delivery" -> Icons.Outlined.LocalShipping
        "support" -> Icons.Outlined.SupportAgent
        "sales" -> Icons.AutoMirrored.Outlined.TrendingUp
        "admin" -> Icons.AutoMirrored.Outlined.EventNote
        "accounting" -> Icons.Outlined.Calculate
        "marketing" -> Icons.Outlined.Campaign
        "design" -> Icons.Outlined.Palette
        "engineering" -> Icons.Outlined.PrecisionManufacturing
        "development" -> Icons.Outlined.Code
        else -> Icons.Outlined.WorkOutline
    }

fun reportIcon(kind: String): ImageVector =
    when (kind) {
        "discovery" -> Icons.Outlined.AutoAwesome
        "compare" -> Icons.AutoMirrored.Outlined.CompareArrows
        "resume" -> Icons.Outlined.Description
        "rejection" -> Icons.Outlined.ReportProblem
        "hint" -> Icons.Outlined.Lightbulb
        else -> Icons.Outlined.Forum
    }

@Composable
fun MetricRing(
    progress: Float,
    centerText: String,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    strokeWidth: Dp = 7.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    caption: String? = null,
    captionColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (clamped > 0.001f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                centerText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor,
            )
            if (!caption.isNullOrBlank()) {
                Text(caption, style = MaterialTheme.typography.labelSmall, color = captionColor)
            }
        }
    }
}

@Composable
fun Pill(
    text: String,
    color: Color = MaterialTheme.colorScheme.secondaryContainer,
    textColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, shape = CircleShape, color = color, contentColor = textColor) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (icon != null) Icon(icon, null, Modifier.size(13.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun OfferCard(
    modifier: Modifier = Modifier,
    color: Color = OfferTokens.colors.cardSurface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    border: BorderStroke? = BorderStroke(1.dp, OfferTokens.colors.cardBorder),
    shape: Shape = RoundedCornerShape(24.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    verticalSpacing: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val body: @Composable () -> Unit = {
        Column(
            Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            content = content,
        )
    }
    if (onClick == null) {
        Surface(
            modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            contentColor = contentColor,
            border = border,
            content = body,
        )
    } else {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            shape = shape,
            color = color,
            contentColor = contentColor,
            border = border,
            content = body,
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = Icons.AutoMirrored.Outlined.ArrowForward,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Text(
            text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (icon != null) {
            Spacer(Modifier.width(10.dp))
            Icon(icon, null, Modifier.size(19.dp))
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        border =
            BorderStroke(
                1.dp,
                if (enabled) extra.cardBorder else colors.outlineVariant.copy(alpha = 0.5f),
            ),
        colors =
            ButtonDefaults.outlinedButtonColors(
                containerColor = extra.cardSurface,
                contentColor = colors.onSurface,
            ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp), tint = colors.primary)
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TonalActionButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun OfferTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = false,
    minLines: Int = if (singleLine) 1 else 3,
    maxLines: Int = if (singleLine) 1 else 8,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        placeholder =
            placeholder?.let { { Text(it, color = colors.onSurfaceVariant.copy(alpha = 0.7f)) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(16.dp),
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = extra.cardSurface,
                unfocusedContainerColor = colors.surfaceContainerLow,
                disabledContainerColor = colors.surfaceContainer,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = extra.cardBorder,
                focusedLabelColor = colors.primary,
                unfocusedLabelColor = colors.onSurfaceVariant,
            ),
    )
}

@Composable
fun SectionTitle(
    title: String,
    badge: String? = null,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (badge != null) {
            Pill(
                badge,
                color = OfferTokens.colors.neutralContainer,
                textColor = OfferTokens.colors.onNeutralContainer,
            )
        }
        Spacer(Modifier.weight(1f))
        if (action != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Text(action, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun DetailTopBar(
    backText: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    BoxWithConstraints(modifier.fillMaxWidth().background(colors.surface)) {
        // Leave room for the actions when large text would squeeze them off screen.
        val iconOnly = maxWidth < 140.dp + 185.dp * LocalDensity.current.fontScale
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = extra.cardSurface,
                contentColor = colors.onSurface,
                border = BorderStroke(1.dp, extra.cardBorder),
            ) {
                if (iconOnly) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        backText.removePrefix("← "),
                        Modifier.padding(12.dp),
                    )
                } else
                    Text(
                        backText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
            }
            Spacer(Modifier.weight(1f))
            trailing?.invoke()
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    body: String,
    action: String,
    icon: ImageVector = Icons.Outlined.WorkOutline,
    onAction: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    OfferCard(
        color = extra.softTile,
        border = null,
        contentPadding = PaddingValues(22.dp),
        verticalSpacing = 14.dp,
    ) {
        Box(
            Modifier.size(54.dp).clip(CircleShape).background(extra.cardSurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, Modifier.size(26.dp), tint = colors.primary)
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = colors.onSurface)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        PrimaryButton(action, Modifier.fillMaxWidth(), onClick = onAction)
    }
}

@Composable
fun CompanyMark(company: String, modifier: Modifier = Modifier, size: Dp = 42.dp) {
    val scheme = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val palettes =
        listOf(
            extra.mintTile to scheme.primary,
            extra.infoContainer to extra.onInfoContainer,
            extra.warmTile to extra.onWarningContainer,
            scheme.secondaryContainer to scheme.onSecondaryContainer,
        )
    val (container, foreground) = palettes[(company.hashCode() and Int.MAX_VALUE) % palettes.size]
    val letter = company.substringAfter('«').trim().take(1).uppercase().ifEmpty { "О" }
    Box(
        modifier.size(size).clip(RoundedCornerShape(13.dp)).background(container),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            letter,
            color = foreground,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.44f).sp,
        )
    }
}

@Composable
fun InfoNote(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
    color: Color = OfferTokens.colors.softTile,
    contentColor: Color = OfferTokens.colors.onNeutralContainer,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = color,
        contentColor = contentColor,
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(icon, null, Modifier.padding(top = 1.dp).size(18.dp), tint = contentColor)
            Text(text, style = MaterialTheme.typography.bodySmall, color = contentColor)
        }
    }
}

/** Scrollable page with standard padding and floating-dock bottom clearance. */
@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    contentPadding: PaddingValues =
        PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = FloatingDockBottomPadding),
    verticalSpacing: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.verticalScroll(scrollState).padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        content = content,
    )
}

/** Single-choice filter chips in a horizontally scrollable row. [options] are (id, title). */
@Composable
fun Chips(
    options: List<Pair<String, String>>,
    selected: String,
    iconForId: ((String) -> ImageVector?)? = null,
    onSelect: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (id, title) ->
            val isSelected = selected == id
            val bg by
                animateColorAsState(
                    if (isSelected) extra.heroContainer else extra.cardSurface,
                    label = "chipBg",
                )
            val fg by
                animateColorAsState(
                    if (isSelected) extra.onHeroContainer else colors.onSurface,
                    label = "chipFg",
                )
            val borderColor by
                animateColorAsState(
                    if (isSelected) extra.heroContainer else extra.cardBorder,
                    label = "chipBorder",
                )
            Surface(
                onClick = { onSelect(id) },
                shape = CircleShape,
                color = bg,
                contentColor = fg,
                border = BorderStroke(1.dp, borderColor),
            ) {
                Row(
                    Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val customIcon = if (id.isNotEmpty()) iconForId?.invoke(id) else null
                    when {
                        isSelected ->
                            Icon(
                                Icons.Outlined.Check,
                                null,
                                Modifier.size(15.dp),
                                tint = extra.heroAccent,
                            )
                        customIcon != null ->
                            Icon(
                                customIcon,
                                null,
                                Modifier.size(15.dp),
                                tint = colors.onSurfaceVariant,
                            )
                    }
                    Text(title, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Interactive checklist card for a "next step" from AI reports. */
@Composable
fun StepCheckbox(step: String, done: Boolean, enabled: Boolean = true, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val container = if (done) extra.mintTile else extra.cardSurface
    Surface(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggle,
                ),
        shape = RoundedCornerShape(18.dp),
        color = container,
        contentColor = colors.onSurface,
        border = if (done) null else BorderStroke(1.dp, extra.cardBorder),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(24.dp)
                    .clip(CircleShape)
                    .background(if (done) colors.primary else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (done) colors.primary else colors.outline,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (done) {
                    Icon(Icons.Outlined.Check, null, Modifier.size(14.dp), tint = colors.onPrimary)
                }
            }
            Text(
                step,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = if (done) colors.onSurfaceVariant else colors.onSurface,
                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
            )
        }
    }
}

@Composable
fun ReportPreviewCard(report: Report, title: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    OfferCard(
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
        verticalSpacing = 8.dp,
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(extra.mintTile),
                contentAlignment = Alignment.Center,
            ) {
                Icon(reportIcon(report.kind), null, Modifier.size(20.dp), tint = colors.primary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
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
            Icon(
                Icons.Outlined.ChevronRight,
                null,
                Modifier.size(20.dp),
                tint = extra.onNeutralContainer,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResumeDocumentCard(resume: Resume, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    OfferCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        verticalSpacing = 0.dp,
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(
            Modifier.fillMaxWidth()
                .background(extra.heroContainer)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (resume.name.isNotBlank()) {
                Text(
                    resume.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = extra.onHeroContainer,
                )
            }
            if (resume.title.isNotBlank()) {
                Text(
                    resume.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.heroAccent,
                )
            }
            if (resume.contacts.isNotBlank()) {
                Row(
                    Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Outlined.PersonOutline,
                        null,
                        Modifier.size(14.dp),
                        tint = extra.heroMuted,
                    )
                    Text(
                        resume.contacts,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.heroMuted,
                    )
                }
            }
        }

        val sections =
            listOf(
                    Triple("О себе", resume.summary, false),
                    Triple("Навыки", resume.skills, true),
                    Triple("Опыт", resume.experience, false),
                    Triple("Образование", resume.education, false),
                )
                .filter { it.second.isNotBlank() }

        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            sections.forEachIndexed { idx, (heading, body, asTags) ->
                if (idx > 0) HorizontalDivider(color = extra.cardBorder)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (heading == "Образование") {
                            Icon(
                                Icons.Outlined.School,
                                null,
                                Modifier.size(15.dp),
                                tint = colors.primary,
                            )
                        }
                        Text(
                            heading.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            letterSpacing = 0.8.sp,
                        )
                    }
                    val parsedTags =
                        remember(body, asTags) {
                            if (!asTags) emptyList()
                            else
                                body
                                    .split(",", ";", "\n")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }
                                    .takeIf { list ->
                                        list.size in 2..14 && list.all { it.length <= 42 }
                                    }
                                    .orEmpty()
                        }
                    if (parsedTags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            parsedTags.forEach { tag ->
                                Pill(tag, color = extra.softTile, textColor = colors.onSurface)
                            }
                        }
                    } else {
                        Text(
                            body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                        )
                    }
                }
            }
        }
    }
}
