package ru.offer.app

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import ru.offer.core.*
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OfferUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun ready() {
        compose.waitUntil(15000) { compose.onAllNodesWithText("Работа, к которой\nхочется двигаться.").fetchSemanticsNodes().isNotEmpty() }
        compose.waitForIdle()
        val vm = ViewModelProvider(compose.activity)[OfferViewModel::class.java]
        OfferStore(vm.getApplication<Application>().filesDir).write(DemoData.create())
        vm.load()
        compose.waitUntil(10000) { vm.state.value?.jobs?.size == 3 && vm.state.value?.plan == Plan.FREE }
        compose.waitForIdle()
    }

    private fun screenshot(name: String) {
        compose.waitForIdle()
        val root = File("build/outputs/preview").apply { mkdirs() }
        compose.runOnIdle {
            val view = compose.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            File(root, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun navigationAndTestPlanPersist() {
        ready()
        screenshot("01-today")
        compose.onNodeWithText("Вакансии", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Возможности\nв одном месте.").assertExists()
        screenshot("02-jobs")
        compose.onNodeWithText("Подготовка", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Твои истории.\nУверенные ответы.").assertExists()
        screenshot("03-preparation")
        compose.onNodeWithText("Мой опыт", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Твой опыт\nимеет значение.").assertExists()
        screenshot("04-experience")
        compose.onNodeWithText("Профиль", useUnmergedTree = true).performClick()
        screenshot("05-profile")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Интенсив"))
        compose.onNodeWithText("Интенсив").performClick()
        val vm = ViewModelProvider(compose.activity)[OfferViewModel::class.java]
        val files = vm.getApplication<Application>().filesDir
        compose.waitUntil(10000) { vm.state.value?.plan == Plan.INTENSIVE }
        Assert.assertEquals(Plan.INTENSIVE, OfferStore(files).read().plan)
        screenshot("06-plans")
    }

    @Test fun vacancyValidationAndCreation() {
        ready()
        compose.onNodeWithText("Вакансии", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Добавить вакансию").performClick()
        compose.onNodeWithText("Сохранить").performClick()
        compose.onNodeWithText("Укажите должность и компанию.").assertExists()
        compose.onNodeWithText("Должность *").performTextInput("Дизайнер продукта")
        compose.onNodeWithText("Компания *").performTextInput("Моя компания")
        compose.onNodeWithText("Сохранить").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Дизайнер продукта").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Дизайнер продукта").performClick()
        compose.onNodeWithText("Отклик", useUnmergedTree = true).performClick()
        val vm = ViewModelProvider(compose.activity)[OfferViewModel::class.java]
        val files = vm.getApplication<Application>().filesDir
        compose.waitUntil(10000) { vm.state.value?.jobs?.any { it.title == "Дизайнер продукта" && it.stage == Stage.APPLIED } == true }
        val created = OfferStore(files).read().jobs.first { it.title == "Дизайнер продукта" }
        Assert.assertFalse(created.demo)
        Assert.assertEquals(Stage.APPLIED, created.stage)
        screenshot("07-vacancy")
    }
}
