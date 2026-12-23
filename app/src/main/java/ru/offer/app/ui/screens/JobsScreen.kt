package ru.offer.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowOutward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.offer.app.data.Catalog
import ru.offer.app.data.Vacancy
import ru.offer.app.data.VacancyQuery
import ru.offer.app.ui.OfferViewModel
import ru.offer.app.ui.components.Chips
import ru.offer.app.ui.components.CompanyMark
import ru.offer.app.ui.components.FloatingDockBottomPadding
import ru.offer.app.ui.components.InfoNote
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.Pill
import ru.offer.app.ui.components.SecondaryButton
import ru.offer.app.ui.components.directionIcon
import ru.offer.app.ui.theme.OfferTokens

private val experienceFilters =
    listOf("" to "Любой опыт") + listOf("Без опыта", "До 1 года", "1–3 года").map { it to it }

private val formatFilters =
    listOf("" to "Любой формат") + listOf("Удалённо", "Сменный график", "Офис").map { it to it }

@Composable
fun JobsScreen(
    catalog: Catalog,
    ownJobs: List<Vacancy>,
    preferredDirection: String,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    results: OfferViewModel.SearchResults,
    onSearch: (VacancyQuery, Boolean) -> Unit,
    onOpen: (Vacancy) -> Unit,
    onAdd: () -> Unit,
) {
    var source by rememberSaveable { mutableStateOf("market") }
    val market = source == "market"
    var search by rememberSaveable { mutableStateOf("") }
    var direction by
        rememberSaveable(preferredDirection) {
            mutableStateOf(
                preferredDirection.takeIf { id -> catalog.directions.any { it.id == id } }.orEmpty()
            )
        }
    var experience by rememberSaveable { mutableStateOf("") }
    var format by rememberSaveable { mutableStateOf("") }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }

    val query = VacancyQuery(search.trim(), direction, experience == "Без опыта")
    LaunchedEffect(market, query) { if (market) onSearch(query, false) }
    val pending = results.query != query
    val jobs =
        when (source) {
            "mine" -> ownJobs.asReversed()
            "training" -> catalog.jobs
            else -> emptyList()
        }
    val activeExtraFilters =
        (if (experience.isNotEmpty()) 1 else 0) + (if (format.isNotEmpty()) 1 else 0)
    val filtered =
        remember(jobs, search, direction, experience, format) {
            jobs.filter {
                (direction.isEmpty() || it.direction == direction) &&
                    (experience.isEmpty() || it.experience == experience) &&
                    (format.isEmpty() || it.format == format) &&
                    (it.title + it.company + it.requirements.joinToString()).contains(search, true)
            }
        }

    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors

    LazyColumn(
        modifier.testTag("jobs-list"),
        state = listState,
        contentPadding =
            PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = FloatingDockBottomPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item("header", "header") {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        "Работы",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.onSurface,
                    )
                    Pill(
                        if (!market) filtered.size.toString()
                        else if (
                            pending ||
                                results.items.isEmpty() && (results.loading || results.failed)
                        )
                            "…"
                        else results.total.toString(),
                        color = extra.softTile,
                        textColor = colors.onSurfaceVariant,
                    )
                }
                Surface(
                    onClick = onAdd,
                    shape = CircleShape,
                    color = extra.heroContainer,
                    contentColor = extra.heroAccent,
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                        Text("Своя вакансия", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item("source") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                color = extra.softTile,
            ) {
                Row(Modifier.padding(4.dp)) {
                    listOf("market" to "Реальные", "training" to "Учебные", "mine" to "Мои")
                        .forEach { (id, label) ->
                            Surface(
                                onClick = {
                                    if (source != id) {
                                        source = id
                                        search = ""
                                        experience = ""
                                        format = ""
                                        filtersOpen = false
                                        direction = ""
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                color =
                                    if (source == id) extra.heroContainer
                                    else androidx.compose.ui.graphics.Color.Transparent,
                                contentColor =
                                    if (source == id) extra.onHeroContainer
                                    else colors.onSurfaceVariant,
                            ) {
                                Box(
                                    Modifier.padding(vertical = 11.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                }
            }
        }

        item("search", "search") {
            UnifiedSearchBar(
                value = search,
                placeholder = if (market) "Название вакансии" else "Профессия, компания или навык",
                onChange = { search = if (market) it.take(100) else it },
                filtersOpen = filtersOpen,
                activeFilters = activeExtraFilters,
                onToggleFilters = { filtersOpen = !filtersOpen },
            )
        }

        item("filters", "filters") {
            AnimatedVisibility(visible = filtersOpen) {
                OfferCard(
                    color = extra.softTile,
                    border = null,
                    contentPadding = PaddingValues(16.dp),
                    verticalSpacing = 12.dp,
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Фильтры поиска", style = MaterialTheme.typography.titleSmall)
                        if (activeExtraFilters > 0) {
                            TextButton(
                                onClick = {
                                    experience = ""
                                    format = ""
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) {
                                Text("Сбросить")
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(
                            "Опыт работы",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Chips(
                            if (market) experienceFilters.take(2) else experienceFilters,
                            experience,
                        ) {
                            experience = it
                        }
                    }
                    if (!market)
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(
                                "Формат",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                            Chips(formatFilters, format) { format = it }
                        }
                }
            }
        }

        item("directions", "chips") {
            Chips(
                options = listOf("" to "Все") + catalog.directions.map { it.id to it.title },
                selected = direction,
                iconForId = ::directionIcon,
            ) {
                direction = it
            }
        }

        if (market) {
            if (!pending) {
                items(results.items, key = { it.id }, contentType = { "listing" }) { listing ->
                    val job = remember(listing) { listing.toVacancy() }
                    VacancyTicketCard(job, listing.regionName) { onOpen(job) }
                }
            }
            item("market-status") {
                when {
                    pending || results.loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    results.failed ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoNote(
                                "Не удалось загрузить вакансии. Проверь соединение или открой учебные примеры."
                            )
                            SecondaryButton("Повторить", Modifier.fillMaxWidth()) {
                                onSearch(query, true)
                            }
                        }
                    results.items.isEmpty() ->
                        InfoNote("Вакансий не найдено. Измени запрос или фильтры.")
                    results.nextPage != null ->
                        SecondaryButton("Показать ещё", Modifier.fillMaxWidth()) {
                            onSearch(query, true)
                        }
                }
            }
        } else if (filtered.isEmpty()) {
            item("empty", "note") {
                InfoNote(
                    if (source == "mine" && ownJobs.isEmpty())
                        "Сохрани вакансию из поиска или добавь свою."
                    else "Ничего не найдено. Измени фильтры или запрос."
                )
            }
        }

        items(filtered, key = { "job-${it.id}" }, contentType = { "vacancy" }) { job ->
            VacancyTicketCard(job) { onOpen(job) }
        }
    }
}

@Composable
private fun UnifiedSearchBar(
    value: String,
    placeholder: String,
    onChange: (String) -> Unit,
    filtersOpen: Boolean,
    activeFilters: Int,
    onToggleFilters: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val filterHighlighted = filtersOpen || activeFilters > 0
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder, color = colors.onSurfaceVariant) },
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = colors.onSurfaceVariant) },
        trailingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 6.dp),
            ) {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onChange("") }) {
                        Icon(Icons.Outlined.Close, "Очистить поиск", Modifier.size(19.dp))
                    }
                }
                Surface(
                    onClick = onToggleFilters,
                    shape = CircleShape,
                    color = if (filterHighlighted) extra.heroContainer else extra.softTile,
                    contentColor = if (filterHighlighted) extra.heroAccent else colors.onSurface,
                ) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Outlined.Tune, "Фильтры", Modifier.size(17.dp))
                        if (activeFilters > 0) {
                            Text("$activeFilters", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = extra.cardSurface,
                unfocusedContainerColor = extra.cardSurface,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = extra.cardBorder,
            ),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VacancyTicketCard(job: Vacancy, region: String? = null, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val isOwn = !job.educational

    OfferCard(
        onClick = onOpen,
        contentPadding = PaddingValues(18.dp),
        verticalSpacing = 11.dp,
        shape = RoundedCornerShape(24.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    job.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!region.isNullOrBlank()) {
                    Text(
                        region,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (job.salary.isNotBlank()) {
                    Text(
                        job.salary.removePrefix("Учебный пример · ").replaceFirstChar {
                            it.uppercase()
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.primary,
                    )
                }
            }
            Pill(
                text =
                    when {
                        region != null -> "Работа России"
                        isOwn -> "Моя"
                        else -> "Учебная"
                    },
                color = if (isOwn) extra.warningContainer else extra.infoContainer,
                textColor = if (isOwn) extra.onWarningContainer else extra.onInfoContainer,
            )
        }

        if (job.experience.isNotBlank() || job.format.isNotBlank()) {
            FlowRow(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (job.experience.isNotBlank()) {
                    MetaLabel(Icons.Outlined.WorkOutline, job.experience)
                }
                if (job.format.isNotBlank()) {
                    MetaLabel(Icons.Outlined.Schedule, job.format)
                }
            }
        }

        if (job.requirements.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                job.requirements.take(3).forEach { req ->
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = extra.softTile,
                        contentColor = colors.onSurfaceVariant,
                    ) {
                        Text(
                            req,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = extra.cardBorder)

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CompanyMark(job.company, size = 30.dp)
            Text(
                job.company.ifBlank { "Добавлена вручную" },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(extra.softTile),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.ArrowOutward,
                    null,
                    Modifier.size(15.dp),
                    tint = colors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun MetaLabel(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, null, Modifier.size(14.dp), tint = colors.onSurfaceVariant)
        Text(text, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}
