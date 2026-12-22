package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageStorageHelper {

    fun copyUriToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "images").apply { mkdirs() }
            val dest = File(dir, "img_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                val bitmap = BitmapFactory.decodeStream(input)
                if (bitmap != null) {
                    val scaled = scaleBitmap(bitmap, maxDim = 960)
                    FileOutputStream(dest).use { out ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
                    }
                    if (scaled !== bitmap) bitmap.recycle()
                    dest.absolutePath
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun encodeThumbnailBase64(localPath: String?): String? {
        if (localPath.isNullOrBlank()) return null
        val file = File(localPath)
        if (!file.exists()) return null
        return try {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            val thumb = scaleBitmap(bitmap, maxDim = 280)
            val baos = ByteArrayOutputStream()
            thumb.compress(Bitmap.CompressFormat.JPEG, 60, baos)
            if (thumb !== bitmap) bitmap.recycle()
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun saveBase64Thumbnail(context: Context, key: String, base64: String?): String? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            val dir = File(context.filesDir, "remote_images").apply { mkdirs() }
            val safeKey = key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(dir, "$safeKey.jpg")
            FileOutputStream(file).use { it.write(bytes) }
            file.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    private fun scaleBitmap(source: Bitmap, maxDim: Int): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= maxDim && h <= maxDim) return source
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }
}
