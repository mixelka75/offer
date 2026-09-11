package ru.offer.app.simulator

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import ru.offer.app.OfferStore
import java.io.File
import java.util.UUID

class SimulatorViewModel @JvmOverloads constructor(app:Application,val repo:CareerRepository=CareerRepository(app)):AndroidViewModel(app){
 private val _state=MutableStateFlow(CareerState());val state=_state.asStateFlow()
 private val _catalog=MutableStateFlow(repo.bundledCatalog());val catalog=_catalog.asStateFlow()
 private val _auth=MutableStateFlow(repo.readAuth());val auth=_auth.asStateFlow()
 private val _busy=MutableStateFlow(false);val busy=_busy.asStateFlow()
 private val _message=MutableStateFlow<String?>(null);val message=_message.asStateFlow()
 private val _usage=MutableStateFlow(UsageInfo());val usage=_usage.asStateFlow()
 private val _retryAvailable=MutableStateFlow(false);val retryAvailable=_retryAvailable.asStateFlow()
 private var retryAction:(()->Unit)?=null
 fun retryAi(){val action=retryAction;retryAction=null;_retryAvailable.value=false;action?.invoke()}
 private val _result=MutableStateFlow<Report?>(null);val result=_result.asStateFlow()
 private val _import=MutableStateFlow<Resume?>(null);val imported=_import.asStateFlow()
 val legacy=runCatching{if(File(app.filesDir,"offer-state.json").exists())OfferStore(app.filesDir).read().takeUnless{it.demo}else null}.getOrNull()
 init{_auth.value?.let{repo.cached(it.userId)?.let{cached->_state.value=cached}};refresh()}
 fun dismiss(){_message.value=null};fun consumeImport(){_import.value=null};fun consumeResult(){_result.value=null}
 private fun work(block:suspend()->Unit){if(_busy.value)return;_busy.value=true;_retryAvailable.value=false;retryAction=null;viewModelScope.launch{try{withContext(Dispatchers.IO){block()}}catch(e:Exception){
 if(e is ApiException && e.code==409){_auth.value?.let{a->runCatching{withContext(Dispatchers.IO){setState(WireJson.decodeFromString(repo.request("/v1/state",a.token)))}}}}
 if(e is ApiException && e.code==401){repo.saveAuth(null);_auth.value=null;_state.value=CareerState()}
 _message.value=when(e){is ApiException->e.message;is java.net.ConnectException->"Сервер недоступен. Проверьте адрес в профиле; черновики сохранены.";is java.net.SocketTimeoutException->"Запрос ещё может выполняться. Обновите данные; повторное нажатие не создаст вторую генерацию.";else->e.message?:"Не удалось выполнить действие"}}finally{_busy.value=false}}}
 private fun setState(s:CareerState){_auth.value?.let{repo.cache(it.userId,s)};_state.value=s}
 fun refresh()=work{_catalog.value=WireJson.decodeFromString(repo.request("/v1/catalog"));_auth.value?.let{setState(WireJson.decodeFromString(repo.request("/v1/state",it.token)));_usage.value=WireJson.decodeFromString(repo.request("/v1/usage",it.token))}}
 fun login(login:String,password:String,register:Boolean,onDone:()->Unit)=work{val a=WireJson.decodeFromString<Auth>(repo.request("/v1/auth/${if(register)"register" else "login"}",body=buildJsonObject{put("login",login);put("password",password)}));repo.saveAuth(a);_auth.value=a;setState(WireJson.decodeFromString(repo.request("/v1/state",a.token)));withContext(Dispatchers.Main){onDone()}}
 fun logout(delete:Boolean=false)=work{val a=_auth.value?:return@work;repo.request(if(delete)"/v1/account" else "/v1/session",a.token,method="DELETE");if(delete)repo.clear(a.userId);repo.saveAuth(null);_auth.value=null;_state.value=CareerState();_result.value=null;_usage.value=UsageInfo()}
 fun command(kind:String,fields:JsonObject,onDone:()->Unit={})=work{val a=_auth.value?:throw ApiException(401,"Войдите в аккаунт");val body=JsonObject(fields+mapOf("revision" to JsonPrimitive(_state.value.revision)));setState(WireJson.decodeFromString(repo.request("/v1/commands/$kind",a.token,body)));withContext(Dispatchers.Main){onDone()}}
 fun profile(p:CareerProfile,onDone:()->Unit={})=command("profile",buildJsonObject{put("profile",WireJson.encodeToJsonElement(p))},onDone)
 fun resume(r:Resume,onDone:()->Unit={})=command("resume",buildJsonObject{put("resume",WireJson.encodeToJsonElement(r))},onDone)
 fun job(j:Vacancy,onDone:()->Unit={})=command("job",buildJsonObject{put("job",WireJson.encodeToJsonElement(j))},onDone)
 fun application(a:RealApplication,onDone:()->Unit={})=command("application",buildJsonObject{put("application",WireJson.encodeToJsonElement(a))},onDone)
 fun step(text:String)=command("step",buildJsonObject{put("step",text)})
 fun ai(kind:String,fields:JsonObject=buildJsonObject{},onDone:(Report)->Unit={}):Unit=work{
  val a=_auth.value?:throw ApiException(401,"Войдите в аккаунт")
  val body=JsonObject(mapOf("revision" to JsonPrimitive(_state.value.revision))+fields)
  val draftId="request-$kind";val fingerprint=body.toString()
  val previous=repo.draft(a.userId,draftId)?.let{runCatching{WireJson.parseToJsonElement(it).jsonObject}.getOrNull()}
  val id=if(previous?.get("body")?.jsonPrimitive?.content==fingerprint)previous["key"]!!.jsonPrimitive.content else UUID.randomUUID().toString()
  repo.draft(a.userId,draftId,buildJsonObject{put("key",id);put("body",fingerprint)}.toString())
  try{val response=WireJson.decodeFromString<AiResult>(repo.request("/v1/ai/$kind",a.token,body,requestId=id));setState(response.state);_result.value=response.result;repo.draft(a.userId,draftId,null);withContext(Dispatchers.Main){onDone(response.result)}}catch(e:ApiException){
   if(e.code in listOf(502,503)){retryAction={repo.draft(a.userId,draftId,null);ai(kind,fields,onDone)};_retryAvailable.value=true}
   else if(e.code in listOf(400,401,413,429))repo.draft(a.userId,draftId,null)
   throw e
  }
 }
 fun upload(uri:Uri,name:String)=work{val a=_auth.value?:throw ApiException(401,"Войдите в аккаунт");_import.value=repo.upload(uri,name,a.token).resume}
 fun migrate() {val old=legacy?:return;val p=old.profile;val data=CareerState(profile=CareerProfile(name=p.name,direction=p.role,skills=p.skills.joinToString(", "),experience=p.summary,city=p.city,salary=p.desiredSalary,schedule=p.workFormat),resumes=if(p.resumeText.isBlank())emptyList()else listOf(Resume(title=p.role.ifBlank{"Моё резюме"},name=p.name,summary=p.summary,skills=p.skills.joinToString(", "),experience=p.resumeText)),jobs=old.jobs.filterNot{it.demo}.map{Vacancy(title=it.title,company=it.company,description=it.description,requirements=it.requirements,url=it.sourceUrl)})
 command("legacy",buildJsonObject{put("legacy",WireJson.encodeToJsonElement(data))})}
}
