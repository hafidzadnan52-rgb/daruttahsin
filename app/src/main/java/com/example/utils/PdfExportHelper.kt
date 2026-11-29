package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.SessionRecord
import com.example.model.Student
import com.example.model.formatDateIndo
import com.example.model.getActivityDetail
import com.example.model.getActivityLabel
import com.example.model.getAvgProgress
import com.example.model.getOverallQuranProgress
import com.example.model.getSessionsForStudent
import java.io.File
import java.io.FileOutputStream

object PdfExportHelper {

    fun exportStudentReport(
        context: Context,
        student: Student,
        sessions: List<SessionRecord>
    ): File? {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(45, 90, 69)
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
        }
        val subPaint = Paint().apply {
            color = Color.rgb(34, 43, 38)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(55, 65, 60)
            textSize = 10.5f
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(110, 125, 118)
            textSize = 9.5f
        }
        val linePaint = Paint().apply {
            color = Color.rgb(215, 224, 218)
            strokeWidth = 1f
        }

        var y = 48f
        canvas.drawText("LAPORAN TAHFIZH DARUTTAHSIN", 40f, y, titlePaint)
        y += 22f
        canvas.drawText("Santri: ${student.name} (${student.studentClass})", 40f, y, subPaint)
        y += 16f
        val q = getOverallQuranProgress(student.id, sessions)
        canvas.drawText(
            "Hafalan: ${student.currentHafalan} | Total Ziyadah: ${student.totalZiyadah} ayat (${q.percent}% Al-Qur'an) | Kehadiran: ${student.attendance}",
            40f,
            y,
            mutedPaint
        )
        y += 14f
        canvas.drawLine(40f, y, pageWidth - 40f, y, linePaint)
        y += 20f

        val stuSessions = getSessionsForStudent(student.id, sessions)
        if (stuSessions.isEmpty()) {
            canvas.drawText("Belum ada catatan sesi kegiatan.", 40f, y, bodyPaint)
        } else {
            for (ses in stuSessions) {
                if (y > pageHeight - 60f) {
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    y = 48f
                }
                canvas.drawText(formatDateIndo(ses.date), 40f, y, subPaint)
                y += 15f
                for (a in ses.activities) {
                    if (y > pageHeight - 50f) {
                        doc.finishPage(page)
                        pageNum++
                        page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                        canvas = page.canvas
                        y = 48f
                    }
                    val line = "• ${getActivityLabel(a.type)}: ${getActivityDetail(a)} (Nilai ${a.rating}/5)"
                    canvas.drawText(line.take(90), 50f, y, bodyPaint)
                    y += 14f
                    if (a.notes.isNotBlank()) {
                        canvas.drawText("   Catatan: ${a.notes}".take(88), 54f, y, mutedPaint)
                        y += 13f
                    }
                }
                y += 6f
            }
        }
        doc.finishPage(page)

        return writePdfAndShare(context, doc, "Laporan_${student.name.replace(" ", "_")}.pdf")
    }

    fun exportAllStudentsReport(
        context: Context,
        students: List<Student>,
        sessions: List<SessionRecord>
    ): File? {
        val doc = PdfDocument()
        val pageWidth = 842
        val pageHeight = 595
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(45, 90, 69)
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
        }
        val headerPaint = Paint().apply {
            color = Color.rgb(34, 43, 38)
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(55, 65, 60)
            textSize = 10.5f
        }
        val linePaint = Paint().apply {
            color = Color.rgb(215, 224, 218)
            strokeWidth = 1f
        }

        var y = 48f
        canvas.drawText("LAPORAN BULANAN SANTRI — DARUTTAHSIN", 40f, y, titlePaint)
        y += 28f
        canvas.drawText("Nama", 40f, y, headerPaint)
        canvas.drawText("Kelas", 180f, y, headerPaint)
        canvas.drawText("Hafalan Saat Ini", 370f, y, headerPaint)
        canvas.drawText("Ziyadah", 570f, y, headerPaint)
        canvas.drawText("Hadir", 645f, y, headerPaint)
        canvas.drawText("Progres", 720f, y, headerPaint)
        y += 8f
        canvas.drawLine(40f, y, pageWidth - 40f, y, linePaint)
        y += 18f

        for (s in students) {
            if (y > pageHeight - 48f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
            val q = getOverallQuranProgress(s.id, sessions)
            canvas.drawText(s.name.take(22), 40f, y, bodyPaint)
            canvas.drawText(s.studentClass.take(26), 180f, y, bodyPaint)
            canvas.drawText(s.currentHafalan.take(30), 370f, y, bodyPaint)
            canvas.drawText("${s.totalZiyadah} ayat", 570f, y, bodyPaint)
            canvas.drawText(s.attendance, 645f, y, bodyPaint)
            canvas.drawText("${getAvgProgress(s)}% (${q.percent}%)", 720f, y, bodyPaint)
            y += 20f
        }
        doc.finishPage(page)

        return writePdfAndShare(context, doc, "Laporan_Daruttahsin.pdf")
    }

    private fun writePdfAndShare(context: Context, doc: PdfDocument, fileName: String): File? {
        return runCatching {
            val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { fos -> doc.writeTo(fos) }
            doc.close()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Bagikan / Buka PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            outFile
        }.getOrElse {
            runCatching { doc.close() }
            null
        }
    }
}
