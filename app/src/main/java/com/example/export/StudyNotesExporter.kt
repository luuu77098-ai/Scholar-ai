package com.example.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.model.ChatMessage
import com.example.model.GradeLevel
import com.example.model.MessageRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object StudyNotesExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 44f
    private const val MARGIN_TOP = 48f
    private const val MARGIN_BOTTOM = 52f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - MARGIN_X * 2).toInt()

    fun buildSuggestedFileName(subjectName: String?, extension: String): String {
        val cleanSubject = (subjectName ?: "All_Subjects")
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "Study_Notes" }
            .take(32)
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "ScholarAI_${cleanSubject}_$stamp.$extension"
    }

    suspend fun exportAsText(
        context: Context,
        uri: Uri,
        messages: List<ChatMessage>,
        subjectName: String?,
        gradeLevel: GradeLevel
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val formatted = buildPlainTextNotes(messages, subjectName, gradeLevel)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(formatted.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: throw IOException("Unable to open output stream for selected file.")
            Unit
        }
    }

    suspend fun exportAsPdf(
        context: Context,
        uri: Uri,
        messages: List<ChatMessage>,
        subjectName: String?,
        gradeLevel: GradeLevel
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val document = PdfDocument()
            try {
                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(22, 56, 104)
                    textSize = 20f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(79, 89, 105)
                    textSize = 10.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                val studentLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(22, 56, 104)
                    textSize = 11.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val teacherLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(14, 124, 123)
                    textSize = 11.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(24, 32, 44)
                    textSize = 11f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(210, 206, 195)
                    strokeWidth = 0.8f
                }
                val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(120, 128, 140)
                    textSize = 9.5f
                }

                var pageNumber = 1
                var page = document.startPage(
                    PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                )
                var canvas = page.canvas
                var y = MARGIN_TOP

                fun drawFooter(targetCanvas: android.graphics.Canvas, number: Int) {
                    targetCanvas.drawText(
                        "ScholarAI Study Notes • Page $number",
                        MARGIN_X,
                        PAGE_HEIGHT - 22f,
                        footerPaint
                    )
                }

                fun startNewPage() {
                    drawFooter(canvas, pageNumber)
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(
                        PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    )
                    canvas = page.canvas
                    y = MARGIN_TOP
                }

                // Document Header
                val dateText = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date())
                val headerTitle = "ScholarAI Study Notes"
                canvas.drawText(headerTitle, MARGIN_X, y + 16f, titlePaint)
                y += 26f

                val subjectLine = "Subject: ${subjectName ?: "All Subjects"}   |   Level: ${gradeLevel.shortLabel}   |   $dateText"
                canvas.drawText(subjectLine, MARGIN_X, y + 10f, metaPaint)
                y += 18f
                canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, dividerPaint)
                y += 16f

                val exportMessages = messages.filter { it.text.isNotBlank() }
                exportMessages.forEach { msg ->
                    val roleTitle = if (msg.role == MessageRole.USER) {
                        "Student"
                    } else {
                        val subj = msg.subjectName?.let { " ($it)" }.orEmpty()
                        "ScholarAI Teacher$subj"
                    }
                    val labelPaint = if (msg.role == MessageRole.USER) studentLabelPaint else teacherLabelPaint

                    if (y + 28f > PAGE_HEIGHT - MARGIN_BOTTOM) {
                        startNewPage()
                    }

                    canvas.drawText(roleTitle, MARGIN_X, y + 11f, labelPaint)
                    y += 18f

                    val cleanBody = cleanMarkdownForExport(msg.text)
                    val paragraphs = cleanBody.split("\n")
                    paragraphs.forEach { paragraph ->
                        if (paragraph.isBlank()) {
                            y += 6f
                            if (y > PAGE_HEIGHT - MARGIN_BOTTOM) startNewPage()
                        } else {
                            val layout = StaticLayout.Builder
                                .obtain(paragraph, 0, paragraph.length, bodyPaint, CONTENT_WIDTH)
                                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                                .setLineSpacing(2f, 1.15f)
                                .setIncludePad(false)
                                .build()

                            for (lineIdx in 0 until layout.lineCount) {
                                val lineTop = layout.getLineTop(lineIdx)
                                val lineBottom = layout.getLineBottom(lineIdx)
                                val lineHeight = (lineBottom - lineTop).toFloat()

                                if (y + lineHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                                    startNewPage()
                                }

                                val lineStart = layout.getLineStart(lineIdx)
                                val lineEnd = layout.getLineEnd(lineIdx)
                                val lineText = paragraph.substring(lineStart, lineEnd).trimEnd('\n')
                                val lineLayout = StaticLayout.Builder
                                    .obtain(lineText, 0, lineText.length, bodyPaint, CONTENT_WIDTH)
                                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                                    .setIncludePad(false)
                                    .build()

                                canvas.save()
                                canvas.translate(MARGIN_X, y)
                                lineLayout.draw(canvas)
                                canvas.restore()
                                y += lineHeight + 2f
                            }
                        }
                    }

                    y += 8f
                    if (y + 8f <= PAGE_HEIGHT - MARGIN_BOTTOM) {
                        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, dividerPaint)
                        y += 12f
                    }
                }

                drawFooter(canvas, pageNumber)
                document.finishPage(page)

                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    document.writeTo(stream)
                    stream.flush()
                } ?: throw IOException("Unable to open output stream for PDF file.")
            } finally {
                document.close()
            }
            Unit
        }
    }

    private fun buildPlainTextNotes(
        messages: List<ChatMessage>,
        subjectName: String?,
        gradeLevel: GradeLevel
    ): String = buildString {
        val dateText = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date())
        appendLine("========================================")
        appendLine("ScholarAI Study Notes")
        appendLine("Subject: ${subjectName ?: "All Subjects"}")
        appendLine("Level: ${gradeLevel.label}")
        appendLine("Exported: $dateText")
        appendLine("========================================")
        appendLine()

        messages.filter { it.text.isNotBlank() }.forEach { msg ->
            val roleLabel = if (msg.role == MessageRole.USER) {
                "STUDENT"
            } else {
                val subj = msg.subjectName?.let { " ($it)" }.orEmpty()
                "SCHOLARAI TEACHER$subj"
            }
            appendLine("--- $roleLabel ---")
            if (msg.hasImage) {
                appendLine("[Attached problem photo]")
            }
            appendLine(cleanMarkdownForExport(msg.text))
            appendLine()
        }
    }

    private fun cleanMarkdownForExport(raw: String): String {
        return raw
            .replace("**", "")
            .replace("`", "")
            .lines()
            .joinToString("\n") { line ->
                val t = line.trimStart()
                when {
                    t.startsWith("### ") -> t.removePrefix("### ")
                    t.startsWith("## ") -> t.removePrefix("## ")
                    t.startsWith("# ") -> t.removePrefix("# ")
                    t.startsWith("- ") -> "• ${t.removePrefix("- ")}"
                    t.startsWith("* ") -> "• ${t.removePrefix("* ")}"
                    else -> line
                }
            }
    }
}
