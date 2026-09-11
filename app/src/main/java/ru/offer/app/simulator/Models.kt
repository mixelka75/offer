package ru.offer.app.simulator
import kotlinx.serialization.Serializable

@Serializable data class CareerProfile(val name:String="",val direction:String="",val skills:String="",val experience:String="",val interests:String="",val city:String="",val schedule:String="",val salary:String="",val learning:String="")
@Serializable data class Resume(val id:String="",val version:Int=0,val title:String="",val name:String="",val direction:String="",val summary:String="",val skills:String="",val experience:String="",val education:String="",val contacts:String="",val confirmed:Boolean=false)
@Serializable data class Vacancy(val id:String="",val direction:String="",val title:String="",val company:String="",val description:String="",val requirements:List<String> = emptyList(),val experience:String="",val format:String="",val salary:String="",val url:String="",val educational:Boolean=false)
@Serializable data class Direction(val id:String="",val title:String="",val description:String="")
@Serializable data class Catalog(val directions:List<Direction> = emptyList(),val jobs:List<Vacancy> = emptyList(),val resumes:List<Resume> = emptyList())
@Serializable data class Finding(val title:String="",val detail:String="",val kind:String="",val sources:List<String> = emptyList())
@Serializable data class Recommendation(val direction:String="",val reason:String="",val readiness:String="",val tasks:String="",val gaps:String="")
@Serializable data class Report(val sourceTexts:Map<String,String> = emptyMap(),val id:String="",val kind:String="",val jobId:String="",val resumeId:String="",val resumeVersion:Int=0,val summary:String="",val findings:List<Finding> = emptyList(),val steps:List<String> = emptyList(),val questions:List<String> = emptyList(),val recommendations:List<Recommendation> = emptyList(),val message:String="",val outcome:String="")
@Serializable data class ChatMessage(val role:String="",val text:String="")
@Serializable data class Simulation(val id:String="",val job:Vacancy=Vacancy(),val resume:Resume=Resume(),val coverLetter:String="",val messages:List<ChatMessage> = emptyList(),val finished:Boolean=false,val report:Report?=null,val previousId:String="")
@Serializable data class RealApplication(val id:String="",val jobId:String="",val resumeId:String="",val resumeVersion:Int=0,val stage:String="Отклик",val letter:String="",val response:String="",val note:String="")
@Serializable data class CareerState(val revision:Int=0,val profile:CareerProfile=CareerProfile(),val resumes:List<Resume> = emptyList(),val jobs:List<Vacancy> = emptyList(),val reports:List<Report> = emptyList(),val simulations:List<Simulation> = emptyList(),val applications:List<RealApplication> = emptyList(),val completedSteps:List<String> = emptyList(),val legacyImported:Boolean=false)
@Serializable data class Auth(val token:String="",val userId:String="",val login:String="")
@Serializable data class AiResult(val state:CareerState,val result:Report)
@Serializable data class UsageInfo(val globalSpent:Double=0.0,val userSpent:Double=0.0,val dailyRequests:Int=0,val globalLimit:Double=10.0,val userLimit:Double=0.5,val dailyLimit:Int=30,val configured:Boolean=false)
@Serializable data class ImportResult(val text:String="",val resume:Resume=Resume(),val needsConfirmation:Boolean=true)
fun Resume.asText()=listOf(name,title,contacts,"О СЕБЕ\n$summary","НАВЫКИ\n$skills","ОПЫТ\n$experience","ОБРАЗОВАНИЕ\n$education").filter{it.isNotBlank()}.joinToString("\n\n")
fun CareerState.latestResumes()=resumes.groupBy{it.id}.values.mapNotNull{v->v.maxByOrNull{it.version}}
