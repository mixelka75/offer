package ru.offer.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Subject
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.offer.app.data.Resume
import ru.offer.app.data.asText

private const val PDF = "application/pdf"

internal fun Resume.pdfFileName(): String {
    val label =
        listOf(name, title)
            .map {
                it.replace(Regex("""[^\p{L}\p{M}\p{N} ._()+-]+"""), " ")
                    .replace(Regex(" +"), " ")
                    .take(36)
                    .trim(' ', '.')
            }
            .filter { it.isNotEmpty() }
    return (listOf("Резюме") + label).joinToString(" - ") + ".pdf"
}

/**
 * Each share gets its own URI, even if another version is exported before the receiver reads it.
 */
internal fun exportResumePdf(context: Context, resume: Resume): File {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val cutoff = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
    dir.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { it.deleteRecursively() }
    // Some share sheets display the URI's last segment instead of querying DISPLAY_NAME.
    val folder = File(dir, UUID.randomUUID().toString()).apply { mkdir() }
    val file = File(folder, resume.pdfFileName())
    file.outputStream().use { writeResumePdf(resume, it) }
    return file
}

private suspend fun shareResume(context: Context, resume: Resume, pdf: Boolean) {
    val intent = Intent(Intent.ACTION_SEND)
    if (pdf) {
        val uri =
            withContext(Dispatchers.IO) {
                val file = exportResumePdf(context, resume)
                FileProvider.getUriForFile(context, context.packageName + ".files", file)
            }
        intent.type = PDF
        intent.putExtra(Intent.EXTRA_STREAM, uri)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    } else {
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, resume.asText())
    }
    context.startActivity(Intent.createChooser(intent, "Поделиться резюме"))
}

private suspend fun savePdf(
    context: Context,
    resume: Resume,
    uri: Uri,
    snackbar: SnackbarHostState,
) {
    withContext(Dispatchers.IO) {
        checkNotNull(context.contentResolver.openOutputStream(uri)).use {
            writeResumePdf(resume, it)
        }
    }
    snackbar.currentSnackbarData?.dismiss()
    val result = snackbar.showSnackbar("PDF сохранён", "Открыть", duration = SnackbarDuration.Long)
    if (result == SnackbarResult.ActionPerformed) {
        val intent =
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, PDF)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            context.startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            snackbar.showSnackbar("Для просмотра PDF установи приложение для чтения документов")
        }
    }
}

@Composable
internal fun ResumeExportActions(resume: Resume, snackbar: SnackbarHostState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var menu by remember { mutableStateOf(false) }

    fun launchExport(error: String, action: suspend () -> Unit) {
        scope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                snackbar.showSnackbar(error)
            }
        }
    }

    val createDocument =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(PDF)) { uri ->
            if (uri != null)
                launchExport("Не удалось сохранить PDF. Попробуй другую папку.") {
                    savePdf(context, resume, uri, snackbar)
                }
        }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Button(
            modifier = Modifier.weight(1f, fill = false),
            onClick = {
                launchExport("Не удалось открыть выбор папки") {
                    createDocument.launch(resume.pdfFileName())
                }
            },
            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp),
        ) {
            Text("Сохранить PDF", style = MaterialTheme.typography.labelLarge)
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Outlined.Share, contentDescription = "Поделиться резюме")
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                for (pdf in listOf(true, false)) {
                    DropdownMenuItem(
                        text = { Text(if (pdf) "Поделиться PDF" else "Поделиться текстом") },
                        leadingIcon = {
                            Icon(
                                if (pdf) Icons.Outlined.PictureAsPdf
                                else Icons.AutoMirrored.Outlined.Subject,
                                null,
                            )
                        },
                        onClick = {
                            menu = false
                            launchExport("Не удалось поделиться резюме") {
                                shareResume(context, resume, pdf)
                            }
                        },
                    )
                }
            }
        }
    }
}
