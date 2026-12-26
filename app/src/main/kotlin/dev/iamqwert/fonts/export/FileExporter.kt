package dev.iamqwert.fonts.export

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

object FileExporter {

    fun copyText(context: Context, label: String, text: String) {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    suspend fun saveToDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        subDir: String = "Fonts",
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            val safeFileName = sanitizeFileName(fileName)
            val safeSubDir = sanitizeSubDir(subDir)
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, safeFileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$safeSubDir")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Failed to create MediaStore entry")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: error("Failed to open output stream")

                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (t: Throwable) {
                resolver.delete(uri, null, null)
                throw t
            }
            "/${Environment.DIRECTORY_DOWNLOADS}/$safeSubDir/$safeFileName"
        }
    }

    suspend fun shareBytes(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
    ): Result<Unit> = runCatchingCancellable {
        val safeFileName = sanitizeFileName(fileName)
        val uri = withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, safeFileName)
            val dirCanonical = dir.canonicalPath
            val fileCanonical = file.canonicalPath
            require(fileCanonical.startsWith(dirCanonical + File.separator)) {
                "Invalid export file path"
            }
            file.writeBytes(bytes)
            pruneExportCache(dir)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(safeFileName, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, safeFileName).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        withContext(Dispatchers.Main) {
            context.startActivity(chooser)
        }
    }

    private inline fun <T> runCatchingCancellable(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        Result.failure(t)
    }

    private fun pruneExportCache(dir: File) {
        val files = dir.listFiles()?.filter { it.isFile } ?: return
        if (files.size <= MAX_SHARED_EXPORT_FILES) return
        files.sortedByDescending { it.lastModified() }
            .drop(MAX_SHARED_EXPORT_FILES)
            .forEach { it.delete() }
    }

    internal fun sanitizeFileName(raw: String, fallback: String = "export"): String {
        val cleaned = raw
            .replace('\\', '_')
            .replace('/', '_')
            .replace("..", "_")
            .filter { it.code >= 32 }
            .replace(INVALID_FILENAME_CHARS, "_")
            .replace(MULTI_UNDERSCORE, "_")
            .trim()
            .trim('.', '_')
            .take(MAX_FILENAME_LENGTH)
        return if (cleaned.isBlank() || cleaned.all { it == '_' || it == '.' }) fallback else cleaned
    }

    internal fun sanitizeSubDir(raw: String, fallback: String = "Fonts"): String {
        val segments = raw.split('/', '\\')
            .map { seg ->
                seg.replace("..", "")
                    .filter { it.code >= 32 }
                    .replace(INVALID_FILENAME_CHARS, "_")
                    .trim()
                    .trim('.')
            }
            .filter { it.isNotBlank() }
        return if (segments.isEmpty()) fallback else segments.joinToString("/")
    }

    private const val MAX_SHARED_EXPORT_FILES = 20
    private const val MAX_FILENAME_LENGTH = 100
    private val INVALID_FILENAME_CHARS = Regex("""[:*?"<>|]""")
    private val MULTI_UNDERSCORE = Regex("""_+""")

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    /**
     * Renders a Material Symbols glyph directly from the variable Typeface for pixel-accurate PNG export
     * that matches arbitrary fractional FILL/wght/GRAD/opsz sliders 1:1.
     */
    fun renderSymbolPng(
        glyph: String,
        typeface: Typeface,
        sizePx: Int = 512,
        tintColor: Int = Color.BLACK,
        backgroundColor: Int = Color.TRANSPARENT,
    ): ByteArray {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        if (backgroundColor != Color.TRANSPARENT) {
            canvas.drawColor(backgroundColor)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            color = tintColor
            textAlign = Paint.Align.CENTER
            textSize = sizePx * 0.82f
        }
        val metrics = paint.fontMetrics
        val baseline = sizePx / 2f - (metrics.ascent + metrics.descent) / 2f
        canvas.drawText(glyph, sizePx / 2f, baseline, paint)

        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        bitmap.recycle()
        return stream.toByteArray()
    }
}
