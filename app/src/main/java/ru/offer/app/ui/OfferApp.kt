package ru.offer.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.UUID
import ru.offer.app.data.LocalStore
import ru.offer.app.ui.screens.OnboardingScreen
import ru.offer.app.ui.theme.OfferTokens
import ru.offer.app.ui.theme.ThemeMode

/** Binds [OfferViewModel] to the UI. Screens and sheets receive state and callbacks. */
@Composable
fun OfferApp(
    vm: OfferViewModel,
    sharedText: String? = null,
    showIntroInitially: Boolean = false,
    onIntroFinished: () -> Unit = {},
    dynamicColor: Boolean = false,
    onDynamicColorChange: (Boolean) -> Unit = {},
    themeMode: ThemeMode = ThemeMode.System,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    allowServerEdit: Boolean =
        ru.offer.app.BuildConfig.DEBUG || ru.offer.app.BuildConfig.BUILD_TYPE == "phone",
) {
    val state by vm.state.collectAsState()
    val catalog by vm.catalog.collectAsState()
    val auth by vm.auth.collectAsState()
    val busy by vm.busy.collectAsState()
    val message by vm.message.collectAsState()
    val retryAvailable by vm.retryAvailable.collectAsState()
    val importedResume by vm.importedResume.collectAsState()
    val nav = rememberNavigator()
    val drafts = remember(auth?.userId) { vm.drafts(auth?.userId ?: LocalStore.GUEST) }
    val snackbar = remember { SnackbarHostState() }
    var sharedTextHandled by rememberSaveable { mutableStateOf(false) }

    var showIntro by rememberSaveable { mutableStateOf(showIntroInitially) }
    if (showIntro) {
        OnboardingScreen {
            showIntro = false
            onIntroFinished()
        }
        return
    }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.dismissMessage()
        }
    }
    LaunchedEffect(importedResume) {
        importedResume?.let {
            nav.sheet = Sheet.ResumeEditor(it.copy(id = "import-${UUID.randomUUID()}"))
            vm.consumeImportedResume()
        }
    }
    LaunchedEffect(sharedText, auth) {
        if (!sharedText.isNullOrBlank() && !sharedTextHandled) {
            sharedTextHandled = true
            nav.sheet = if (auth == null) Sheet.Login else Sheet.NewJob(seed = sharedText)
        }
    }
    BackHandler(enabled = nav.screen != null) { nav.closeScreen() }

    val showFloatingDock = nav.screen !is Screen.Interview
    val colors = MaterialTheme.colorScheme
    val extra = OfferTokens.colors

    Surface(Modifier.fillMaxSize(), color = colors.surface, contentColor = colors.onSurface) {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                    .imePadding()
            ) {
                if (busy) {
                    LinearProgressIndicator(
                        Modifier.fillMaxWidth(),
                        color = colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }
                if (retryAvailable) {
                    RetryBanner(vm::retryAi)
                }
                CurrentPage(
                    vm,
                    nav,
                    state,
                    catalog,
                    auth,
                    busy,
                    drafts,
                    snackbar,
                    Modifier.weight(1f).fillMaxWidth(),
                    dynamicColor,
                    onDynamicColorChange,
                    themeMode,
                    onThemeModeChange,
                    allowServerEdit,
                    onShowIntro = { showIntro = true },
                )
            }

            if (showFloatingDock) {
                FloatingCapsuleDock(
                    current = nav.tab,
                    onSelect = nav::openTab,
                    modifier =
                        Modifier.align(Alignment.BottomCenter)
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }

            SnackbarHost(
                hostState = snackbar,
                modifier =
                    Modifier.align(Alignment.BottomCenter)
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
                        )
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = if (showFloatingDock) 84.dp else 16.dp,
                        ),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = extra.dockContainer,
                    contentColor = Color.White,
                    actionColor = extra.heroAccent,
                )
            }
        }
    }
    CurrentSheet(vm, nav, state, catalog, busy, message, drafts)
}

@Composable
private fun RetryBanner(onRetry: () -> Unit) {
    val extra = OfferTokens.colors
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = extra.warningContainer,
        contentColor = extra.onWarningContainer,
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Нет ответа от ИИ", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onRetry) {
                Text("Повторить запрос", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun FloatingCapsuleDock(
    current: Tab,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = OfferTokens.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = extra.dockContainer,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Tab.entries.forEach { tab ->
                val selected = tab == current
                val pillColor by
                    animateColorAsState(
                        if (selected) extra.dockActiveBg else Color.Transparent,
                        label = "dockBg",
                    )
                val fgColor by
                    animateColorAsState(
                        if (selected) extra.dockActiveFg else extra.dockInactiveFg,
                        label = "dockFg",
                    )
                Column(
                    modifier =
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                onSelect(tab)
                            }
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        if (selected) tab.selectedIcon else tab.icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = fgColor,
                    )
                    Text(
                        tab.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fgColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
