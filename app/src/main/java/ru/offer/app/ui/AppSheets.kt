package ru.offer.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import ru.offer.app.data.CareerProfile
import ru.offer.app.data.CareerState
import ru.offer.app.data.Catalog
import ru.offer.app.data.DraftStore
import ru.offer.app.data.JobAction
import ru.offer.app.data.RealApplication
import ru.offer.app.data.Resume
import ru.offer.app.data.latestResumes
import ru.offer.app.ui.sheets.AuthSheet
import ru.offer.app.ui.sheets.ClarificationsSheet
import ru.offer.app.ui.sheets.DeleteAccountDialog
import ru.offer.app.ui.sheets.DirectionSheet
import ru.offer.app.ui.sheets.JobActionSheet
import ru.offer.app.ui.sheets.NewJobSheet
import ru.offer.app.ui.sheets.ProfileSheet
import ru.offer.app.ui.sheets.ResumeWizard
import ru.offer.app.ui.sheets.ServerAddressSheet

/** The open bottom sheet or dialog, wired to the ViewModel. */
@Composable
internal fun CurrentSheet(
    vm: OfferViewModel,
    nav: AppNavigator,
    state: CareerState,
    catalog: Catalog,
    busy: Boolean,
    message: String?,
    drafts: DraftStore,
) {
    fun close() {
        nav.sheet = null
        vm.dismissMessage()
    }

    when (val sheet = nav.sheet) {
        null -> Unit
        Sheet.Login ->
            AuthSheet(
                busy,
                message,
                onSubmit = { login, password, register ->
                    vm.signIn(login, password, register, onDone = ::close)
                },
                onModeChange = vm::dismissMessage,
                onClose = ::close,
            )
        Sheet.Profile ->
            ProfileSheet(
                state.profile,
                busy,
                message,
                drafts,
                onSave = { profile, onSaved ->
                    vm.saveProfile(profile) {
                        onSaved()
                        close()
                    }
                },
                onClose = ::close,
            )
        Sheet.Direction ->
            DirectionSheet(
                catalog.directions,
                busy,
                onSelect = { direction ->
                    vm.selectDirection(direction.id) {
                        close()
                        nav.openTab(Tab.Jobs)
                    }
                },
                onNotSure = {
                    vm.selectDirection("") {
                        close()
                        nav.sheet = Sheet.Profile
                    }
                },
                onClose = ::close,
            )
        is Sheet.Clarifications ->
            ClarificationsSheet(
                sheet.questions,
                busy,
                message,
                drafts,
                onSubmit = { answers, onSaved ->
                    vm.discoverDirections(answers) { report ->
                        nav.open(Screen.ReportDetails(report.id))
                        onSaved()
                        close()
                    }
                },
                onClose = ::close,
            )
        is Sheet.NewJob ->
            NewJobSheet(
                sheet.seed,
                busy,
                message,
                drafts,
                onSave = { job, onSaved ->
                    vm.saveJob(job) {
                        onSaved()
                        close()
                        nav.openTab(Tab.Jobs)
                    }
                },
                onClose = ::close,
            )
        Sheet.ServerAddress ->
            ServerAddressSheet(
                vm.serverUrl,
                busy,
                message,
                drafts,
                onSave = { url ->
                    vm.serverUrl = url
                    close()
                    vm.refresh()
                },
                onClose = ::close,
            )
        is Sheet.JobActionForm -> {
            val existing = state.applications.find { it.id == sheet.applicationId }
            JobActionSheet(
                sheet.action,
                sheet.jobId,
                existing,
                resumes = state.resumes,
                latestResumes = state.latestResumes(),
                busy = busy,
                message = message,
                drafts = drafts,
                onSubmit = { input, onSaved ->
                    if (sheet.action == JobAction.TrackApplication) {
                        val application =
                            RealApplication(
                                id = existing?.id.orEmpty(),
                                jobId = sheet.jobId,
                                resumeId = input.resume.id,
                                resumeVersion = input.resume.version,
                                stage = input.stage,
                                letter = input.letter,
                                response = input.response,
                                note = input.note,
                            )
                        vm.saveApplication(application) {
                            onSaved()
                            close()
                            nav.openTab(Tab.Applications)
                        }
                    } else {
                        vm.runJobAction(
                            sheet.action,
                            sheet.jobId,
                            input.resume,
                            input.letter,
                            input.response,
                            sheet.previousSimulationId,
                        ) { result ->
                            close()
                            if (sheet.action == JobAction.Practice) {
                                nav.open(Screen.Interview(result.id), tab = Tab.Applications)
                            } else {
                                nav.open(Screen.ReportDetails(result.id))
                            }
                            onSaved()
                        }
                    }
                },
                onWriteResume = {
                    close()
                    nav.sheet = Sheet.ResumeEditor(newResume(state.profile))
                },
                onClose = ::close,
            )
        }
        is Sheet.ResumeEditor ->
            ResumeWizard(
                sheet.resume,
                savedResumes = state.resumes,
                busy = busy,
                message = message,
                drafts = drafts,
                draftKey = sheet.draftKey,
                onSave = { resume, onSaved -> vm.saveResume(resume, onSaved) },
                onClose = {
                    close()
                    // After a new version the details page would show an outdated one.
                    if (nav.screen is Screen.ResumeDetails) nav.closeScreen()
                },
            )
        Sheet.DeleteAccount ->
            DeleteAccountDialog(
                onConfirm = {
                    nav.sheet = null
                    vm.deleteAccount()
                },
                onDismiss = { nav.sheet = null },
            )
    }
}

/** A new resume prefilled from what the user told in the profile. */
internal fun newResume(profile: CareerProfile) =
    Resume(
        name = profile.name,
        title = "Моё резюме",
        direction = profile.direction,
        summary = profile.interests,
        skills = profile.skills,
        experience = profile.experience,
    )
