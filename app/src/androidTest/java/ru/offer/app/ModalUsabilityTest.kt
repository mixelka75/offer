package ru.offer.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.graphics.Bitmap
import android.view.accessibility.AccessibilityWindowInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.offer.app.data.DraftStore
import ru.offer.app.ui.sheets.AuthSheet
import ru.offer.app.ui.sheets.Field
import ru.offer.app.ui.sheets.FormSheet
import ru.offer.app.ui.theme.OfferTheme

/** Sheets stay usable with the on-screen keyboard open. Screenshots go to `cache/qa`. */
@RunWith(AndroidJUnit4::class)
class ModalUsabilityTest {
    @get:Rule val compose = createComposeRule()

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun awaitKeyboard() {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.serviceInfo =
            automation.serviceInfo.apply {
                flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            }
        compose.waitUntil(10_000) {
            automation.windows.any { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }
        }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        val dir = File(context.cacheDir, "qa").apply { mkdirs() }
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(dir, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    @Test
    fun longFormSaveRemainsTappableWithKeyboardAtLastField() {
        val drafts = DraftStore(context.getSharedPreferences("drafts-layout-test", 0))
        drafts.clear()
        var saved = false
        compose.setContent {
            OfferTheme {
                FormSheet(
                    "Проверка формы",
                    (1..8).map { Field("field$it", "Поле $it") },
                    busy = false,
                    message = null,
                    drafts = drafts,
                    draftKey = "layout-test",
                    onClose = {},
                ) {
                    saved = true
                }
            }
        }
        compose.onNodeWithText("Сохранить").assertIsDisplayed()
        compose.onNodeWithText("Поле 8").performScrollTo().performTouchInput { click() }
        compose.onNodeWithText("Поле 8").assertIsDisplayed()
        awaitKeyboard()
        capture("profile-keyboard.png")
        compose.onNodeWithText("Сохранить").assertIsDisplayed().performTouchInput { click() }
        compose.runOnIdle {
            assertTrue("Save must receive a real tap above the keyboard/navigation bar", saved)
        }
    }

    @Test
    fun loginWrapsContentAndKeepsActionAboveKeyboard() {
        compose.setContent {
            OfferTheme {
                AuthSheet(
                    busy = false,
                    message = null,
                    onSubmit = { _, _, _ -> },
                    onModeChange = {},
                    onClose = {},
                )
            }
        }
        val top = compose.onNodeWithText("С возвращением").getUnclippedBoundsInRoot().top.value
        assertTrue("Short login should leave the underlying page visible", top > 100f)
        capture("login.png")
        compose.onNodeWithText("Логин").performTouchInput { click() }
        compose.onNodeWithText("Логин").performTextInput("layout-test")
        compose.onNodeWithText("Пароль").performScrollTo().performTouchInput { click() }
        compose.onNodeWithText("Пароль").performTextInput("test-password")
        awaitKeyboard()
        compose.onNodeWithText("Войти").assertIsDisplayed().assertIsEnabled()
        compose.onNodeWithContentDescription("Показать пароль").performClick()
        compose.onNodeWithContentDescription("Скрыть пароль").assertExists()
    }
}
