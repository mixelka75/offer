package ru.offer.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import ru.offer.app.data.JobAction
import ru.offer.app.data.Resume
import ru.offer.app.data.Vacancy
import ru.offer.app.data.WireJson

/** Bottom navigation tabs. */
enum class Tab(val title: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    Home("Мой путь", Icons.Outlined.Explore, Icons.Filled.Explore),
    Jobs("Работы", Icons.Outlined.WorkOutline, Icons.Filled.Work),
    Resumes("Резюме", Icons.Outlined.Description, Icons.Filled.Description),
    Applications("Отклики", Icons.Outlined.Forum, Icons.Filled.Forum),
    Profile("Профиль", Icons.Outlined.PersonOutline, Icons.Filled.Person),
}

/** A details page shown over the current tab. Back returns to the tab. */
@Serializable
sealed interface Screen {
    @Serializable data class JobDetails(val jobId: String, val preview: Vacancy? = null) : Screen

    @Serializable data class ResumeDetails(val resumeId: String, val version: Int) : Screen

    @Serializable data class ReportDetails(val reportId: String) : Screen

    @Serializable data class Interview(val simulationId: String) : Screen
}

/** A bottom sheet or dialog on top of everything. */
@Serializable
sealed interface Sheet {
    @Serializable data object Login : Sheet

    @Serializable data object Profile : Sheet

    @Serializable data object Direction : Sheet

    @Serializable data class Clarifications(val questions: List<String>) : Sheet

    /** [seed] is text shared from another app: a vacancy description or a link to it. */
    @Serializable data class NewJob(val seed: String = "") : Sheet

    @Serializable data object ServerAddress : Sheet

    /** Choose a resume for [action] on a vacancy; [applicationId] edits an existing one. */
    @Serializable
    data class JobActionForm(
        val action: JobAction,
        val jobId: String,
        val applicationId: String? = null,
        val previousSimulationId: String = "",
    ) : Sheet

    /** Resume wizard. [draftKey] continues a draft saved on the device. */
    @Serializable data class ResumeEditor(val resume: Resume, val draftKey: String? = null) : Sheet

    @Serializable data object DeleteAccount : Sheet
}

/** Where the user is: a tab, maybe a details page over it, maybe a sheet on top. */
@Stable
class AppNavigator(
    tabState: MutableState<Tab>,
    screenState: MutableState<Screen?>,
    sheetState: MutableState<Sheet?>,
) {
    var tab by tabState
        private set

    var screen by screenState

    var sheet by sheetState

    /** Switches the tab and closes any details page. */
    fun openTab(target: Tab) {
        tab = target
        screen = null
    }

    /** Opens a details page on top of [tab], replacing the current one. */
    fun open(target: Screen, tab: Tab = this.tab) {
        this.tab = tab
        screen = target
    }

    fun closeScreen() {
        screen = null
    }
}

/** Navigation state that survives rotation and process death. */
@Composable
fun rememberNavigator(): AppNavigator {
    val tab = rememberSaveable { mutableStateOf(Tab.Home) }
    val screen =
        rememberSaveable(stateSaver = jsonSaver<Screen?>()) { mutableStateOf<Screen?>(null) }
    val sheet = rememberSaveable(stateSaver = jsonSaver<Sheet?>()) { mutableStateOf<Sheet?>(null) }
    return remember { AppNavigator(tab, screen, sheet) }
}

private inline fun <reified T> jsonSaver(): Saver<T, String> =
    Saver(save = { WireJson.encodeToString<T>(it) }, restore = { WireJson.decodeFromString<T>(it) })
