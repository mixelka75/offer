package ru.offer.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.theme.OfferTokens

private val intro =
    listOf(
        "Потренируйся перед собеседованием" to
            "Выбери вакансию и ответь в чате на вопросы ИИ по твоему резюме. Работодатель не увидит ни пробный отклик, ни переписку.",
        "Подготовь резюме под вакансию" to
            "Загрузи файл или заполни анкету. Сравни свои навыки с требованиями, внеси правки и сохрани подходящую версию в PDF.",
        "Узнай, что улучшить" to
            "ИИ покажет, какие ответы стоит подкрепить примерами. Войди в аккаунт, чтобы начать тренировку. Вакансии и примеры резюме доступны и без входа.",
    )

@Composable
internal fun OnboardingScreen(onFinish: () -> Unit) {
    val pager = rememberPagerState(pageCount = { intro.size })
    val scope = rememberCoroutineScope()
    val current = pager.currentPage
    val last = current == intro.lastIndex
    val colors = MaterialTheme.colorScheme
    fun go(page: Int) {
        scope.launch { pager.animateScrollToPage(page) }
    }
    BackHandler { if (current > 0) go(current - 1) else onFinish() }

    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 540.dp).fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OfferWordmark()
                    TextButton(onClick = onFinish) { Text(if (last) "Закрыть" else "Пропустить") }
                }
                HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                    val (title, body) = intro[page]
                    Column(
                        Modifier.fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        IntroIllustration(page)
                        Spacer(Modifier.height(32.dp))
                        Text(title, style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    Modifier.padding(horizontal = 24.dp, vertical = 18.dp).semantics {
                        contentDescription = "Шаг ${current + 1} из ${intro.size}"
                    },
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(intro.size) { i ->
                        Box(
                            Modifier.size(if (i == current) 28.dp else 8.dp, 8.dp)
                                .background(
                                    if (i == current) colors.primary else colors.outlineVariant,
                                    CircleShape,
                                )
                        )
                    }
                }
                Row(
                    Modifier.padding(start = 22.dp, end = 22.dp, bottom = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (current > 0) {
                        IconButton(
                            onClick = { go(current - 1) },
                            modifier =
                                Modifier.background(OfferTokens.colors.cardSurface, CircleShape),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад")
                        }
                    }
                    PrimaryButton(
                        if (last) "Начать" else "Дальше",
                        Modifier.weight(1f),
                        onClick = { if (last) onFinish() else go(current + 1) },
                    )
                }
            }
        }
    }
}

@Composable
private fun IntroIllustration(page: Int) {
    val extra = OfferTokens.colors
    Box(
        Modifier.fillMaxWidth()
            .heightIn(min = 260.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(extra.heroContainer)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            repeat(5) {
                drawCircle(
                    extra.heroAccent.copy(alpha = 0.13f),
                    size.minDimension * (0.28f + it * 0.12f),
                    style = Stroke(1.dp.toPx()),
                )
            }
        }
        when (page) {
            0 ->
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
                        color = extra.cardSurface,
                    ) {
                        Column(
                            Modifier.fillMaxWidth(0.82f).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                "ИИ-рекрутер",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                "Как ты проверял поиск в приложении?",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                    Surface(
                        Modifier.align(Alignment.End).fillMaxWidth(0.8f),
                        shape = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp),
                        color = extra.heroAccent,
                        contentColor = extra.onHeroAccent,
                    ) {
                        Text(
                            "Написал 14 тестов и попросил одногруппников проверить поиск.",
                            Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            1 ->
                Box(Modifier.padding(28.dp)) {
                    Surface(
                        modifier = Modifier.rotate(-5f),
                        shape = RoundedCornerShape(16.dp),
                        color = extra.cardSurface,
                    ) {
                        Column(
                            Modifier.widthIn(max = 210.dp).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            Icon(
                                Icons.Outlined.PersonOutline,
                                null,
                                Modifier.background(extra.mintTile, CircleShape).padding(8.dp),
                            )
                            Text("Алексей Орлов", style = MaterialTheme.typography.titleLarge)
                            Text("Стажёр-разработчик", style = MaterialTheme.typography.bodySmall)
                            for (width in listOf(1f, 0.75f, 0.5f)) {
                                Box(
                                    Modifier.fillMaxWidth(width)
                                        .height(6.dp)
                                        .background(extra.softTile, CircleShape)
                                )
                            }
                        }
                    }
                    Row(
                        Modifier.align(Alignment.BottomEnd)
                            .rotate(6f)
                            .background(extra.heroAccent, CircleShape)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Outlined.Download,
                            null,
                            Modifier.size(19.dp),
                            tint = extra.onHeroAccent,
                        )
                        Text(
                            "PDF",
                            color = extra.onHeroAccent,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            else ->
                Surface(
                    Modifier.padding(26.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = extra.cardSurface,
                ) {
                    Column(
                        Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                null,
                                Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text("Разбор ответа", style = MaterialTheme.typography.titleLarge)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Check,
                                null,
                                Modifier.background(extra.mintTile, CircleShape)
                                    .padding(4.dp)
                                    .size(16.dp),
                            )
                            Text(
                                "Ты привёл точные цифры",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Text(
                            "Добавь пример ошибки, которую помогли найти тесты.",
                            Modifier.fillMaxWidth()
                                .background(extra.mintTile, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
        }
    }
}
