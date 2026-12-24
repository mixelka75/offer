package ru.offer.app.ui

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.offer.app.BuildConfig
import ru.offer.app.data.Auth
import ru.offer.app.data.CareerState
import ru.offer.app.data.Catalog
import ru.offer.app.data.DraftStore
import ru.offer.app.data.JobAction
import ru.offer.app.data.Report
import ru.offer.app.data.Resume
import ru.offer.app.data.Simulation
import ru.offer.app.data.Vacancy
import ru.offer.app.data.latestResumes
import ru.offer.app.ui.screens.ApplicationsScreen
import ru.offer.app.ui.screens.HomeScreen
import ru.offer.app.ui.screens.InterviewScreen
import ru.offer.app.ui.screens.JobDetailsScreen
import ru.offer.app.ui.screens.JobsScreen
import ru.offer.app.ui.screens.ProfileScreen
import ru.offer.app.ui.screens.ReportScreen
import ru.offer.app.ui.screens.ResumeDetailsScreen
import ru.offer.app.ui.screens.ResumesScreen
import ru.offer.app.ui.theme.ThemeMode

private val importMimeTypes =
    arrayOf(
        "application/pdf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "text/plain",
    )

/** What the page area shows: a details page if its target still exists, otherwise the tab. */
private sealed interface Page {
    data class Interview(val simulation: Simulation) : Page

    data class ReportDetails(val report: Report) : Page

    data class ResumeDetails(val resume: Resume) : Page

    data class JobDetails(val job: Vacancy) : Page

    data class TabRoot(val tab: Tab) : Page
}

private fun resolvePage(tab: Tab, screen: Screen?, state: CareerState, catalog: Catalog): Page {
    val details =
        when (screen) {
            is Screen.Interview ->
                state.simulations.find { it.id == screen.simulationId }?.let(Page::Interview)
            is Screen.ReportDetails ->
                state.reports.find { it.id == screen.reportId }?.let(Page::ReportDetails)
            is Screen.ResumeDetails ->
                (state.resumes + catalog.resumes)
                    .find { it.id == screen.resumeId && it.version == screen.version }
                    ?.let(Page::ResumeDetails)
            is Screen.JobDetails ->
                ((catalog.jobs + state.jobs).find { it.id == screen.jobId }
                        ?: screen.preview?.let { listing ->
                            state.jobs.find { listing.url.isNotBlank() && it.url == listing.url }
                                ?: listing
                        })
                    ?.let(Page::JobDetails)
            null -> null
        }
    return details ?: Page.TabRoot(tab)
}

/** The page area: a details page or the root of the current tab. */
@Composable
internal fun CurrentPage(
    vm: OfferViewModel,
    nav: AppNavigator,
    state: CareerState,
    catalog: Catalog,
    auth: Auth?,
    busy: Boolean,
    drafts: DraftStore,
    snackbar: SnackbarHostState,
    modifier: Modifier,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    allowServerEdit: Boolean = BuildConfig.DEBUG || BuildConfig.BUILD_TYPE == "phone",
    onShowIntro: () -> Unit,
) {
    // Catalog filters and scroll positions survive opening details and switching tabs.
    val catalogPages = rememberSaveableStateHolder()
    val jobsListState = rememberLazyListState()
    val resumesListState = rememberLazyListState()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val importFile =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            var name = "resume.txt"
            context.contentResolver
                .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) name = it.getString(0) }
            vm.importResumeFile(uri, name)
        }

    val usage by vm.usage.collectAsState()

    /** Guests are asked to sign in before anything that is saved or uses AI. */
    fun requireSignIn(action: () -> Unit) {
        if (auth == null) nav.sheet = Sheet.Login else action()
    }

    fun openSheetSignedIn(sheet: Sheet) = requireSignIn { nav.sheet = sheet }

    fun openReport(report: Report) = nav.open(Screen.ReportDetails(report.id))

    // A new key gives every page its own remembered state and scroll position.
    key(nav.tab, nav.screen) {
        when (val page = resolvePage(nav.tab, nav.screen, state, catalog)) {
            is Page.Interview -> {
                val simulation = page.simulation
                InterviewScreen(
                    simulation,
                    catalog,
                    state.completedSteps,
                    busy,
                    drafts,
                    modifier,
                    onBack = nav::closeScreen,
                    onSendAnswer = { text, onSent ->
                        vm.sendInterviewAnswer(simulation.id, text, onSent)
                    },
                    onHint = { vm.requestHint(simulation.id, ::openReport) },
                    onSelectDirection = { vm.selectDirection(it) },
                    onToggleStep = vm::toggleStep,
                    onRetry = {
                        openSheetSignedIn(
                            Sheet.JobActionForm(
                                JobAction.Practice,
                                simulation.job.id,
                                previousSimulationId = simulation.id,
                            )
                        )
                    },
                )
            }
            is Page.ReportDetails ->
                ReportScreen(
                    page.report,
                    catalog,
                    state.completedSteps,
                    modifier,
                    onBack = nav::closeScreen,
                    onSelectDirection = { vm.selectDirection(it) { nav.openTab(Tab.Home) } },
                    onToggleStep = vm::toggleStep,
                    onAnswerQuestions = { nav.sheet = Sheet.Clarifications(page.report.questions) },
                )
            is Page.ResumeDetails -> {
                val resume = page.resume
                ResumeDetailsScreen(
                    resume,
                    snackbar = snackbar,
                    versions = state.resumes.filter { it.id == resume.id },
                    busy = busy,
                    modifier = modifier,
                    onBack = nav::closeScreen,
                    onEdit = {
                        val latest = state.latestResumes().first { it.id == resume.id }
                        nav.sheet = Sheet.ResumeEditor(resume.copy(version = latest.version))
                    },
                    onReview = { vm.reviewResume(resume, ::openReport) },
                    onOpenVersion = { nav.open(Screen.ResumeDetails(resume.id, it)) },
                    onWriteOwn = {
                        openSheetSignedIn(
                            Sheet.ResumeEditor(
                                Resume(
                                    title = resume.title.substringBefore(" ·"),
                                    direction = resume.direction,
                                    name = state.profile.name,
                                    skills = state.profile.skills,
                                    experience = state.profile.experience,
                                )
                            )
                        )
                    },
                )
            }
            is Page.JobDetails -> {
                val job = page.job
                JobDetailsScreen(
                    job,
                    reports = state.reports.filter { it.jobId == job.id },
                    onSave =
                        if (job.id.startsWith("trudvsem-")) {
                            { requireSignIn { vm.saveJob(job) } }
                        } else null,
                    busy = busy,
                    modifier = modifier,
                    onBack = nav::closeScreen,
                    onAction = { openSheetSignedIn(Sheet.JobActionForm(it, job.id)) },
                    onOpenReport = ::openReport,
                )
            }
            is Page.TabRoot ->
                when (page.tab) {
                    Tab.Home ->
                        HomeScreen(
                            state,
                            catalog,
                            auth,
                            busy,
                            modifier,
                            onRefresh = vm::refresh,
                            onOpenProfile = { nav.openTab(Tab.Profile) },
                            onEditProfile = { openSheetSignedIn(Sheet.Profile) },
                            onChooseDirection = { openSheetSignedIn(Sheet.Direction) },
                            onDiscoverDirections = {
                                requireSignIn { vm.discoverDirections(onDone = ::openReport) }
                            },
                            onOpenTab = nav::openTab,
                            onOpenReport = ::openReport,
                            onToggleStep = vm::toggleStep,
                        )
                    Tab.Jobs ->
                        catalogPages.SaveableStateProvider("jobs") {
                            val results by vm.results.collectAsState()
                            JobsScreen(
                                catalog,
                                state.jobs,
                                state.profile.direction,
                                modifier,
                                jobsListState,
                                results = results,
                                onSearch = vm::searchVacancies,
                                onOpen = {
                                    nav.open(
                                        Screen.JobDetails(
                                            it.id,
                                            it.takeIf { job -> job.id.startsWith("trudvsem-") },
                                        )
                                    )
                                },
                                onAdd = { openSheetSignedIn(Sheet.NewJob()) },
                            )
                        }
                    Tab.Resumes -> {
                        val resumeDrafts by
                            produceState(
                                emptyList<Pair<String, Resume>>(),
                                drafts,
                                nav.sheet,
                                state.revision,
                            ) {
                                value = withContext(Dispatchers.IO) { drafts.resumeDrafts() }
                            }
                        catalogPages.SaveableStateProvider("resumes") {
                            ResumesScreen(
                                catalog,
                                state.resumes,
                                resumeDrafts,
                                modifier,
                                resumesListState,
                                onNew = {
                                    openSheetSignedIn(Sheet.ResumeEditor(newResume(state.profile)))
                                },
                                onImport = { requireSignIn { importFile.launch(importMimeTypes) } },
                                onOpen = { nav.open(Screen.ResumeDetails(it.id, it.version)) },
                                onContinueDraft = { draftKey, resume ->
                                    nav.sheet = Sheet.ResumeEditor(resume, draftKey)
                                },
                            )
                        }
                    }
                    Tab.Applications ->
                        ApplicationsScreen(
                            state.simulations,
                            state.applications,
                            jobs = catalog.jobs + state.jobs,
                            busy = busy,
                            modifier = modifier,
                            onOpenSimulation = { nav.open(Screen.Interview(it.id)) },
                            onFindJob = { nav.openTab(Tab.Jobs) },
                            onEditApplication = { application ->
                                nav.sheet =
                                    Sheet.JobActionForm(
                                        JobAction.TrackApplication,
                                        application.jobId,
                                        applicationId = application.id,
                                    )
                            },
                            onReviewRejection = { vm.reviewRejection(it, ::openReport) },
                        )
                    Tab.Profile ->
                        ProfileScreen(
                            auth,
                            state.profile,
                            usage,
                            canImportLegacyData = vm.legacyData != null && !state.legacyImported,
                            dynamicColor = dynamicColor,
                            themeMode = themeMode,
                            serverUrl = vm.serverUrl.takeIf { allowServerEdit },
                            modifier = modifier,
                            onSignIn = { nav.sheet = Sheet.Login },
                            onShowIntro = onShowIntro,
                            onEditProfile = { nav.sheet = Sheet.Profile },
                            onSignOut = vm::signOut,
                            onImportLegacyData = vm::importLegacyData,
                            onDeleteAccount = { nav.sheet = Sheet.DeleteAccount },
                            onDynamicColorChange = onDynamicColorChange,
                            onThemeModeChange = onThemeModeChange,
                            onEditServer = { nav.sheet = Sheet.ServerAddress },
                            onOpenPrivacyPolicy = {
                                runCatching {
                                    uriHandler.openUri("https://offer.mxl.wtf/privacy.html")
                                }
                            },
                        )
                }
        }
    }
}
