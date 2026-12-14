package ru.offer.app.ui.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.offer.app.ui.components.OfferTextField
import ru.offer.app.ui.components.PrimaryButton
import ru.offer.app.ui.theme.OfferTokens

/** Same rule as the server: at least 10 characters (code points, not UTF-16 units). */
private const val MIN_PASSWORD_LENGTH = 10

/**
 * Sign-in and registration in one compact sheet with an instant mode pill switch. The password is
 * kept only in memory, never in drafts or saved state.
 */
@Composable
fun AuthSheet(
    busy: Boolean,
    message: String?,
    onSubmit: (login: String, password: String, register: Boolean) -> Unit,
    onModeChange: () -> Unit,
    onClose: () -> Unit,
) {
    var register by rememberSaveable { mutableStateOf(false) }
    var login by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val extra = OfferTokens.colors
    val colors = MaterialTheme.colorScheme
    val passwordLength = password.codePointCount(0, password.length)
    val valid = login.isNotBlank() && passwordLength >= MIN_PASSWORD_LENGTH

    fun submit() {
        if (busy || !valid) return
        keyboard?.hide()
        onSubmit(login.trim(), password, register)
    }

    fun switchMode(toRegister: Boolean) {
        if (busy || register == toRegister) return
        register = toRegister
        onModeChange()
    }

    OfferSheet(
        title = if (register) "Создать аккаунт" else "С возвращением",
        subtitle =
            if (register) "Сохраняй резюме, тренировки и свои следующие шаги."
            else "Продолжи свой путь к новой работе.",
        busy = busy,
        onClose = onClose,
        actions = {
            PrimaryButton(
                if (register) "Зарегистрироваться" else "Войти",
                Modifier.fillMaxWidth(),
                enabled = !busy && valid,
                icon = Icons.AutoMirrored.Outlined.Login,
                onClick = ::submit,
            )
        },
    ) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = CircleShape, color = extra.softTile) {
            Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(false to "Вход", true to "Регистрация").forEach { (isReg, label) ->
                    val selected = register == isReg
                    Surface(
                        modifier =
                            Modifier.weight(1f).clip(CircleShape).clickable(enabled = !busy) {
                                switchMode(isReg)
                            },
                        shape = CircleShape,
                        color = if (selected) extra.heroContainer else Color.Transparent,
                        contentColor =
                            if (selected) extra.onHeroContainer else colors.onSurfaceVariant,
                    ) {
                        Text(
                            label,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
        OfferTextField(
            value = login,
            onValueChange = { login = it },
            label = "Логин",
            enabled = !busy,
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.PersonOutline, null) },
            keyboardOptions =
                KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
        )
        OfferTextField(
            value = password,
            onValueChange = { password = it },
            label = "Пароль",
            enabled = !busy,
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Lock, null) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Outlined.VisibilityOff
                        else Icons.Outlined.Visibility,
                        if (showPassword) "Скрыть пароль" else "Показать пароль",
                    )
                }
            },
            visualTransformation =
                if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            supportingText = {
                val hint =
                    if (register) "Не менее 10 символов. Сохрани пароль: восстановления пока нет."
                    else "Не менее 10 символов"
                Text(
                    if (passwordLength in 1 until MIN_PASSWORD_LENGTH)
                        "$hint ($passwordLength/$MIN_PASSWORD_LENGTH)"
                    else hint,
                    color =
                        if (passwordLength >= MIN_PASSWORD_LENGTH) colors.primary
                        else colors.onSurfaceVariant,
                )
            },
            keyboardOptions =
                KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
        )
        SheetError(message)
    }
}
