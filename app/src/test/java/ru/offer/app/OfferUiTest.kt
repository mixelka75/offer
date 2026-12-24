package ru.offer.app

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import ru.offer.app.data.Auth
import ru.offer.app.data.LocalStore
import ru.offer.app.ui.OfferApp
import ru.offer.app.ui.OfferViewModel
import ru.offer.app.ui.theme.OfferTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OfferUiTest {
    @get:Rule val compose = createComposeRule()

    private lateinit var vm: OfferViewModel
    private lateinit var api: FakeOfferApi
    private lateinit var local: LocalStore

    private fun launch(signedIn: Boolean = false, intro: Boolean = false) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        local = LocalStore(app)
        local.drafts("ui-test").clear()
        api = FakeOfferApi(local.bundledCatalog())
        val session =
            MemorySessionStore(if (signedIn) Auth("test-token", "ui-test", "tester") else null)
        vm = OfferViewModel(app, local, session, api)
        compose.setContent { OfferTheme { OfferApp(vm, showIntroInitially = intro) } }
        compose.waitUntil(10_000) { !vm.busy.value }
        compose.waitForIdle()
    }

    private fun openTab(title: String) =
        compose.onNodeWithText(title, useUnmergedTree = true).performClick()

    private fun scrollTo(listTag: String, text: String) =
        compose.onNodeWithTag(listTag).performScrollToNode(hasText(text))

    private fun tap(text: String) =
        compose.onNodeWithText(text).assertIsDisplayed().performTouchInput { click() }

    @Test
    fun introCanBeCompletedAndReplayedFromProfileWithoutSigningIn() {
        launch(intro = true)
        compose.onNodeWithText("Потренируйся перед собеседованием").assertIsDisplayed()
        tap("Дальше")
        compose.onNodeWithText("Подготовь резюме под вакансию").assertIsDisplayed()
        tap("Дальше")
        compose.onNodeWithText("Узнай, что улучшить").assertIsDisplayed()
        tap("Начать")
        openTab("Профиль")
        tap("Как работает Оффер")
        tap("Пропустить")
        compose.onNodeWithText("Как работает Оффер").assertIsDisplayed()
        assertEquals(0, api.aiCalls)
    }

    @Test
    fun guestCanExploreNonTechnicalCareersWithoutAI() {
        launch()
        compose.onNodeWithText("Не знаю, кем работать").assertExists()
        openTab("Работы")
        tap("Учебные")
        scrollTo("jobs-list", "Сотрудник ресторана")
        compose.onNodeWithText("Сотрудник ресторана").assertExists()
        openTab("Резюме")
        scrollTo("resumes-list", "Как пишут другие")
        compose.onNodeWithText("Как пишут другие").assertExists()
        assertEquals(0, api.aiCalls)
    }

    @Test
    fun guestCanOpenVacanciesFromHome() {
        launch()
        tap("Вакансии")
        tap("Учебные")
        scrollTo("jobs-list", "Сотрудник ресторана")
        compose.onNodeWithText("Сотрудник ресторана").assertIsDisplayed()
        assertEquals(0, api.aiCalls)
    }

    @Test
    fun profileDoesNotRequireProfessionOrEmployment() {
        launch(signedIn = true)
        compose.onNodeWithText("Рассказать о себе").performClick()
        compose
            .onNodeWithText("Что ты умеешь?")
            .performTextInput("Помогал покупателям и объяснял, как пользоваться телефоном")
        tap("Сохранить")
        compose.waitUntil(10_000) { api.saved.revision == 1 }
        assertEquals("", api.saved.profile.direction)
        assertTrue(api.saved.profile.skills.contains("покупателям"))
        assertEquals(0, api.aiCalls)
    }

    @Test
    fun resumeWizardPersistsDraftAndCreatesVersion() {
        launch(signedIn = true)
        openTab("Резюме")
        compose.onNodeWithText("Составить резюме").performClick()
        compose.onNodeWithText("Название резюме *").performTextClearance()
        compose.onNodeWithText("Название резюме *").performTextInput("Первый отклик")
        compose.onNodeWithText("Закрыть").performClick()

        compose.onNodeWithText("Составить резюме").performClick()
        compose.onNodeWithText("Первый отклик").assertExists()
        repeat(3) { tap("Дальше") }
        tap("Сохранить версию")

        compose.waitUntil(10_000) { api.saved.resumes.size == 1 }
        val saved = api.saved.resumes.single()
        assertEquals("Первый отклик", saved.title)
        assertFalse(saved.confirmed)
        assertEquals(1, saved.version)
    }

    @Test
    fun tappingVacancyAndResumeContentsOpensDetails() {
        launch()
        openTab("Работы")
        tap("Учебные")
        scrollTo("jobs-list", "Сотрудник ресторана")
        compose.onNodeWithText("Сотрудник ресторана").performTouchInput { click() }
        compose.onNodeWithText("Что понадобится").assertExists()

        openTab("Резюме")
        scrollTo("resumes-list", "Сотрудник ресторана · первое резюме")
        compose.onNodeWithText("Сотрудник ресторана · первое резюме").performTouchInput { click() }
        compose.onNodeWithText("Составить своё резюме").assertExists()
    }

    @Test
    fun catalogEndIsReachableAndPositionSurvivesDetailAndTabChanges() {
        launch()
        val lastJob = vm.catalog.value.jobs.last().title
        val lastResume = vm.catalog.value.resumes.last().title

        openTab("Работы")
        tap("Учебные")
        compose.onNodeWithText(lastJob).assertDoesNotExist()
        scrollTo("jobs-list", lastJob)
        compose.onNodeWithText(lastJob).performTouchInput { click() }
        compose.onNodeWithText("Что понадобится").assertExists()
        compose.onNodeWithText("← К работам").performClick()
        compose.onNodeWithText(lastJob).assertIsDisplayed()

        openTab("Резюме")
        scrollTo("resumes-list", lastResume)
        compose.onNodeWithText(lastResume).performTouchInput { click() }
        compose.onNodeWithText("Составить своё резюме").assertExists()

        openTab("Работы")
        compose.onNodeWithText(lastJob).assertIsDisplayed()
        assertEquals(0, api.aiCalls)
    }
}
