package ru.offer.app.simulator

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.provider.OpenableColumns
import kotlinx.serialization.json.*
import ru.offer.app.ui.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable fun SimulatorApp(vm:SimulatorViewModel,sharedText:String?=null,dynamicColor:Boolean=true,onDynamicColor:(Boolean)->Unit={}){
 val retryAvailable by vm.retryAvailable.collectAsState()
 val state by vm.state.collectAsState();val catalog by vm.catalog.collectAsState();val auth by vm.auth.collectAsState();val busy by vm.busy.collectAsState();val message by vm.message.collectAsState();val usage by vm.usage.collectAsState();val imported by vm.imported.collectAsState()
 var tab by rememberSaveable{mutableIntStateOf(0)};var editor by rememberSaveable{mutableStateOf<String?>(null)}
 var jobId by rememberSaveable{mutableStateOf<String?>(null)};var sessionId by rememberSaveable{mutableStateOf<String?>(null)}
 var resumeId by rememberSaveable{mutableStateOf<String?>(null)};var resumeVersion by rememberSaveable{mutableIntStateOf(0)}
 var reportId by rememberSaveable{mutableStateOf<String?>(null)};var resumeEdit by remember{mutableStateOf<Resume?>(null)};var editDraftKey by remember{mutableStateOf<String?>(null)}
 var actionKind by rememberSaveable{mutableStateOf("compare")};var previousId by rememberSaveable{mutableStateOf("")}
 var applicationId by rememberSaveable{mutableStateOf<String?>(null)};var confirmDelete by remember{mutableStateOf(false)}
 var consumedShare by rememberSaveable{mutableStateOf(false)};var seedText by rememberSaveable{mutableStateOf("")}
 val context=LocalContext.current;val snackbar=remember{SnackbarHostState()}
 val sim=state.simulations.find{it.id==sessionId};val report=state.reports.find{it.id==reportId}
 fun requireAuth(action:()->Unit){if(auth==null)editor="login" else action()}
 fun closeDetail(){sessionId=null;jobId=null;resumeId=null;reportId=null}
 fun newResume(){requireAuth{resumeEdit=Resume(name=state.profile.name,title="Моё резюме",direction=state.profile.direction,summary=state.profile.interests,skills=state.profile.skills,experience=state.profile.experience)}}
 fun selectAction(kind:String){requireAuth{actionKind=kind;editor="selectResume"}}
 LaunchedEffect(message){message?.let{snackbar.showSnackbar(it);vm.dismiss()}}
 LaunchedEffect(imported){imported?.let{resumeEdit=it.copy(id="import-"+java.util.UUID.randomUUID());vm.consumeImport()}}
 LaunchedEffect(sharedText,auth){if(!sharedText.isNullOrBlank()&&!consumedShare){seedText=sharedText;consumedShare=true;requireAuth{editor="job"}}}
 BackHandler(enabled=jobId!=null||sessionId!=null||resumeId!=null||reportId!=null){closeDetail()}
 val catalogPages=rememberSaveableStateHolder()
 val jobsScroll=rememberLazyListState();val resumesScroll=rememberLazyListState()
 val pageScroll=key(tab,jobId,sessionId,resumeId,resumeVersion,reportId){rememberScrollState()}
 LaunchedEffect(sim?.messages?.size){if(sim!=null){withFrameNanos{};pageScroll.animateScrollTo(pageScroll.maxValue)}}
 val importFile=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->if(uri!=null){var name="resume.txt";context.contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use{if(it.moveToFirst())name=it.getString(0)};vm.upload(uri,name)}}
 val colors = MaterialTheme.colorScheme
 val names = listOf("Мой путь", "Работы", "Резюме", "Отклики", "Профиль")
 val icons = listOf(Icons.Outlined.Explore, Icons.Outlined.WorkOutline, Icons.Outlined.Description, Icons.Outlined.Forum, Icons.Outlined.PersonOutline)
 val selectedIcons = listOf(Icons.Filled.Explore, Icons.Filled.Work, Icons.Filled.Description, Icons.Filled.Forum, Icons.Filled.Person)
 var menuOpen by remember { mutableStateOf(false) }
 Scaffold(containerColor=colors.surface,snackbarHost={SnackbarHost(snackbar)},topBar={
  Column {
   TopAppBar(title={
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
     Surface(shape=RoundedCornerShape(14.dp),color=colors.primaryContainer,contentColor=colors.onPrimaryContainer) {
      Icon(Icons.Outlined.NorthEast,null,Modifier.padding(9.dp).size(21.dp))
     }
     Text("оффер",fontSize=24.sp,fontWeight=FontWeight.Medium,letterSpacing=(-.8).sp)
    }
   },actions={
    FilledTonalIconButton(onClick={tab=4;closeDetail()},modifier=Modifier.size(40.dp)) {
     if(auth==null)Icon(Icons.Outlined.PersonOutline,"Войти")
     else Text(auth!!.login.take(1).uppercase(),style=MaterialTheme.typography.titleMedium)
    }
    Box {
     IconButton(onClick={menuOpen=true}){Icon(Icons.Outlined.MoreVert,"Ещё")}
     DropdownMenu(expanded=menuOpen,onDismissRequest={menuOpen=false}) {
      DropdownMenuItem(text={Text("Обновить данные")},leadingIcon={Icon(Icons.Outlined.Refresh,null)},enabled=!busy,onClick={menuOpen=false;vm.refresh()})
     }
    }
   },colors=TopAppBarDefaults.topAppBarColors(containerColor=colors.surface))
   if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
   if(retryAvailable)TextButton(onClick=vm::retryAi){Text("Новая попытка последнего ИИ-запроса")}
  }
 },bottomBar={
  NavigationBar(containerColor=colors.surfaceContainer,tonalElevation=0.dp) {
   names.forEachIndexed { i,name ->
    NavigationBarItem(selected=tab==i,onClick={tab=i;closeDetail()},
     icon={Icon(if(tab==i)selectedIcons[i] else icons[i],null,Modifier.size(24.dp))},
     label={Text(name,style=MaterialTheme.typography.labelMedium,maxLines=1)},
     colors=NavigationBarItemDefaults.colors(indicatorColor=colors.secondaryContainer))
   }
  }
 }){padding->
  key(tab,jobId,sessionId,resumeId,resumeVersion,reportId){
  val pageModifier=Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
  val isCatalog=(jobId==null||(catalog.jobs+state.jobs).none{it.id==jobId})&&
   (sessionId==null||state.simulations.none{it.id==sessionId})&&
   (resumeId==null||(state.resumes+catalog.resumes).none{it.id==resumeId&&it.version==resumeVersion})&&
   (reportId==null||state.reports.none{it.id==reportId})
  if(isCatalog&&tab==1){
   catalogPages.SaveableStateProvider("jobs"){
    JobsCatalog(catalog,state.jobs,state.profile.direction,pageModifier,listState=jobsScroll,onOpen={jobId=it.id},onAdd={requireAuth{seedText="";editor="job"}})
   }
  }else if(isCatalog&&tab==2){
   val drafts by key(auth?.userId){produceState<List<Pair<String,Resume>>>(emptyList(),resumeEdit,state.revision){
    value=withContext(Dispatchers.IO){vm.repo.resumeDrafts(auth?.userId?:"guest")}
   }}
   catalogPages.SaveableStateProvider("resumes"){
    ResumesCatalog(catalog,state.resumes,drafts,pageModifier,listState=resumesScroll,onNew=::newResume,
     onImport={requireAuth{importFile.launch(arrayOf("application/pdf","application/vnd.openxmlformats-officedocument.wordprocessingml.document","text/plain"))}},
     onOpen={resumeId=it.id;resumeVersion=it.version},onDraft={k,r->editDraftKey=k;resumeEdit=r})
   }
  }else Column(pageModifier.verticalScroll(pageScroll).padding(20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){
   // Resolve selections where the page is rendered, so navigation invalidates this scope.
   val jobs=catalog.jobs+state.jobs
   val job=jobs.find{it.id==jobId}
   val sim=state.simulations.find{it.id==sessionId}
   val report=state.reports.find{it.id==reportId}
   val resume=(state.resumes+catalog.resumes).find{it.id==resumeId&&it.version==resumeVersion}
   if(sim!=null){
    TextButton(onClick={sessionId=null}){Text("← К откликам")};PageTitle("Учебное собеседование",sim.job.title,sim.job.company);Pill(if(sim.finished)"Завершено" else "Ответов: ${sim.messages.count{it.role=="user"}} / 5–10",MaterialTheme.colorScheme.secondaryContainer)
    Text("Это симуляция. Сообщения не отправляются настоящему работодателю.",color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
    sim.messages.forEach{m->ChatBubble(m)}
    if(!sim.finished){
     val owner=auth?.userId?:"guest";val key="answer-${sim.id}";var answer by remember(sim.id,sim.messages.size){mutableStateOf(vm.repo.draft(owner,key).orEmpty())}
     OutlinedTextField(answer,{answer=it;vm.repo.draft(owner,key,it)},label={Text("Ответ HR")},modifier=Modifier.fillMaxWidth(),minLines=3,maxLines=8)
     PrimaryButton("Отправить ответ",Modifier.fillMaxWidth(),enabled=!busy&&answer.isNotBlank(),onClick={vm.ai("message",buildJsonObject{put("sessionId",sim.id);put("text",answer)}){vm.repo.draft(owner,key,null);answer=""}})
     TextButton(onClick={vm.ai("hint",buildJsonObject{put("sessionId",sim.id)}){reportId=it.id;sessionId=null}},enabled=!busy){Text("Нужна подсказка")}
    }else{sim.report?.let{ReportContent(it,catalog,onSelect={d->vm.profile(state.profile.copy(direction=d))},onStep=vm::step,done=state.completedSteps)};PrimaryButton("Попробовать ещё раз",Modifier.fillMaxWidth(),enabled=!busy,onClick={jobId=sim.job.id;previousId=sim.id;selectAction("start")})}
   }else if(report!=null){TextButton(onClick={reportId=null}){Text("← Назад")};ReportContent(report,catalog,onSelect={d->vm.profile(state.profile.copy(direction=d)){tab=0;reportId=null}},onStep=vm::step,done=state.completedSteps);if(report.questions.isNotEmpty())PrimaryButton("Ответить на вопросы",Modifier.fillMaxWidth(),onClick={editor="clarifications"})
   }else if(resume!=null){
    TextButton(onClick={resumeId=null}){Text("← К резюме")};PageTitle(if(resume.id.startsWith("example-"))"Учебный пример" else "Версия ${resume.version}",resume.title)
    if(resume.id.startsWith("example-"))InfoNote("Вымышленный кандидат. Пример показывает структуру; его опыт нельзя выдавать за свой.")
    OfferCard{Text(resume.asText())}
    if(!resume.id.startsWith("example-")){PrimaryButton("Редактировать новую версию",Modifier.fillMaxWidth(),onClick={val latest=state.latestResumes().find{it.id==resume.id}!!;resumeEdit=resume.copy(version=latest.version)});PrimaryButton("Разобрать резюме с ИИ",Modifier.fillMaxWidth(),enabled=!busy,onClick={vm.ai("resume",buildJsonObject{put("resumeId",resume.id);put("resumeVersion",resume.version)}){reportId=it.id;resumeId=null}});Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick={shareResume(context,resume,true)}){Text("PDF")};OutlinedButton(onClick={shareResume(context,resume,false)}){Text("Текст")}};SectionTitle("История версий");state.resumes.filter{it.id==resume.id}.sortedByDescending{it.version}.forEach{v->TextButton(onClick={resumeVersion=v.version}){Text("Версия ${v.version} · ${v.title}")}}}else PrimaryButton("Составить своё резюме",Modifier.fillMaxWidth(),onClick={requireAuth{resumeEdit=Resume(title=resume.title.substringBefore(" ·"),direction=resume.direction,name=state.profile.name,skills=state.profile.skills,experience=state.profile.experience)}})
   }else if(job!=null){
    TextButton(onClick={jobId=null}){Text("← К работам")};PageTitle(job.company,job.title);Pill(if(job.educational)"Учебная вакансия" else "Добавлена тобой",MaterialTheme.colorScheme.secondaryContainer);Text("${job.experience} · ${job.format}",color=MaterialTheme.colorScheme.onSurfaceVariant);Text(job.salary);Text(job.description);SectionTitle("Что понадобится");job.requirements.forEach{Text("• $it")};if(job.url.isNotEmpty())Text(job.url,color=MaterialTheme.colorScheme.primary)
    PrimaryButton("Чего мне не хватает?",Modifier.fillMaxWidth(),enabled=!busy,onClick={selectAction("compare")})
    PrimaryButton("Пробный отклик и HR",Modifier.fillMaxWidth(),enabled=!busy,onClick={previousId="";selectAction("start")})
    OutlinedButton(onClick={selectAction("rejection")}){Text("Разобрать настоящий отказ")}
    if(!job.educational)OutlinedButton(onClick={applicationId=null;selectAction("application")}){Text("Сохранить реальный отклик")}
    val reports=state.reports.filter{it.jobId==job.id};if(reports.isNotEmpty()){SectionTitle("Сохранённые разборы");reports.reversed().forEach{r->TextButton(onClick={reportId=r.id;jobId=null}){Text(reportTitle(r.kind)+" · "+r.summary.take(60))}}}
   }else when(tab){
    0->{
     JourneyIntro()
     if(state.profile.skills.isBlank()&&state.profile.experience.isBlank()){
      PathChoice("Не знаю, кем работать", "Начни с того, что умеешь и любишь. Опыт работы не обязателен.", "Разобраться в себе", Icons.Outlined.AutoAwesome, true) { requireAuth { editor="profile" } }
      PathChoice("Уже выбрал направление", "Изучи требования, подготовь резюме и попробуй пройти отбор.", "Выбрать направление", Icons.Outlined.NearMe, false) { requireAuth { editor="direction" } }
     }else{
      OfferCard(color=MaterialTheme.colorScheme.primaryContainer){Text(state.profile.name.ifBlank{"Твой профиль"},style=MaterialTheme.typography.titleLarge);Text(state.profile.skills.ifBlank{state.profile.experience});Text("Направление: "+(catalog.directions.find{it.id==state.profile.direction}?.title?:state.profile.direction.ifBlank{"пока выбираю"}));PrimaryButton("Подобрать направления с ИИ",Modifier.fillMaxWidth(),enabled=!busy,onClick={requireAuth{vm.ai("discovery"){reportId=it.id}}});TextButton(onClick={editor="profile"},colors=ButtonDefaults.textButtonColors(contentColor=colors.onPrimaryContainer)){Text("Дополнить навыки и пожелания")}}
      OutlinedButton(onClick={editor="direction"}){Text("Выбрать / изменить направление")}
     }
     SectionTitle("Попробуй весь путь")
     JourneySteps { i -> tab=i+1 }
     val recommendations=state.reports.lastOrNull{it.kind=="discovery"};recommendations?.let{TextButton(onClick={reportId=it.id}){Text("Мои рекомендации по профессиям")}}
     val steps=state.reports.flatMap{it.steps}.distinct();if(steps.isNotEmpty()){SectionTitle("Мои следующие шаги");steps.forEach{step->Row(verticalAlignment=Alignment.CenterVertically){Checkbox(step in state.completedSteps,{vm.step(step)},enabled=!busy);Text(step,Modifier.weight(1f))}}}
     if(state.reports.isNotEmpty()){SectionTitle("Последние разборы");state.reports.takeLast(3).reversed().forEach{r->TextButton(onClick={reportId=r.id}){Text(reportTitle(r.kind)+" · "+r.summary.take(70))}}}
    }
    3->{
     PageTitle("Практика даёт уверенность","Твои отклики","Пробуй, получай обратную связь и улучшай следующую попытку.")
     var real by rememberSaveable{mutableStateOf(false)};ApplicationTabs(real){real=it}
     if(!real){if(state.simulations.isEmpty())EmptyState("Первый отклик без риска","Выбери работу и своё резюме. HR проведёт учебное собеседование в чате.","Выбрать работу",onAction={tab=1});state.simulations.reversed().forEach{s->OfferCard(onClick={sessionId=s.id}){Text(s.job.title,style=MaterialTheme.typography.titleLarge);Text(s.job.company);Pill(if(s.finished)"Есть разбор" else "Продолжить беседу",if(s.finished)MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer);Text("Резюме: ${s.resume.title} · версия ${s.resume.version}");if(s.previousId.isNotBlank())Text("Повторная попытка",color=MaterialTheme.colorScheme.primary)}}}else{
      if(state.applications.isEmpty())InfoNote("Добавь настоящую вакансию в «Работы» и сохрани отклик. Автоматической отправки работодателю нет.")
      state.applications.reversed().forEach{a->OfferCard{Text(jobs.find{it.id==a.jobId}?.title?:"Вакансия",style=MaterialTheme.typography.titleLarge);Pill(a.stage,MaterialTheme.colorScheme.secondaryContainer);Text(a.note);Text(a.response.ifBlank{"Ответ работодателя не добавлен"});TextButton(onClick={applicationId=a.id;jobId=a.jobId;actionKind="application";editor="selectResume"}){Text("Изменить этап / добавить ответ")};TextButton(onClick={vm.ai("rejection",buildJsonObject{put("jobId",a.jobId);put("resumeId",a.resumeId);put("resumeVersion",a.resumeVersion);put("letter",a.letter);put("response",a.response)}){reportId=it.id}},enabled=!busy){Text("Разобрать отказ")}}}
     }
    }
    else->{
     PageTitle("Твоя точка опоры","Профиль")
     if(auth==null){InfoNote("Каталог и примеры доступны без входа. Аккаунт нужен для сохранения прогресса и ИИ.");PrimaryButton("Войти или зарегистрироваться",Modifier.fillMaxWidth(),onClick={editor="login"})}else{
      OfferCard{Text(auth!!.login,style=MaterialTheme.typography.titleLarge);TextButton(onClick={editor="profile"}){Text("Навыки, опыт и пожелания")};TextButton(onClick={vm.logout()}){Text("Выйти")}}
      OfferCard{SectionTitle("Использование ИИ");Text("Сегодня: ${usage.dailyRequests} из ${usage.dailyLimit} запросов");Text("Твой месячный расход: $${"%.4f".format(usage.userSpent)} / $${usage.userLimit}");Text(if(usage.configured)"ИИ подключён" else "Ключ ИИ пока не настроен на сервере",color=MaterialTheme.colorScheme.onSurfaceVariant);Text("Общий бюджет приложения: $${usage.globalLimit} в месяц. Платежей и списаний с пользователя нет.",style=MaterialTheme.typography.bodySmall)}
      if(vm.legacy!=null&&!state.legacyImported)OfferCard{Text("Найдены данные старой версии");Text("Перенесём твой профиль, текст резюме и вакансии. Исходный локальный файл сохранится.");PrimaryButton("Перенести мои данные",Modifier.fillMaxWidth(),onClick=vm::migrate)}
      TextButton(onClick={confirmDelete=true}){Text("Удалить аккаунт и данные",color=MaterialTheme.colorScheme.error)}
     }
     OfferCard {
      Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
       Icon(Icons.Outlined.Palette,null,tint=colors.primary)
       Column(Modifier.weight(1f)) { Text("Цвета из обоев",style=MaterialTheme.typography.titleMedium);Text("Material You · Android 12+",style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant) }
       Switch(checked=dynamicColor,onCheckedChange=onDynamicColor,enabled=android.os.Build.VERSION.SDK_INT>=31,modifier=Modifier.semantics{contentDescription="Цвета из обоев"})
      }
      Text("Светлая и тёмная темы меняются вместе с настройками устройства.",style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant)
     }
     InfoNote("ИИ получает сведения для выбранного разбора через OpenRouter. Контактные поля резюме не отправляются. Результаты — рекомендации, а не решение настоящего работодателя.")
     if(ru.offer.app.BuildConfig.DEBUG||ru.offer.app.BuildConfig.BUILD_TYPE=="phone"){TextButton(onClick={editor="server"}){Text("Адрес сервера для тестирования")};Text(vm.repo.server,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)}
     Text("ОФФЕР · 0.2\nСимулятор поиска работы",color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
   }
  }
 }
 }
 val owner=auth?.userId?:"guest"
 fun closeEditor(){editor=null;vm.dismiss()}
 when(editor){
  "login"->AuthSheet(vm,::closeEditor)
  "profile"->Form("Что тебе подходит",listOf(Field("name","Как тебя зовут?",state.profile.name,false),Field("skills","Что умеешь — своими словами",state.profile.skills),Field("experience","Работа, учёба, проекты, помощь другим",state.profile.experience),Field("interests","Какие задачи нравятся?",state.profile.interests),Field("city","Город",state.profile.city,false),Field("schedule","График и формат работы",state.profile.schedule,false),Field("salary","Ожидания по зарплате",state.profile.salary,false),Field("learning","Чему и сколько готов учиться?",state.profile.learning)),vm,"profile",::closeEditor,note="Профессия и опыт работы необязательны. Достаточно рассказать, что тебе уже доводилось делать."){v->vm.profile(state.profile.copy(name=v["name"].orEmpty(),skills=v["skills"].orEmpty(),experience=v["experience"].orEmpty(),interests=v["interests"].orEmpty(),city=v["city"].orEmpty(),schedule=v["schedule"].orEmpty(),salary=v["salary"].orEmpty(),learning=v["learning"].orEmpty())){vm.repo.draft(owner,"profile",null);closeEditor()}}
  "direction"->FullDialog("Выбери направление",busy,::closeEditor){catalog.directions.forEach{d->OfferCard(enabled=!busy,onClick={vm.profile(state.profile.copy(direction=d.id)){closeEditor();tab=1}}){Text(d.title,style=MaterialTheme.typography.titleLarge);Text(d.description)}};OutlinedButton(onClick={vm.profile(state.profile.copy(direction="")){closeEditor();editor="profile"}}){Text("Пока не знаю — расскажу о себе")}}
  "clarifications"->{val qs=report?.questions?:state.reports.lastOrNull{it.kind=="discovery"}?.questions.orEmpty();Form("Немного уточнений",qs.mapIndexed{i,q->Field("q$i",q)},vm,"clarifications",::closeEditor,button="Подобрать направления"){v->vm.ai("discovery",buildJsonObject{put("text",qs.mapIndexed{i,q->"$q\n${v["q$i"].orEmpty()}"}.joinToString("\n\n"))}){reportId=it.id;vm.repo.draft(owner,"clarifications",null);closeEditor()}}}
  "job"->Form("Твоя вакансия",listOf(Field("title","Должность *","",false),Field("company","Компания","",false),Field("description","Описание вакансии *",if(seedText.startsWith("http"))"" else seedText),Field("requirements","Ключевые требования (по одному на строку)"),Field("url","Ссылка hh / Авито",if(seedText.startsWith("http"))seedText else "",false)),vm,"job",::closeEditor,note="Скопируй текст реальной вакансии. Страница по ссылке автоматически не загружается."){v->vm.job(Vacancy(title=v["title"].orEmpty(),company=v["company"].orEmpty(),description=v["description"].orEmpty(),requirements=v["requirements"].orEmpty().lines().map{it.trim()}.filter{it.isNotEmpty()},url=v["url"].orEmpty())){vm.repo.draft(owner,"job",null);closeEditor();tab=1}}
  "server"->Form("Адрес тестового сервера",listOf(Field("url","Адрес",vm.repo.server,false)),vm,"server",::closeEditor){v->val url=v["url"].orEmpty();if(url.startsWith("http://")||url.startsWith("https://")){vm.repo.server=url;closeEditor();vm.refresh()}}
  "selectResume"->{
   val existing=state.applications.find{it.id==applicationId}
   val latest=state.latestResumes();var selected by remember(jobId,actionKind,applicationId){mutableStateOf(existing?.let{a->state.resumes.find{it.id==a.resumeId&&it.version==a.resumeVersion}}?:latest.firstOrNull())}
   val formKey="$actionKind-$jobId-${applicationId.orEmpty()}"
   var letter by rememberDraft(vm,"$formKey-letter",existing?.letter.orEmpty());var response by rememberDraft(vm,"$formKey-response",existing?.response.orEmpty());var note by rememberDraft(vm,"$formKey-note",existing?.note.orEmpty());var stage by rememberSaveable(applicationId){mutableStateOf(existing?.stage?:"Отклик")}
   FullDialog(when(actionKind){"start"->"Пробный отклик";"rejection"->"Разбор отказа";"application"->"Реальный отклик";else->"Сравнить с требованиями"},busy,::closeEditor,actions={ if(latest.isNotEmpty()){
     PrimaryButton(if(actionKind=="application")"Сохранить отклик" else if(actionKind=="start")"Отправить учебный отклик" else "Получить разбор",Modifier.fillMaxWidth(),enabled=!busy&&selected!=null&&(actionKind=="application"||selected!!.confirmed),onClick={val chosen=selected!!
      if(actionKind=="application")vm.application(RealApplication(id=existing?.id.orEmpty(),jobId=jobId.orEmpty(),resumeId=chosen.id,resumeVersion=chosen.version,stage=stage,letter=letter,response=response,note=note)){closeEditor();closeDetail();tab=3}
      else vm.ai(actionKind,buildJsonObject{put("jobId",jobId.orEmpty());put("resumeId",chosen.id);put("resumeVersion",chosen.version);put("letter",letter);put("response",response);if(actionKind=="start")put("previousId",previousId)}){r->closeEditor();if(actionKind=="start"){sessionId=r.id;tab=3}else{reportId=r.id;jobId=null};listOf("letter","response","note").forEach{vm.repo.draft(owner,"$formKey-$it",null)}}
     })
   } }){
    if(latest.isEmpty()){InfoNote("Сначала составь своё резюме. Даже без опыта можно описать навыки и учебные задачи.");PrimaryButton("Составить резюме",Modifier.fillMaxWidth(),onClick={closeEditor();newResume()})}else{
     Text("Выбери версию своего резюме",style=MaterialTheme.typography.titleLarge)
     state.resumes.sortedByDescending{it.version}.forEach{r->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(selected?.id==r.id&&selected?.version==r.version,{selected=r});Text("${r.title} · v${r.version}"+(if(!r.confirmed)" · черновик" else ""),Modifier.weight(1f))}}
     if(actionKind in listOf("start","rejection","application"))OutlinedTextField(letter,{letter=it},label={Text("Сопроводительное сообщение")},modifier=Modifier.fillMaxWidth(),minLines=3)
     if(actionKind in listOf("rejection","application")){OutlinedTextField(response,{response=it},label={Text("Ответ работодателя (если есть)")},modifier=Modifier.fillMaxWidth(),minLines=3);InfoNote("Без ответа работодателя причины отказа неизвестны. ИИ проверит несоответствия и предложит гипотезы.")}
     if(actionKind=="application"){Chips(listOf("Сохранено","Отклик","Собеседование","Тестовое","Предложение","Отказ").map{it to it},stage){stage=it};OutlinedTextField(note,{note=it},label={Text("Заметки и следующий шаг")},modifier=Modifier.fillMaxWidth())}
     if(selected?.confirmed!=true&&actionKind!="application")InfoNote("Для ИИ открой резюме, проверь факты и сохрани подтверждённую версию.")
     message?.let{Text(it,color=MaterialTheme.colorScheme.error)}

    }
   }
  }
 }
 resumeEdit?.let{r->ResumeWizard(r,vm,editDraftKey){resumeEdit=null;resumeId=null;editDraftKey=null}}
 if(confirmDelete)AlertDialog(onDismissRequest={confirmDelete=false},title={Text("Удалить аккаунт?")},text={Text("Профиль, резюме, тренировки и отклики будут удалены. Это действие нельзя отменить.")},confirmButton={TextButton(onClick={confirmDelete=false;vm.logout(true)}){Text("Удалить")}},dismissButton={TextButton(onClick={confirmDelete=false}){Text("Отмена")}})
}
@Composable fun rememberDraft(vm:SimulatorViewModel,key:String,initial:String=""):MutableState<String>{val owner=vm.auth.collectAsState().value?.userId?:"guest";val state=remember(owner,key){mutableStateOf(vm.repo.draft(owner,key)?:initial)};LaunchedEffect(state.value){vm.repo.draft(owner,key,state.value)};return state}
@Composable fun Chips(options:List<Pair<String,String>>,selected:String,onSelect:(String)->Unit){
 Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){
  options.forEach{(id,title)->FilterChip(selected==id,{onSelect(id)},label={Text(title)},shape=CircleShape,
   leadingIcon=if(selected==id){{Icon(Icons.Outlined.Check,null,Modifier.size(16.dp))}}else null)}
 }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable fun VacancyCard(job:Vacancy,onOpen:()->Unit){
 val colors=MaterialTheme.colorScheme
 OfferCard(onClick=onOpen){
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
   CompanyMark(job.company)
   Column(Modifier.weight(1f)){
    Text(job.company,style=MaterialTheme.typography.labelLarge,color=colors.onSurfaceVariant)
    Text(if(job.educational)"Учебная вакансия" else "Твоя вакансия",style=MaterialTheme.typography.bodySmall,color=colors.primary)
   }
   Icon(Icons.Outlined.ArrowOutward,null,Modifier.size(20.dp),tint=colors.onSurfaceVariant)
  }
  Text(job.title,style=MaterialTheme.typography.titleLarge)
  if(job.salary.isNotBlank())Text(job.salary.removePrefix("Учебный пример · ").replaceFirstChar{it.uppercase()},style=MaterialTheme.typography.titleMedium,color=colors.primary)
  FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
   if(job.experience.isNotBlank())Pill(job.experience,color=colors.surfaceContainerHighest,textColor=colors.onSurfaceVariant)
   if(job.format.isNotBlank())Pill(job.format,color=colors.surfaceContainerHighest,textColor=colors.onSurfaceVariant)
  }
  Text(job.requirements.take(3).joinToString(" · "),style=MaterialTheme.typography.bodyMedium,color=colors.onSurfaceVariant,maxLines=2,overflow=TextOverflow.Ellipsis)
 }
}
fun reportTitle(kind:String)=when(kind){"discovery"->"Подходящие направления";"compare"->"Сравнение с вакансией";"resume"->"Разбор резюме";"rejection"->"Разбор отказа";"hint"->"Подсказка тренера";else->"Разбор тренировки"}
@Composable fun ReportContent(report:Report,catalog:Catalog,onSelect:(String)->Unit,onStep:(String)->Unit,done:List<String>){
 PageTitle("Твой разбор",reportTitle(report.kind));if(report.outcome.isNotBlank())Pill(if(report.outcome=="invitation")"Учебное приглашение" else "Учебный отказ",MaterialTheme.colorScheme.secondaryContainer)
 if(report.summary.isNotBlank())Text(report.summary)
 if(report.kind=="hint")InfoNote(report.message)
 report.questions.forEachIndexed{i,q->Text("${i+1}. $q")}
 report.recommendations.forEach{r->OfferCard(color=if(r.readiness=="now")MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest){Text(catalog.directions.find{it.id==r.direction}?.title?:r.direction,style=MaterialTheme.typography.titleLarge);Pill(if(r.readiness=="now")"Можно пробовать сейчас" else "Нужна подготовка",MaterialTheme.colorScheme.secondaryContainer);Text(r.reason);Text("Задачи: ${r.tasks}");Text("Что освоить: ${r.gaps}");TextButton(onClick={onSelect(r.direction)},colors=ButtonDefaults.textButtonColors(contentColor=if(r.readiness=="now")MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary)){Text("Выбрать направление")}}}
 report.findings.forEach{f->OfferCard{Pill(when(f.kind){"evidence"->"Есть подтверждение";"weak_description"->"Нужно раскрыть опыт";"unknown"->"Не хватает сведений";"gap"->"Потребуется подготовка";"hypothesis"->"Возможная причина";"resolved"->"Стало лучше";"remaining"->"Ещё стоит улучшить";else->"Наблюдение"},if(f.kind=="evidence"||f.kind=="resolved")MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer);Text(f.title,style=MaterialTheme.typography.titleMedium);Text(f.detail);Text("Основание: "+f.sources.joinToString("\n"){ref->sourceLabel(ref)+(report.sourceTexts[ref]?.takeIf{it.isNotBlank()}?.let{": "+it.take(300)}?:"")},style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)}}
 if(report.steps.isNotEmpty()){Text("Что сделать дальше",style=MaterialTheme.typography.titleLarge);report.steps.forEach{step->Row(verticalAlignment=Alignment.CenterVertically){Checkbox(step in done,{onStep(step)});Text(step,Modifier.weight(1f))}}}
}
fun sourceLabel(s:String)=when{ s.startsWith("job.requirements.")->"требование №${(s.substringAfterLast('.').toIntOrNull()?:0)+1}";s.startsWith("messages.")->"сообщение №${(s.substringAfterLast('.').toIntOrNull()?:0)+1}";s=="previousReport"->"предыдущая попытка";s=="employerResponse"->"ответ работодателя";s=="coverLetter"->"сопроводительное сообщение";s=="answer"->"текущий ответ";s.startsWith("resume.")->"резюме: "+sectionLabel(s.substringAfter('.'));s.startsWith("profile.")->"профиль: "+sectionLabel(s.substringAfter('.'));s=="clarifications"->"твои уточнения";else->"описание вакансии"}
fun sectionLabel(s:String)=mapOf("skills" to "навыки","experience" to "опыт","summary" to "о себе","education" to "образование","direction" to "направление","interests" to "интересы","city" to "город","schedule" to "график","salary" to "зарплата","learning" to "готовность учиться","title" to "название")[s]?:s
