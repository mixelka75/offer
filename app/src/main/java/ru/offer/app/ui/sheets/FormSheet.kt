package ru.offer.app.ui.sheets

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.serialization.encodeToString
import ru.offer.app.data.DraftStore
import ru.offer.app.data.WireJson
import ru.offer.app.ui.components.InfoNote
import ru.offer.app.ui.components.OfferTextField
import ru.offer.app.ui.components.PrimaryButton

/** A text field of [FormSheet]. [value] is the initial text, used when there is no draft. */
data class Field(
    val key: String,
    val label: String,
    val value: String = "",
    val multiline: Boolean = true,
)

/**
 * A sheet with text fields. Every keystroke is saved as a draft under [draftKey], so an interrupted
 * form reopens with the same text. The caller clears the draft after a successful save (see
 * [clearDraft]).
 */
@Composable
fun FormSheet(
    title: String,
    fields: List<Field>,
    busy: Boolean,
    message: String?,
    drafts: DraftStore,
    draftKey: String,
    onClose: () -> Unit,
    button: String = "Сохранить",
    note: String = "",
    onSave: (values: Map<String, String>) -> Unit,
) {
    var values by
        remember(draftKey, drafts) {
            val saved =
                runCatching {
                        WireJson.decodeFromString<Map<String, String>>(
                            drafts.read(draftKey).orEmpty()
                        )
                    }
                    .getOrDefault(emptyMap())
            mutableStateOf(fields.associate { it.key to (saved[it.key] ?: it.value) })
        }
    OfferSheet(
        title = title,
        busy = busy,
        onClose = onClose,
        actions = {
            PrimaryButton(
                button,
                Modifier.fillMaxWidth(),
                enabled = !busy,
                onClick = { onSave(values) },
            )
        },
    ) {
        if (note.isNotBlank()) InfoNote(note)
        fields.forEach { field ->
            OfferTextField(
                value = values[field.key].orEmpty(),
                onValueChange = { text ->
                    values = values + (field.key to text)
                    drafts.write(draftKey, WireJson.encodeToString(values))
                },
                label = field.label,
                singleLine = !field.multiline,
                minLines = if (field.multiline) 3 else 1,
                maxLines = if (field.multiline) 8 else 1,
            )
        }
        SheetError(message)
    }
}

fun DraftStore.clearDraft(key: String) = write(key, null)

/** A text state backed by a draft: restored from [drafts] and saved on every change. */
@Composable
fun rememberDraft(drafts: DraftStore, key: String, initial: String = ""): MutableState<String> {
    val state = remember(drafts, key) { mutableStateOf(drafts.read(key) ?: initial) }
    LaunchedEffect(drafts, key, state.value) { drafts.write(key, state.value) }
    return state
}
