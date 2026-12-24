package ru.offer.app.ui

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import java.io.OutputStream
import ru.offer.app.data.Resume
import ru.offer.app.data.sections

// A4, in PostScript points. The footer has its own margin on multi-page documents.
private const val WIDTH = 595
private const val HEIGHT = 842
private const val MARGIN = 46
private const val TEXT_WIDTH = WIDTH - 2 * MARGIN
private const val BOTTOM = HEIGHT - 58
private const val ACCENT = 0xFF14533E.toInt()
private const val INK = 0xFF192723.toInt()
private const val MUTED = 0xFF41564F.toInt()

private fun font(size: Float, color: Int, bold: Boolean = false) =
    TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.LINEAR_TEXT_FLAG).apply {
        textSize = size
        this.color = color
        // Keep Latin keywords like "Retrofit" searchable even in readers that preserve ligatures.
        fontFeatureSettings = "'liga' 0, 'clig' 0"
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

private class ResumeLayout {
    private val nameFont = font(26f, INK, bold = true)
    private val roleFont = font(16f, ACCENT, bold = true)
    private val contactsFont = font(11f, MUTED)
    private val sectionFont = font(14f, ACCENT, bold = true)
    private val bodyFont = font(11.5f, INK)
    private val footerFont = font(9.5f, MUTED)
    private val rule =
        Paint().apply {
            color = 0xFFB8CEC5.toInt()
            strokeWidth = 0.75f
        }
    private val pages = mutableListOf(mutableListOf<Line>())
    private var y = MARGIN

    private data class Line(val text: String, val paint: TextPaint, val x: Int, val top: Int)

    private fun reserve(space: Int) {
        if (y + space > BOTTOM) {
            pages.add(mutableListOf())
            y = MARGIN
        }
    }

    private fun gap(points: Int) {
        if (pages.last().isNotEmpty()) y += points
    }

    // Let Android break long words and Unicode clusters. Draw only the lines on each page so
    // PDF readers can search and copy text without also extracting clipped lines from other pages.
    private fun paragraph(text: String, paint: TextPaint, spacing: Int, indent: Int = 0) {
        val layout =
            StaticLayout.Builder.obtain(text, 0, text.length, paint, TEXT_WIDTH - indent)
                .setIncludePad(false)
                .build()
        for (i in 0 until layout.lineCount) {
            // Keep at least two lines together at both ends of a long paragraph.
            val remaining = layout.lineCount - i
            val keep =
                when {
                    remaining <= 3 -> remaining
                    i == 0 -> 2
                    else -> 1
                }
            reserve(spacing * keep)
            val line = text.substring(layout.getLineStart(i), layout.getLineEnd(i)).trimEnd()
            pages.last().add(Line(line, paint, MARGIN + if (i == 0) 0 else indent, y))
            y += spacing
        }
    }

    fun compose(resume: Resume) {
        val name = resume.name.trim()
        val role = resume.title.trim()
        paragraph(name.ifEmpty { role.ifEmpty { "Резюме" } }, nameFont, 33)
        if (name.isNotEmpty() && role.isNotEmpty()) {
            gap(3)
            paragraph(role, roleFont, 22)
        }
        if (resume.contacts.isNotBlank()) {
            gap(7)
            paragraph(resume.contacts.trim(), contactsFont, 16)
        }

        for ((heading, content) in resume.sections()) {
            gap(20)
            // Do not leave a heading at the bottom of a page without the following text.
            reserve(25 + 3 * 16)
            paragraph(heading, sectionFont, 25)
            var blank = false
            content.trim().lineSequence().forEachIndexed { index, line ->
                val value = line.trim()
                if (value.isEmpty()) {
                    blank = true
                } else {
                    if (index > 0) gap(if (blank) 10 else 3)
                    val bullet = value.startsWith("• ") || value.startsWith("- ")
                    paragraph(value, bodyFont, 16, if (bullet) 10 else 0)
                    blank = false
                }
            }
        }
    }

    fun draw(document: PdfDocument, resume: Resume) {
        for ((index, lines) in pages.withIndex()) {
            val info = PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, index + 1).create()
            val page = document.startPage(info)
            try {
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                for (line in lines) {
                    val baseline = line.top - line.paint.ascent()
                    canvas.drawText(line.text, line.x.toFloat(), baseline, line.paint)
                    if (line.paint === sectionFont) {
                        val start = MARGIN + sectionFont.measureText(line.text) + 12f
                        canvas.drawLine(
                            start,
                            baseline - 5f,
                            (WIDTH - MARGIN).toFloat(),
                            baseline - 5f,
                            rule,
                        )
                    }
                }
                if (pages.size > 1) footer(canvas, resume, index + 1)
            } finally {
                document.finishPage(page)
            }
        }
    }

    private fun footer(canvas: Canvas, resume: Resume, page: Int) {
        val label =
            listOf(resume.name, resume.title)
                .filter(String::isNotBlank)
                .joinToString("  /  ")
                .replace(Regex("\\s+"), " ")
        val caption =
            TextUtils.ellipsize(label, footerFont, TEXT_WIDTH - 80f, TextUtils.TruncateAt.END)
        val counter = "$page / ${pages.size}"
        val left = MARGIN.toFloat()
        val right = WIDTH - left
        canvas.drawLine(left, HEIGHT - 46f, right, HEIGHT - 46f, rule)
        canvas.drawText(caption.toString(), left, HEIGHT - 30f, footerFont)
        canvas.drawText(counter, right - footerFont.measureText(counter), HEIGHT - 30f, footerFont)
    }
}

internal fun writeResumePdf(resume: Resume, output: OutputStream) {
    val document = PdfDocument()
    try {
        ResumeLayout().apply {
            compose(resume)
            draw(document, resume)
        }
        document.writeTo(output)
    } finally {
        document.close()
    }
}
