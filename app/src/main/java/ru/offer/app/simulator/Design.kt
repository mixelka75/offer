package ru.offer.app.simulator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/** A small native illustration that follows the wallpaper palette in both themes. */
@Composable
fun JourneyIntro() {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("В своём направлении", style = MaterialTheme.typography.labelLarge, color = colors.primary)
            Text("Твой путь\nк новой работе", style = MaterialTheme.typography.headlineLarge)
        }
        Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().rotate(-12f)) {
                val path = Path()
                for (i in 0..240) {
                    val angle = i * Math.PI * 2 / 240
                    val radius = size.minDimension * (0.43 + 0.06 * cos(8 * angle)).toFloat()
                    val x = center.x + radius * cos(angle).toFloat()
                    val y = center.y + radius * sin(angle).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, colors.tertiaryContainer)
            }
            Icon(Icons.Outlined.Explore, null, Modifier.size(42.dp).rotate(12f), tint = colors.onTertiaryContainer)
        }
    }
}

@Composable
fun PathChoice(title: String, description: String, action: String, icon: ImageVector, primary: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container = if (primary) colors.primaryContainer else colors.tertiaryContainer
    val foreground = if (primary) colors.onPrimaryContainer else colors.onTertiaryContainer
    Surface(color = container, contentColor = foreground, shape = RoundedCornerShape(28.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = CircleShape, color = foreground.copy(alpha = .08f), contentColor = foreground) {
                    Icon(icon, null, Modifier.padding(10.dp).size(22.dp))
                }
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            }
            Text(description, style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FilledTonalButton(onClick, colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = foreground, contentColor = container
                ), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)) {
                    Text(action)
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun JourneySteps(onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val titles = listOf("Найти подходящую работу", "Подготовить резюме", "Поговорить с HR")
    val subtitles = listOf("Изучай профессии и требования", "Покажи, что уже умеешь", "Потренируйся без стресса")
    val icons = listOf(Icons.Outlined.WorkOutline, Icons.Outlined.Description, Icons.Outlined.Forum)
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        titles.forEachIndexed { index, title ->
            Surface(onClick = { onSelect(index) }, color = colors.surfaceContainerLow,
                shape = RoundedCornerShape(topStart = if(index == 0) 24.dp else 5.dp, topEnd = if(index == 0) 24.dp else 5.dp,
                    bottomStart = if(index == 2) 24.dp else 5.dp, bottomEnd = if(index == 2) 24.dp else 5.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(icons[index], null, tint = colors.primary)
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(subtitles[index], style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun ApplicationTabs(real: Boolean, onSelect: (Boolean) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        listOf("Учебные", "Реальные").forEachIndexed { index, label ->
            SegmentedButton(selected = real == (index == 1), onClick = { onSelect(index == 1) },
                shape = SegmentedButtonDefaults.itemShape(index, 2)) { Text(label) }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if(isUser) Alignment.End else Alignment.Start) {
        Text(if(isUser) "Ты" else "HR · учебное интервью", style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
        Surface(modifier = Modifier.fillMaxWidth(.92f),
            color = if(isUser) colors.primaryContainer else colors.surfaceContainerHigh,
            contentColor = if(isUser) colors.onPrimaryContainer else colors.onSurface,
            shape = RoundedCornerShape(24.dp, 24.dp, if(isUser) 6.dp else 24.dp, if(isUser) 24.dp else 6.dp)) {
            Text(message.text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
