package ru.offer.app.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import ru.offer.app.ui.components.InfoNote
import ru.offer.app.ui.theme.OfferTokens

/**
 * Bottom sheet used for every form. Short content takes only its own height, long content scrolls,
 * and [actions] stay pinned above the navigation bar and the keyboard. The sheet cannot be
 * dismissed while [busy], so a request in flight is not abandoned.
 *
 * @param scrollKey changing it scrolls the content back to the top (e.g. the next wizard step).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferSheet(
    title: String,
    busy: Boolean,
    onClose: () -> Unit,
    scrollKey: Any? = null,
    subtitle: String? = null,
    actions: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val maxHeight = LocalConfiguration.current.screenHeightDp.dp * .92f
    val sheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { !busy })
    ModalBottomSheet(
        onDismissRequest = { if (!busy) onClose() },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = colors.surface,
        dragHandle = {
            Box(
                Modifier.padding(top = 12.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.outlineVariant)
            )
        },
        contentWindowInsets = {
            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        },
    ) {
        Column(Modifier.fillMaxWidth().heightIn(max = maxHeight)) {
            Row(
                Modifier.fillMaxWidth()
                    .padding(start = 22.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineSmall)
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    onClick = onClose,
                    enabled = !busy,
                    shape = RoundedCornerShape(12.dp),
                    color = extra.neutralContainer,
                    contentColor = colors.onSurface,
                ) {
                    Text(
                        "Закрыть",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            if (busy) {
                LinearProgressIndicator(
                    Modifier.fillMaxWidth(),
                    color = colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                )
            } else {
                HorizontalDivider(color = extra.cardBorder)
            }
            val scroll = key(scrollKey) { rememberScrollState() }
            Column(
                Modifier.weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(scroll)
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
            if (actions != null) {
                Surface(
                    color = extra.cardSurface,
                    contentColor = colors.onSurface,
                    border = BorderStroke(1.dp, extra.cardBorder),
                ) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp)) {
                        actions()
                    }
                }
            }
        }
    }
}

/** Error banner inside a sheet, below the fields. */
@Composable
fun SheetError(message: String?) {
    val colors = MaterialTheme.colorScheme
    message?.let {
        InfoNote(
            text = it,
            icon = Icons.Outlined.ErrorOutline,
            color = colors.errorContainer,
            contentColor = colors.onErrorContainer,
        )
    }
}
