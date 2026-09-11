package ru.offer.app

import android.app.Application
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.graphics.Bitmap
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonElement
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.offer.app.simulator.*
import ru.offer.app.ui.OfferTheme

@RunWith(AndroidJUnit4::class)
class ModalUsabilityTest {
 @get:Rule val compose=createComposeRule()
 private fun awaitKeyboard(){
  val automation=InstrumentationRegistry.getInstrumentation().uiAutomation
  automation.serviceInfo=automation.serviceInfo.apply{flags=flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS}
  compose.waitUntil(10000){automation.windows.any{it.type==AccessibilityWindowInfo.TYPE_INPUT_METHOD}}
 }
 private fun capture(name:String){
  compose.waitForIdle()
  val instrumentation=InstrumentationRegistry.getInstrumentation()
  val dir=File(instrumentation.targetContext.cacheDir,"qa").apply{mkdirs()}
  instrumentation.uiAutomation.takeScreenshot().let{bitmap->File(dir,name).outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)};bitmap.recycle()}
 }
 private fun viewModel():SimulatorViewModel {
  val app=ApplicationProvider.getApplicationContext<Application>()
  val repo=object:CareerRepository(app){
   override fun readAuth():Auth?=null
   override fun saveAuth(auth:Auth?){}
   override fun request(path:String,token:String,body:JsonElement?,method:String,requestId:String?):String =
    if(path=="/v1/catalog")WireJson.encodeToString(bundledCatalog()) else throw ApiException(503,"Тест без сети")
  }
  return SimulatorViewModel(app,repo)
 }
 @Test fun longFormSaveRemainsTappableWithKeyboardAtLastField(){
  val vm=viewModel();var saved=false
  compose.setContent{OfferTheme{Form("Проверка формы",(1..8).map{Field("field$it","Поле $it")},vm,"layout-test",{},onSave={saved=true})}}
  compose.waitUntil(10000){!vm.busy.value}
  compose.onNodeWithText("Сохранить").assertIsDisplayed()
  compose.onNodeWithText("Поле 8").performScrollTo().performTouchInput{click()}
  compose.onNodeWithText("Поле 8").assertIsDisplayed();awaitKeyboard();capture("profile-keyboard.png")
  compose.onNodeWithText("Сохранить").assertIsDisplayed().performTouchInput{click()}
  compose.runOnIdle{assertTrue("Save must receive a real tap above the keyboard/navigation bar",saved)}
 }
 @Test fun loginWrapsContentAndKeepsActionAboveKeyboard(){
  val vm=viewModel()
  compose.setContent{OfferTheme{AuthSheet(vm){}}}
  compose.waitUntil(10000){!vm.busy.value}
  val top=compose.onNodeWithText("С возвращением").getUnclippedBoundsInRoot().top.value
  assertTrue("Short login should leave the underlying page visible",top>100f);capture("login.png")
  compose.onNodeWithText("Логин").performTouchInput{click()}
  compose.onNodeWithText("Логин").performTextInput("layout-test")
  compose.onNodeWithText("Пароль").performScrollTo().performTouchInput{click()}
  compose.onNodeWithText("Пароль").performTextInput("test-password");awaitKeyboard()
  compose.onNodeWithText("Войти").assertIsDisplayed().assertIsEnabled()
  compose.onNodeWithContentDescription("Показать пароль").performClick()
  compose.onNodeWithContentDescription("Скрыть пароль").assertExists()
 }
}
