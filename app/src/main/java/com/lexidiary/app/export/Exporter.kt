package com.lexidiary.app.export

import android.content.Context
import com.lexidiary.app.data.DiaryEntry
import com.lowagie.text.Document
import com.lowagie.text.Paragraph
import com.lowagie.text.pdf.PdfWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.io.File
import java.io.FileOutputStream

object Exporter {
    fun exportToTxt(context: Context, entries: List<DiaryEntry>): File {
        val file = File(context.cacheDir, "lexidiary_export.txt")
        file.writeText(entries.joinToString("\n\n") { "${it.timestamp}:\n${it.transcription}" })
        return file
    }

    fun exportToJson(context: Context, entries: List<DiaryEntry>): File {
        val file = File(context.cacheDir, "lexidiary_export.json")
        val moshi = Moshi.Builder().build()
        val adapter = moshi.adapter<List<DiaryEntry>>(Types.newParameterizedType(List::class.java, DiaryEntry::class.java))
        file.writeText(adapter.toJson(entries))
        return file
    }

    fun exportToPdf(context: Context, entries: List<DiaryEntry>): File {
        val file = File(context.cacheDir, "lexidiary_export.pdf")
        val document = Document()
        PdfWriter.getInstance(document, FileOutputStream(file))
        document.open()
        entries.forEach { entry ->
            document.add(Paragraph(entry.timestamp.toString()))
            document.add(Paragraph(entry.transcription))
            document.add(Paragraph(" "))
        }
        document.close()
        return file
    }
}


