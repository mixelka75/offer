package ru.offer.app.simulator

import android.content.Context
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import android.util.Base64
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

val WireJson=Json {ignoreUnknownKeys=true;encodeDefaults=true;coerceInputValues=true}
class ApiException(val code:Int,message:String):Exception(message)
open class CareerRepository(private val context:Context){
 private val prefs=context.getSharedPreferences("simulator",Context.MODE_PRIVATE)
 var server:String
  get()=prefs.getString("server",ru.offer.app.BuildConfig.API_BASE_URL)!!
  set(value){prefs.edit().putString("server",value.trimEnd('/')).apply()}
 private fun key():SecretKey{
  val store=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
  return (store.getKey("offer-session",null) as? SecretKey)?:KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore").apply{init(KeyGenParameterSpec.Builder("offer-session",KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())}.generateKey()
 }
 open fun saveAuth(auth:Auth?){if(auth==null){prefs.edit().remove("auth").apply();return};val cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key());val encrypted=cipher.iv+cipher.doFinal(WireJson.encodeToString(auth).toByteArray());prefs.edit().putString("auth",Base64.encodeToString(encrypted,Base64.NO_WRAP)).commit()}
 open fun readAuth():Auth?=runCatching{val bytes=Base64.decode(prefs.getString("auth",null)?:return null,Base64.NO_WRAP);val cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,bytes.copyOfRange(0,12)));WireJson.decodeFromString<Auth>(String(cipher.doFinal(bytes.copyOfRange(12,bytes.size))))}.getOrNull()
 fun bundledCatalog()=WireJson.decodeFromString<Catalog>(context.assets.open("catalog.json").bufferedReader().use{it.readText()})
 private fun cacheFile(uid:String)=AtomicFile(File(context.filesDir,"career-$uid.json"))
 fun cached(uid:String):CareerState?=runCatching{WireJson.decodeFromString<CareerState>(cacheFile(uid).openRead().bufferedReader().use{it.readText()})}.getOrNull()
 fun cache(uid:String,state:CareerState){val f=cacheFile(uid);val out=f.startWrite();try{out.write(WireJson.encodeToString(state).toByteArray());f.finishWrite(out)}catch(e:Exception){f.failWrite(out);throw e}}
 fun clear(uid:String){cacheFile(uid).delete();context.getSharedPreferences("drafts-$uid",Context.MODE_PRIVATE).edit().clear().commit()}
 fun resumeDrafts(owner:String):List<Pair<String,Resume>> = context.getSharedPreferences("drafts-$owner",Context.MODE_PRIVATE).all.entries.filter{it.key.startsWith("resume-")}.mapNotNull{entry->runCatching{entry.key to WireJson.decodeFromString<Resume>(entry.value as String)}.getOrNull()}
 fun draft(owner:String,id:String)=context.getSharedPreferences("drafts-$owner",Context.MODE_PRIVATE).getString(id,null)
 fun draft(owner:String,id:String,value:String?){context.getSharedPreferences("drafts-$owner",Context.MODE_PRIVATE).edit().apply{if(value==null)remove(id)else putString(id,value)}.apply()}
 open fun request(path:String,token:String="",body:JsonElement?=null,method:String=if(body==null)"GET" else "POST",requestId:String?=null):String{
  val conn=URL(server+path).openConnection() as HttpURLConnection
  try{conn.requestMethod=method;conn.connectTimeout=10000;conn.readTimeout=100000;conn.setRequestProperty("Accept","application/json");if(token.isNotEmpty())conn.setRequestProperty("Authorization","Bearer $token");requestId?.let{conn.setRequestProperty("Idempotency-Key",it)}
   if(body!=null){conn.doOutput=true;conn.setRequestProperty("Content-Type","application/json");conn.outputStream.use{it.write(body.toString().toByteArray())}}
   return response(conn)
  }finally{conn.disconnect()}
 }
 private fun response(c:HttpURLConnection):String{val status=c.responseCode;val text=(if(status in 200..299)c.inputStream else c.errorStream)?.bufferedReader()?.use{it.readText()}.orEmpty();if(status !in 200..299)throw ApiException(status,runCatching{WireJson.parseToJsonElement(text).jsonObject["error"]!!.jsonPrimitive.content}.getOrDefault("Сервер недоступен ($status)"));return text}
 fun upload(uri:Uri,name:String,token:String):ImportResult{
  val boundary="offer-${java.util.UUID.randomUUID()}";val c=URL(server+"/v1/resumes/import").openConnection() as HttpURLConnection
  try{c.requestMethod="POST";c.connectTimeout=10000;c.readTimeout=30000;c.doOutput=true;c.setRequestProperty("Authorization","Bearer $token");c.setRequestProperty("Content-Type","multipart/form-data; boundary=$boundary");c.setChunkedStreamingMode(8192)
   val safeName=name.replace(Regex("[\r\n\"\\\\]"),"_")
   c.outputStream.use{out->out.write("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"$safeName\"\r\nContent-Type: application/octet-stream\r\n\r\n".toByteArray());context.contentResolver.openInputStream(uri)!!.use{input->val buf=ByteArray(8192);var total=0;while(true){val n=input.read(buf);if(n<0)break;total+=n;require(total<=5*1024*1024){"Файл больше 5 МБ"};out.write(buf,0,n)}};out.write("\r\n--$boundary--\r\n".toByteArray())}
   return WireJson.decodeFromString(response(c))
  }finally{c.disconnect()}
 }
}
