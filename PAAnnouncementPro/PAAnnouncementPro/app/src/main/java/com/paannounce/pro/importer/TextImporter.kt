package com.paannounce.pro.importer

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.util.zip.ZipInputStream

data class Imported(val name: String, val text: String)

/** Extracts plain text from TXT, PDF and DOCX files. Everything runs on-device, offline. */
object TextImporter {

    fun extract(context: Context, uri: Uri): Result<Imported> = runCatching {
        val name = displayName(context, uri)
        val lower = name.lowercase()
        val text = when {
            lower.endsWith(".pdf") -> pdfText(context, uri)
            lower.endsWith(".docx") -> docxText(context, uri)
            else -> txtText(context, uri)
        }.trim()
        if (text.isEmpty()) {
            error("No readable text found in $name (scanned PDFs / images are not supported).")
        }
        Imported(name, text)
    }

    private fun open(context: Context, uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri) ?: error("Cannot open file")

    private fun txtText(context: Context, uri: Uri): String =
        open(context, uri).use { it.readBytes().toString(Charsets.UTF_8) }

    private fun pdfText(context: Context, uri: Uri): String {
        PDFBoxResourceLoader.init(context.applicationContext)
        return open(context, uri).use { input ->
            PDDocument.load(input).use { doc -> PDFTextStripper().getText(doc) }
        }
    }

    private fun docxText(context: Context, uri: Uri): String {
        ZipInputStream(open(context, uri)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (entry.name == "word/document.xml") return parseDocx(zip)
                entry = zip.nextEntry
            }
        }
        error("Not a valid .docx file")
    }

    private fun parseDocx(input: InputStream): String {
        val parser = Xml.newPullParser()
        parser.setInput(input, "UTF-8")
        val sb = StringBuilder()
        var inText = false
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "w:t" -> inText = true
                    "w:tab" -> sb.append(' ')
                    "w:br" -> sb.append('\n')
                }
                XmlPullParser.TEXT -> if (inText) sb.append(parser.text)
                XmlPullParser.END_TAG -> when (parser.name) {
                    "w:t" -> inText = false
                    "w:p" -> sb.append('\n')
                }
            }
            event = parser.next()
        }
        return sb.toString()
    }

    private fun displayName(context: Context, uri: Uri): String {
        context.contentResolver.query(
            uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
        )?.use { c ->
            if (c.moveToFirst()) {
                val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (i >= 0) return c.getString(i) ?: "document"
            }
        }
        return uri.lastPathSegment ?: "document"
    }
}
