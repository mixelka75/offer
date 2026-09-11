package ru.offer.app.simulator

import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.serialization.encodeToString
import ru.offer.app.ui.*
import java.io.File

 data class Field(val key:String,val label:String,val value:String="",val multiline:Boolean=true,val secret:Boolean=false)
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun FullDialog(
 title:String,
 busy:Boolean,
 onClose:()->Unit,
 scrollKey:Any?=null,
 actions:(@Composable ()->Unit)?=null,
 content:@Composable ColumnScope.()->Unit
){
 val maxHeight=LocalConfiguration.current.screenHeightDp.dp * .92f
 val sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true,confirmValueChange={!busy})
 ModalBottomSheet(
  onDismissRequest={if(!busy)onClose()},
  sheetState=sheetState,
  containerColor=MaterialTheme.colorScheme.surface,
  contentWindowInsets={WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal+WindowInsetsSides.Bottom)},
 ){
  Column(Modifier.fillMaxWidth().heightIn(max=maxHeight)){
   Row(Modifier.fillMaxWidth().padding(start=24.dp,end=12.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically){
    Text(title,style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f))
    TextButton(onClick=onClose,enabled=!busy){Text("Закрыть")}
   }
   if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
   val scroll=key(scrollKey){rememberScrollState()}
   Column(Modifier.weight(1f,fill=false).fillMaxWidth().verticalScroll(scroll).padding(horizontal=24.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(16.dp),content=content)
   if(actions!=null){
    Surface(color=MaterialTheme.colorScheme.surfaceContainerLow){
     Column(Modifier.fillMaxWidth()){
      HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
      Box(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=16.dp)){actions()}
     }
    }
   }
  }
 }
}
@Composable fun Form(title:String,fields:List<Field>,vm:SimulatorViewModel,draftKey:String,onClose:()->Unit,button:String="Сохранить",note:String="",onSave:(Map<String,String>)->Unit){
 val owner=vm.auth.collectAsState().value?.userId?:"guest";val busy by vm.busy.collectAsState();val message by vm.message.collectAsState()
 val stored=remember(draftKey,owner){runCatching{WireJson.decodeFromString<Map<String,String>>(vm.repo.draft(owner,draftKey).orEmpty())}.getOrDefault(emptyMap())}
 var values by remember(draftKey,owner){mutableStateOf(fields.associate{it.key to (stored[it.key]?:it.value)})}
 FullDialog(title,busy,onClose,actions={PrimaryButton(button,Modifier.fillMaxWidth(),enabled=!busy,onClick={onSave(values)})}){if(note.isNotBlank())InfoNote(note);fields.forEach{f->OutlinedTextField(values[f.key].orEmpty(),{v->values=values+(f.key to v);vm.repo.draft(owner,draftKey,WireJson.encodeToString(values.filterKeys{k->fields.none{it.key==k&&it.secret}}))},label={Text(f.label)},modifier=Modifier.fillMaxWidth(),minLines=if(f.multiline)3 else 1,maxLines=if(f.multiline)8 else 1,singleLine=!f.multiline,visualTransformation=if(f.secret)PasswordVisualTransformation() else VisualTransformation.None)};message?.let{Text(it,color=MaterialTheme.colorScheme.error)}}
}
@Composable fun ResumeWizard(initial:Resume,vm:SimulatorViewModel,draftKeyOverride:String?=null,onClose:()->Unit){
 val owner=vm.auth.collectAsState().value?.userId?:"guest";val key=draftKeyOverride?:"resume-${initial.id}-${initial.version}";val busy by vm.busy.collectAsState();val message by vm.message.collectAsState()
 var resume by remember(key){mutableStateOf(runCatching{WireJson.decodeFromString<Resume>(vm.repo.draft(owner,key).orEmpty())}.getOrDefault(initial))}
 val serverState by vm.state.collectAsState()
 val latest=serverState.resumes.filter{it.id==resume.id}.maxByOrNull{it.version}
 val conflict=latest!=null&&latest.version>resume.version
 LaunchedEffect(key){vm.repo.draft(owner,key,WireJson.encodeToString(resume))}
 var step by rememberSaveable(key){mutableIntStateOf(0)}
 fun update(r:Resume){resume=r;vm.repo.draft(owner,key,WireJson.encodeToString(r))}
 FullDialog("Мастер резюме",busy,onClose,scrollKey=step,actions={
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){if(step>0)OutlinedButton(onClick={step--}){Text("Назад")};if(step<3)Button(onClick={step++},modifier=Modifier.weight(1f).heightIn(min=52.dp),enabled=step!=0||resume.title.isNotBlank()){Text("Дальше")}else Button(modifier=Modifier.weight(1f).heightIn(min=52.dp),onClick={vm.resume(resume){vm.repo.draft(owner,key,null);onClose()}},enabled=!busy&&!conflict&&resume.title.isNotBlank()){Text("Сохранить версию")}}
 }){
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
   repeat(4){index->Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(if(index<=step)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest))}
  }
  Text("Шаг ${step+1} из 4",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
  Text(listOf("Начнём с основ","Что ты умеешь","Опыт и обучение","Проверь результат")[step],style=MaterialTheme.typography.headlineMedium)
  Text("Можно начать без профессии и опыта. Черновик сохраняется на устройстве.",color=MaterialTheme.colorScheme.onSurfaceVariant)
  @Composable fun input(label:String,value:String,change:(String)->Unit){OutlinedTextField(value,change,label={Text(label)},modifier=Modifier.fillMaxWidth(),minLines=2,maxLines=8)}
  when(step){0->{input("Название резюме *",resume.title){update(resume.copy(title=it))};input("Имя",resume.name){update(resume.copy(name=it))};input("Направление (необязательно)",resume.direction){update(resume.copy(direction=it))};input("Контакты для работодателя",resume.contacts){update(resume.copy(contacts=it))}}
   1->{input("О себе и интересных задачах",resume.summary){update(resume.copy(summary=it))};input("Навыки — своими словами",resume.skills){update(resume.copy(skills=it))};InfoNote("Навыки бывают не только профессиональными: объяснять, договариваться, организовывать, чинить.")}
   2->{input("Опыт, проекты, помощь другим",resume.experience){update(resume.copy(experience=it))};input("Образование и курсы",resume.education){update(resume.copy(education=it))};InfoNote("Если опыта работы нет, можно описать учебную задачу или волонтёрство. Не добавляй выдуманные достижения.")}
   3->{OfferCard{Text(resume.asText())};Row{Checkbox(resume.confirmed,{update(resume.copy(confirmed=it))});Text("Проверил факты: это мой опыт",Modifier.padding(top=12.dp))};Text("Без подтверждения можно сохранить черновик. Для разбора ИИ и тренировки нужно подтвердить факты.",color=MaterialTheme.colorScheme.onSurfaceVariant)}
  }
  if(conflict){InfoNote("На сервере уже есть версия ${latest!!.version}. Твой черновик сохранён. Сверь изменения перед созданием новой версии.");OfferCard{Text("Последняя версия",style=MaterialTheme.typography.titleMedium);Text(latest.asText())};OutlinedButton(onClick={update(resume.copy(version=latest.version))}){Text("Использовать мой черновик для новой версии")}}
  message?.let{Text(it,color=MaterialTheme.colorScheme.error)}

 }
}
fun shareResume(context:android.content.Context,resume:Resume,pdf:Boolean){
 if(!pdf){context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,resume.asText())},"Резюме"));return}
 val file=exportResumePdf(context,resume)
 val uri=FileProvider.getUriForFile(context,context.packageName+".files",file);context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="application/pdf";putExtra(Intent.EXTRA_STREAM,uri);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)},"Резюме PDF"))
}

fun exportResumePdf(context:android.content.Context,resume:Resume):File{
 val directory=File(context.cacheDir,"exports").apply{mkdirs()};val file=File(directory,"resume.pdf")
 val doc=PdfDocument();try{val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{textSize=12f;color=android.graphics.Color.BLACK};val lines=mutableListOf<String>();resume.asText().lines().forEach{line->var remaining=line;while(remaining.isNotEmpty()){val count=paint.breakText(remaining,true,499f,null).coerceAtLeast(1);val split=if(count<remaining.length)remaining.take(count).lastIndexOf(' ').takeIf{it>0}?:count else count;lines.add(remaining.take(split));remaining=remaining.drop(split).trimStart()};if(line.isEmpty())lines.add("")};lines.chunked(42).forEachIndexed{i,chunk->val page=doc.startPage(PdfDocument.PageInfo.Builder(595,842,i+1).create());page.canvas.drawColor(android.graphics.Color.WHITE);chunk.forEachIndexed{n,line->page.canvas.drawText(line,48f,60f+n*17f,paint)};doc.finishPage(page)};file.outputStream().use{doc.writeTo(it)}}finally{doc.close()}
 return file
}
