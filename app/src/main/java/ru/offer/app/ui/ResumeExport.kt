package ru.offer.app.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import ru.offer.app.data.Resume
import ru.offer.app.data.asText

/** Opens the Android share sheet with the resume as plain text or as a PDF file. */
fun shareResume(context: Context, resume: Resume, asPdf: Boolean) {
    val intent =
        if (asPdf) {
            val file = exportResumePdf(context, resume)
            val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
            Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, resume.asText())
            }
        }
    context.startActivity(Intent.createChooser(intent, if (asPdf) "Резюме PDF" else "Резюме"))
}

private const val PAGE_WIDTH = 595 // A4 in PostScript points
private const val PAGE_HEIGHT = 842
private const val MARGIN_LEFT = 48f
private const val FIRST_LINE_Y = 60f
private const val LINE_HEIGHT = 17f
private const val LINES_PER_PAGE = 42
private const val TEXT_WIDTH = 499f

/** Renders the resume into `cache/exports/resume.pdf`, wrapping lines and adding pages. */
fun exportResumePdf(context: Context, resume: Resume): File {
    val file = File(File(context.cacheDir, "exports").apply { mkdirs() }, "resume.pdf")
    val paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 12f
            color = Color.BLACK
        }
    val document = PdfDocument()
    try {
        wrapLines(resume.asText(), paint).chunked(LINES_PER_PAGE).forEachIndexed { index, lines ->
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, index + 1).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            lines.forEachIndexed { n, line ->
                page.canvas.drawText(line, MARGIN_LEFT, FIRST_LINE_Y + n * LINE_HEIGHT, paint)
            }
            document.finishPage(page)
        }
        file.outputStream().use { document.writeTo(it) }
    } finally {
        document.close()
    }
    return file
}

/** Splits [text] into lines that fit [TEXT_WIDTH], breaking at spaces when possible. */
private fun wrapLines(text: String, paint: Paint): List<String> {
    val result = mutableListOf<String>()
    text.lines().forEach { line ->
        var remaining = line
        while (remaining.isNotEmpty()) {
            val fits = paint.breakText(remaining, true, TEXT_WIDTH, null).coerceAtLeast(1)
            val end =
                if (fits < remaining.length) {
                    remaining.take(fits).lastIndexOf(' ').takeIf { it > 0 } ?: fits
                } else {
                    fits
                }
            result.add(remaining.take(end))
            remaining = remaining.drop(end).trimStart()
        }
        if (line.isEmpty()) result.add("")
    }
    return result
}
