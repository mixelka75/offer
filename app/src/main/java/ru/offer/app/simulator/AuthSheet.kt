package ru.offer.app.simulator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import ru.offer.app.ui.PrimaryButton

@Composable
fun AuthSheet(vm:SimulatorViewModel,onClose:()->Unit){
 var register by rememberSaveable{mutableStateOf(false)}
 var login by rememberSaveable{mutableStateOf("")}
 var password by remember{mutableStateOf("")}
 var showPassword by remember{mutableStateOf(false)}
 val busy by vm.busy.collectAsState()
 val message by vm.message.collectAsState()
 val focus=LocalFocusManager.current
 val keyboard=LocalSoftwareKeyboardController.current
 val valid=login.isNotBlank()&&password.codePointCount(0,password.length)>=10
 fun submit(){if(!busy&&valid){keyboard?.hide();vm.login(login.trim(),password,register){onClose()}}}
 FullDialog(if(register)"Создать аккаунт" else "С возвращением",busy,onClose,actions={
  PrimaryButton(if(register)"Зарегистрироваться" else "Войти",Modifier.fillMaxWidth(),enabled=!busy&&valid,icon=Icons.AutoMirrored.Outlined.Login,onClick=::submit)
 }){
  Text(if(register)"Сохраняй резюме, тренировки и свои следующие шаги." else "Продолжи свой путь к новой работе.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
  OutlinedTextField(login,{login=it},modifier=Modifier.fillMaxWidth(),enabled=!busy,label={Text("Логин")},singleLine=true,
   leadingIcon={Icon(Icons.Outlined.PersonOutline,null)},
   keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Ascii,imeAction=ImeAction.Next),
   keyboardActions=KeyboardActions(onNext={focus.moveFocus(FocusDirection.Down)}))
  OutlinedTextField(password,{password=it},modifier=Modifier.fillMaxWidth(),enabled=!busy,label={Text("Пароль")},singleLine=true,
   leadingIcon={Icon(Icons.Outlined.Lock,null)},
   trailingIcon={IconButton(onClick={showPassword=!showPassword}){Icon(if(showPassword)Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,if(showPassword)"Скрыть пароль" else "Показать пароль")}},
   visualTransformation=if(showPassword)VisualTransformation.None else PasswordVisualTransformation(),
   supportingText={Text(if(register)"Не менее 10 символов. Сохрани пароль: восстановления пока нет." else "Не менее 10 символов")},
   keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Password,imeAction=ImeAction.Done),keyboardActions=KeyboardActions(onDone={submit()}))
  message?.let{Text(it,color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodyMedium)}
  TextButton(onClick={register=!register;vm.dismiss()},enabled=!busy,modifier=Modifier.fillMaxWidth()){
   Text(if(register)"Уже есть аккаунт? Войти" else "Нет аккаунта? Зарегистрироваться")
  }
 }
}
