package ru.offer.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import ru.offer.app.simulator.*
import ru.offer.app.ui.OfferTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34],qualifiers="w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OfferUiTest{
 @get:Rule val compose=createComposeRule()
 private lateinit var vm:SimulatorViewModel
 private lateinit var repo:TestRepository
 class TestRepository(app:Application,val signedIn:Boolean):CareerRepository(app){
  var saved=CareerState();var aiCalls=0
  override fun readAuth()=if(signedIn)Auth("test-token","ui-test","tester")else null
  override fun saveAuth(auth:Auth?){}
  override fun request(path:String,token:String,body:JsonElement?,method:String,requestId:String?):String=when(path){
   "/v1/catalog"->WireJson.encodeToString(bundledCatalog())
   "/v1/state"->WireJson.encodeToString(saved)
   "/v1/usage"->WireJson.encodeToString(UsageInfo())
   "/v1/commands/profile"->{saved=saved.copy(revision=saved.revision+1,profile=WireJson.decodeFromJsonElement(body!!.jsonObject["profile"]!!));WireJson.encodeToString(saved)}
   "/v1/commands/resume"->{val r=WireJson.decodeFromJsonElement<Resume>(body!!.jsonObject["resume"]!!);saved=saved.copy(revision=saved.revision+1,resumes=saved.resumes+r.copy(id=r.id.ifBlank{"resume-test"},version=r.version+1));WireJson.encodeToString(saved)}
   else->{if(path.startsWith("/v1/ai"))aiCalls++;throw ApiException(503,"ИИ пока не подключён")}
  }
 }
 private fun launch(signedIn:Boolean=false){val app=ApplicationProvider.getApplicationContext<Application>();app.getSharedPreferences("drafts-ui-test",0).edit().clear().commit();repo=TestRepository(app,signedIn);vm=SimulatorViewModel(app,repo);compose.setContent{OfferTheme{SimulatorApp(vm)}};compose.waitUntil(10000){!vm.busy.value};compose.waitForIdle()}
 @Test fun guestCanExploreNonTechnicalCareersWithoutAI(){launch();compose.onNodeWithText("Не знаю, кем работать").assertExists();compose.onNodeWithText("Работы",useUnmergedTree=true).performClick();compose.onNodeWithTag("jobs-list").performScrollToNode(hasText("Сотрудник ресторана"));compose.onNodeWithText("Сотрудник ресторана").assertExists();Assert.assertEquals(0,repo.aiCalls);compose.onNodeWithText("Резюме",useUnmergedTree=true).performClick();compose.onNodeWithTag("resumes-list").performScrollToNode(hasText("Как пишут другие"));compose.onNodeWithText("Как пишут другие").assertExists();Assert.assertEquals(0,repo.aiCalls)}
 @Test fun profileDoesNotRequireProfessionOrEmployment(){launch(true);compose.onNodeWithText("Разобраться в себе").performClick();compose.onNodeWithText("Что умеешь — своими словами").performTextInput("Помогал покупателям и объяснял, как пользоваться телефоном");compose.onNodeWithText("Сохранить").assertIsDisplayed().performTouchInput{click()};compose.waitUntil(10000){repo.saved.revision==1};Assert.assertEquals("",repo.saved.profile.direction);Assert.assertTrue(repo.saved.profile.skills.contains("покупателям"));Assert.assertEquals(0,repo.aiCalls)}
 @Test fun resumeWizardPersistsDraftAndCreatesVersion(){launch(true);compose.onNodeWithText("Резюме",useUnmergedTree=true).performClick();compose.onNodeWithText("Составить резюме").performClick();compose.onNodeWithText("Название резюме *").performTextClearance();compose.onNodeWithText("Название резюме *").performTextInput("Первый отклик");compose.onNodeWithText("Закрыть").performClick();compose.onNodeWithText("Составить резюме").performClick();compose.onNodeWithText("Первый отклик").assertExists();repeat(3){compose.onNodeWithText("Дальше").assertIsDisplayed().performTouchInput{click()}};compose.onNodeWithText("Сохранить версию").assertIsDisplayed().performTouchInput{click()};compose.waitUntil(10000){repo.saved.resumes.size==1};Assert.assertEquals("Первый отклик",repo.saved.resumes.single().title);Assert.assertFalse(repo.saved.resumes.single().confirmed);Assert.assertEquals(1,repo.saved.resumes.single().version)}
 @Test fun tappingVacancyAndResumeContentsOpensDetails(){
  launch()
  compose.onNodeWithText("Работы",useUnmergedTree=true).performClick()
  compose.onNodeWithTag("jobs-list").performScrollToNode(hasText("Сотрудник ресторана"))
  compose.onNodeWithText("Сотрудник ресторана").performTouchInput{click()}
  compose.onNodeWithText("Что понадобится").assertExists()
  compose.onNodeWithText("Резюме",useUnmergedTree=true).performClick()
  compose.onNodeWithTag("resumes-list").performScrollToNode(hasText("Сотрудник ресторана · первое резюме"))
  compose.onNodeWithText("Сотрудник ресторана · первое резюме").performTouchInput{click()}
  compose.onNodeWithText("Составить своё резюме").assertExists()
 }

 @Test fun catalogEndIsReachableAndPositionSurvivesDetailAndTabChanges(){
  launch()
  val lastJob=repo.bundledCatalog().jobs.last().title
  val lastResume=repo.bundledCatalog().resumes.last().title
  compose.onNodeWithText("Работы",useUnmergedTree=true).performClick()
  compose.onNodeWithText(lastJob).assertDoesNotExist()
  compose.onNodeWithTag("jobs-list").performScrollToNode(hasText(lastJob))
  compose.onNodeWithText(lastJob).performTouchInput{click()}
  compose.onNodeWithText("Что понадобится").assertExists()
  compose.onNodeWithText("← К работам").performClick()
  compose.onNodeWithText(lastJob).assertIsDisplayed()
  compose.onNodeWithText("Резюме",useUnmergedTree=true).performClick()
  compose.onNodeWithTag("resumes-list").performScrollToNode(hasText(lastResume))
  compose.onNodeWithText(lastResume).performTouchInput{click()}
  compose.onNodeWithText("Составить своё резюме").assertExists()
  compose.onNodeWithText("Работы",useUnmergedTree=true).performClick()
  compose.onNodeWithText(lastJob).assertIsDisplayed()
  Assert.assertEquals(0,repo.aiCalls)
 }

}
