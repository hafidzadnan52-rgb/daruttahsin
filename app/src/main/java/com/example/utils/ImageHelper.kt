package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.min
import kotlin.math.roundToInt

object ImageHelper {

    fun createTempCameraUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun compressUriToDataUrl(
        context: Context,
        uri: Uri,
        maxWidth: Int = 900,
        quality: Int = 78
    ): String? {
        return runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            val scaled = if (original.width > maxWidth) {
                val h = ((original.height.toFloat() * maxWidth) / original.width).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(original, maxWidth, h, true)
            } else {
                original
            }
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (scaled != original) original.recycle()
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$encoded"
        }.getOrNull()
    }

    fun cropSquareToDataUrl(
        context: Context,
        uri: Uri,
        sizePx: Int = 320,
        quality: Int = 74
    ): String? {
        return runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            val side = min(original.width, original.height)
            val x = (original.width - side) / 2
            val y = (original.height - side) / 2
            val cropped = Bitmap.createBitmap(original, x, y, side, side)
            val scaled = Bitmap.createScaledBitmap(cropped, sizePx, sizePx, true)
            if (cropped != original) original.recycle()
            if (scaled != cropped) cropped.recycle()
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            scaled.recycle()
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$encoded"
        }.getOrNull()
    }

    fun decodeDataUrlBitmap(dataUrl: String?): Bitmap? {
        if (dataUrl.isNullOrBlank() || !dataUrl.startsWith("data:image")) return null
        val commaIdx = dataUrl.indexOf(',')
        if (commaIdx <= 0) return null
        return runCatching {
            val b64 = dataUrl.substring(commaIdx + 1)
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }
}
