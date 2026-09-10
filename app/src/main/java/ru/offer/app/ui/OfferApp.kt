package ru.offer.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.offer.app.OfferViewModel
import ru.offer.core.*

@Composable
fun OfferApp(vm: OfferViewModel, sharedText: String? = null) {
    val state by vm.state.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val loadError by vm.loadError.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var jobId by rememberSaveable { mutableStateOf<String?>(null) }
    var interviewJobId by rememberSaveable { mutableStateOf<String?>(null) }
    var sessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var jobEditor by rememberSaveable { mutableStateOf(false) }
    var editingJobId by rememberSaveable { mutableStateOf<String?>(null) }
    var factEditor by rememberSaveable { mutableStateOf(false) }
    var editingFactId by rememberSaveable { mutableStateOf<String?>(null) }
    var profileEditor by rememberSaveable { mutableStateOf(false) }
    var sharedConsumed by rememberSaveable { mutableStateOf(false) }
    var pendingShared by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); vm.dismissMessage() } }
    LaunchedEffect(state, sharedText) {
        if (state != null && !sharedText.isNullOrBlank() && !sharedConsumed) {
            tab = 1; editingJobId = null; jobEditor = true; pendingShared = sharedText; sharedConsumed = true
        }
    }
    LaunchedEffect(state?.sessions, interviewJobId) {
        interviewJobId?.let { id -> state?.sessions?.firstOrNull { it.jobId == id && !it.finished }?.let { sessionId = it.id; interviewJobId = null } }
    }
    BackHandler(enabled = jobId != null || sessionId != null) { if (sessionId != null) sessionId = null else jobId = null }
    fun openJob(id: String) { jobId = id }
    fun addJob() { editingJobId = null; pendingShared = null; jobEditor = true }
    fun train(id: String) { interviewJobId = id; vm.startInterview(id) }

    Scaffold(
        containerColor = Paper,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(29.dp).clip(RoundedCornerShape(9.dp)).background(Lime), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.NorthEast, null, Modifier.size(20.dp)) }
                Spacer(Modifier.width(8.dp))
                Text("оффер", fontWeight = FontWeight.Bold, fontSize = 25.sp, letterSpacing = (-1).sp)
                Spacer(Modifier.weight(1f))
                if (state?.demo == true) Pill("ДЕМО", Line)
                Spacer(Modifier.width(8.dp))
                FilledTonalIconButton(onClick = { tab = 4; jobId = null; sessionId = null }, modifier = Modifier.size(34.dp), colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Ink, contentColor = White)) {
                    Text(state?.profile?.name?.take(1)?.uppercase()?.ifBlank { "Я" } ?: "Я", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = Line)
                NavigationBar(containerColor = Paper, tonalElevation = 0.dp) {
                    val names = listOf("Сегодня", "Вакансии", "Подготовка", "Мой опыт", "Профиль")
                    val icons = listOf(Icons.Outlined.GridView, Icons.Outlined.WorkOutline, Icons.Outlined.Forum, Icons.Outlined.AutoAwesome, Icons.Outlined.PersonOutline)
                    names.forEachIndexed { index, title ->
                        NavigationBarItem(selected = tab == index, onClick = { tab = index; jobId = null; sessionId = null }, icon = { Icon(icons[index], title, Modifier.size(21.dp)) }, label = { Text(title, fontSize = 10.sp, maxLines = 1) }, colors = NavigationBarItemDefaults.colors(indicatorColor = Lime, selectedIconColor = Ink, selectedTextColor = Ink, unselectedIconColor = Muted, unselectedTextColor = Muted))
                    }
                }
            }
        }
    ) { padding ->
        val current = state
        if (current == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                if (loadError) Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Не удалось открыть данные", style = MaterialTheme.typography.titleLarge)
                    Text("Сохранённый файл остался на устройстве. Попробуйте открыть его ещё раз.")
                    Button(onClick = vm::load) { Text("Повторить") }
                } else CircularProgressIndicator()
            }
        } else Box(Modifier.padding(padding).fillMaxSize()) {
            val job = current.jobs.find { it.id == jobId }
            val session = current.sessions.find { it.id == sessionId }
            when {
                session != null -> InterviewScreen(session, busy, onBack = { sessionId = null }, onAnswer = { vm.answer(session.id, it) })
                job != null -> JobDetailScreen(job, current.analyses[job.id], current, busy, onBack = { jobId = null }, onEdit = { editingJobId = job.id; jobEditor = true }, onDelete = { vm.deleteJob(job.id); jobId = null }, onStage = { vm.changeStage(job.id, it) }, onAnalyze = { vm.analyze(job.id) }, onTrain = { train(job.id) }, onPlans = { jobId = null; tab = 4 })
                tab == 0 -> TodayScreen(current, onJob = ::openJob, onJobs = { tab = 1 }, onTrain = ::train, onAddJob = ::addJob, onExperience = { tab = 3 }, onProfile = { profileEditor = true })
                tab == 1 -> JobsScreen(current, onJob = ::openJob, onAdd = ::addJob)
                tab == 2 -> PreparationScreen(current, onTrain = ::train, onSession = { sessionId = it }, onAdd = ::addJob, onPlans = { tab = 4 })
                tab == 3 -> ExperienceScreen(current, onAdd = { editingFactId = null; factEditor = true }, onEdit = { editingFactId = it; factEditor = true }, onConfirm = vm::confirmFact, onDelete = vm::deleteFact)
                else -> ProfileScreen(current, onEdit = { profileEditor = true }, onPlan = vm::changePlan, onResetUsage = vm::resetUsage, onReset = vm::reset)
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter), color = Forest, trackColor = Lime)
        }
    }
    state?.let { current ->
        if (jobEditor) JobEditor(current.jobs.find { it.id == editingJobId }, initialText = pendingShared.orEmpty(), onDismiss = { jobEditor = false; pendingShared = null }, onSave = { vm.saveJob(it); jobEditor = false; pendingShared = null })
        if (factEditor) FactEditor(current.facts.find { it.id == editingFactId }, onDismiss = { factEditor = false }, onSave = { vm.saveFact(it); factEditor = false })
        if (profileEditor) ProfileEditor(current.profile, current.demo, onDismiss = { profileEditor = false }, onSave = { vm.saveProfile(it); profileEditor = false })
    }
}
