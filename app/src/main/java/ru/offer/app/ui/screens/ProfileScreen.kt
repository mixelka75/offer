package ru.offer.app.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.offer.app.BuildConfig
import ru.offer.app.data.Auth
import ru.offer.app.data.CareerProfile
import ru.offer.app.data.UsageInfo
import ru.offer.app.ui.components.InfoNote
import ru.offer.app.ui.components.MetricRing
import ru.offer.app.ui.components.OfferCard
import ru.offer.app.ui.components.Pill
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.components.ScreenColumn
import ru.offer.app.ui.components.SectionTitle
import ru.offer.app.ui.theme.OfferTokens
import ru.offer.app.ui.theme.ThemeMode

@Composable
fun ProfileScreen(
    auth: Auth?,
    profile: CareerProfile,
    usage: UsageInfo,
    canImportLegacyData: Boolean,
    dynamicColor: Boolean,
    themeMode: ThemeMode,
    serverUrl: String?,
    modifier: Modifier = Modifier,
    onSignIn: () -> Unit,
    onShowIntro: () -> Unit,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit,
    onImportLegacyData: () -> Unit,
    onDeleteAccount: () -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onEditServer: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors

    ScreenColumn(modifier) {
        if (auth == null) {
            GuestIdentityHero(onSignIn = onSignIn)
        } else {
            SignedInIdentityHero(
                auth = auth,
                profile = profile,
                onEditProfile = onEditProfile,
                onSignOut = onSignOut,
            )
            UsageLimits(usage)
            if (canImportLegacyData) {
                OfferCard(
                    color = extra.warningContainer.copy(alpha = 0.7f),
                    contentColor = extra.onWarningContainer,
                    border = BorderStroke(1.dp, extra.onWarningContainer.copy(alpha = 0.22f)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Outlined.History, null, tint = extra.onWarningContainer)
                        Text(
                            "Найдены данные старой версии",
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    Text(
                        "Перенесём твой профиль, текст резюме и вакансии. Исходный локальный файл сохранится.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    PrimaryButton(
                        "Перенести мои данные",
                        Modifier.fillMaxWidth(),
                        onClick = onImportLegacyData,
                    )
                }
            }
        }

        OfferCard(contentPadding = PaddingValues(0.dp), verticalSpacing = 0.dp) {
            SettingsRow(
                icon = Icons.Outlined.Explore,
                title = "Как работает Оффер",
                onClick = onShowIntro,
            )
        }

        SectionTitle("Оформление")
        ThemePreviewRow(themeMode = themeMode, onSelect = onThemeModeChange)

        OfferCard(contentPadding = PaddingValues(16.dp), verticalSpacing = 0.dp) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(extra.mintTile),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Palette, null, Modifier.size(20.dp), tint = colors.primary)
                }
                Column(Modifier.weight(1f)) {
                    Text("Цвета из обоев", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Material You · Android 12+",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = dynamicColor,
                    onCheckedChange = onDynamicColorChange,
                    enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                    modifier = Modifier.semantics { contentDescription = "Цвета из обоев" },
                )
            }
        }

        InfoNote(
            "Для разбора ИИ получает данные через OpenRouter. Поля с контактами из резюме не отправляем. ИИ даёт рекомендации. Решение о найме принимает работодатель.",
            icon = Icons.Outlined.Shield,
        )

        OfferCard(contentPadding = PaddingValues(0.dp), verticalSpacing = 0.dp) {
            if (serverUrl != null) {
                SettingsRow(
                    icon = Icons.Outlined.Dns,
                    title = "Адрес сервера для тестирования",
                    subtitle = serverUrl,
                    onClick = onEditServer,
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = extra.cardBorder)
            }
            SettingsRow(
                icon = Icons.Outlined.Shield,
                title = "Политика конфиденциальности",
                subtitle = "offer.mxl.wtf/privacy.html",
                onClick = onOpenPrivacyPolicy,
            )
            if (auth != null) {
                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = extra.cardBorder)
                SettingsRow(
                    icon = Icons.Outlined.DeleteOutline,
                    title = "Удалить аккаунт и данные",
                    subtitle = "Профиль, резюме и отклики удалятся безвозвратно",
                    tint = colors.error,
                    onClick = onDeleteAccount,
                )
            }
        }

        Text(
            "Оффер ${BuildConfig.VERSION_NAME}",
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun GuestIdentityHero(onSignIn: () -> Unit) {
    val extra = OfferTokens.colors
    OfferCard(
        color = extra.heroContainer,
        contentColor = extra.onHeroContainer,
        border = null,
        shape = RoundedCornerShape(30.dp),
        contentPadding = PaddingValues(24.dp),
        verticalSpacing = 14.dp,
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier.size(64.dp)
                    .clip(CircleShape)
                    .background(extra.onHeroContainer.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.PersonOutline,
                    null,
                    Modifier.size(30.dp),
                    tint = extra.heroAccent,
                )
            }
            Text(
                "Личный кабинет",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                "Каталог и примеры доступны без входа. Аккаунт нужен для сохранения резюме, тренировок с HR и разборов ИИ.",
                style = MaterialTheme.typography.bodySmall,
                color = extra.heroMuted,
                textAlign = TextAlign.Center,
            )
        }
        PrimaryButton(
            "Войти или зарегистрироваться",
            Modifier.fillMaxWidth(),
            icon = Icons.AutoMirrored.Outlined.Login,
            containerColor = extra.heroAccent,
            contentColor = extra.onHeroAccent,
            onClick = onSignIn,
        )
    }
}

@Composable
private fun SignedInIdentityHero(
    auth: Auth,
    profile: CareerProfile,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Column(
        Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(76.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(extra.heroContainer)
                .border(2.dp, extra.heroAccent.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                auth.login.take(1).uppercase(),
                style = MaterialTheme.typography.displaySmall,
                color = extra.heroAccent,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                profile.name.ifBlank { auth.login },
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface,
            )
            Text(
                listOf("@${auth.login}", profile.city)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onEditProfile,
                shape = CircleShape,
                color = extra.cardSurface,
                contentColor = colors.onSurface,
                border = BorderStroke(1.dp, extra.cardBorder),
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Outlined.Edit, null, Modifier.size(16.dp), tint = colors.primary)
                    Text("Анкета профиля", style = MaterialTheme.typography.labelMedium)
                }
            }
            Surface(
                onClick = onSignOut,
                shape = CircleShape,
                color = extra.softTile,
                contentColor = colors.onSurfaceVariant,
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, null, Modifier.size(16.dp))
                    Text("Выйти", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun UsageLimits(usage: UsageInfo) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    val dailyFraction =
        if (usage.dailyLimit > 0)
            (usage.dailyRequests.toFloat() / usage.dailyLimit).coerceIn(0f, 1f)
        else 0f
    val budgetFraction =
        if (usage.userLimit > 0.0) (usage.userSpent / usage.userLimit).toFloat().coerceIn(0f, 1f)
        else 0f

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Использование ИИ",
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
            )
            Pill(
                text = if (usage.configured) "Подключён" else "Не настроен",
                color = if (usage.configured) extra.successContainer else extra.warningContainer,
                textColor =
                    if (usage.configured) extra.onSuccessContainer else extra.onWarningContainer,
            )
        }

        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OfferCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = PaddingValues(16.dp),
                verticalSpacing = 10.dp,
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricRing(
                        progress = dailyFraction,
                        centerText = "${usage.dailyRequests}",
                        caption = "из ${usage.dailyLimit}",
                        size = 76.dp,
                        strokeWidth = 7.dp,
                        progressColor = colors.primary,
                    )
                    Text(
                        "Запросы сегодня",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            OfferCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = PaddingValues(16.dp),
                verticalSpacing = 10.dp,
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricRing(
                        progress = budgetFraction,
                        centerText = "$${"%.2f".format(usage.userSpent)}",
                        caption = "из $${usage.userLimit}",
                        size = 76.dp,
                        strokeWidth = 7.dp,
                        progressColor = colors.tertiary,
                    )
                    Text(
                        "Расход в месяц",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Text(
            "Общий бюджет приложения составляет $${usage.globalLimit} в месяц. Платить за запросы не нужно.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun ThemePreviewRow(themeMode: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ThemeMode.entries.forEach { mode ->
            val selected = mode == themeMode
            Surface(
                onClick = { onSelect(mode) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                color = extra.cardSurface,
                contentColor = colors.onSurface,
                border =
                    BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) colors.primary else extra.cardBorder,
                    ),
            ) {
                Column(
                    Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MiniThemeSwatch(mode)
                    Text(
                        mode.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) colors.primary else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniThemeSwatch(mode: ThemeMode) {
    val lightBg = Color(0xFFF3F2EE)
    val lightCard = Color(0xFFFFFFFF)
    val darkBg = Color(0xFF0A0D0C)
    val darkCard = Color(0xFF1A231F)
    val accent = Color(0xFFD4F56B)

    Row(
        Modifier.fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
    ) {
        when (mode) {
            ThemeMode.Light -> {
                Box(Modifier.fillMaxWidth().fillMaxHeight().background(lightBg).padding(6.dp)) {
                    Box(
                        Modifier.fillMaxWidth(0.7f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF112A21))
                    )
                    Box(
                        Modifier.align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(lightCard)
                    )
                }
            }
            ThemeMode.Dark -> {
                Box(Modifier.fillMaxWidth().fillMaxHeight().background(darkBg).padding(6.dp)) {
                    Box(
                        Modifier.fillMaxWidth(0.7f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Box(
                        Modifier.align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(darkCard)
                    )
                }
            }
            ThemeMode.System -> {
                Box(Modifier.weight(1f).fillMaxHeight().background(lightBg).padding(5.dp)) {
                    Box(
                        Modifier.fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(lightCard)
                    )
                }
                Box(Modifier.weight(1f).fillMaxHeight().background(darkBg).padding(5.dp)) {
                    Box(
                        Modifier.fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(darkCard)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = tint)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = if (tint == colors.error) colors.error else colors.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Icon(
            Icons.Outlined.ChevronRight,
            null,
            Modifier.size(20.dp),
            tint = colors.onSurfaceVariant,
        )
    }
}
