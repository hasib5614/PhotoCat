package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class PhotocardExportResult(
    val internalFile: File,
    val aspectRatio: Float,
    val savedToDeviceGallery: Boolean
)

object PhotocardExporter {

    private fun prepareExportBitmap(rawBitmap: Bitmap, targetWidth: Int = 1080): Bitmap {
        val safeSrc = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            rawBitmap.config == Bitmap.Config.HARDWARE
        ) {
            rawBitmap.copy(Bitmap.Config.ARGB_8888, false) ?: rawBitmap
        } else {
            rawBitmap
        }
        val ratio = safeSrc.height.toFloat() / safeSrc.width.coerceAtLeast(1).toFloat()
        val outW = targetWidth
        val outH = (targetWidth * ratio).toInt().coerceAtLeast(320)
        val scaled = Bitmap.createScaledBitmap(safeSrc, outW, outH, true)

        // Flatten onto opaque white/dark background for crisp JPEG
        val flattened = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(flattened)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(scaled, 0f, 0f, null)
        return flattened
    }

    suspend fun saveBitmap(
        context: Context,
        rawBitmap: Bitmap
    ): Result<PhotocardExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = prepareExportBitmap(rawBitmap, targetWidth = 1080)
            val creationsDir = File(context.filesDir, "creations").apply { mkdirs() }
            val fileName = "photocat_card_${System.currentTimeMillis()}.jpg"
            val outFile = File(creationsDir, fileName)

            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
            }

            val savedGallery = writeToMediaStore(context, bitmap, fileName)
            val aspect = bitmap.width.toFloat() / bitmap.height.coerceAtLeast(1).toFloat()

            PhotocardExportResult(
                internalFile = outFile,
                aspectRatio = aspect,
                savedToDeviceGallery = savedGallery
            )
        }
    }

    suspend fun createShareIntent(
        context: Context,
        rawBitmap: Bitmap,
        chooserTitle: String = "Share Photocard"
    ): Result<Intent> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = prepareExportBitmap(rawBitmap, targetWidth = 1080)
            val shareDir = File(context.cacheDir, "shared_photos").apply { mkdirs() }
            val file = File(shareDir, "photocat_share_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
            }
            buildShareIntent(context, file, chooserTitle)
        }
    }

    fun buildShareIntent(
        context: Context,
        file: File,
        chooserTitle: String = "Share Photocard"
    ): Intent {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, chooserTitle)
    }

    private fun writeToMediaStore(
        context: Context,
        bitmap: Bitmap,
        fileName: String
    ): Boolean {
        return runCatching {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/PhotoCat"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            resolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 94, stream)
            } ?: return false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }
}
