package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class ExportResult(
    val internalFile: File,
    val aspectRatio: Float,
    val savedToDeviceGallery: Boolean
)

object PhotoEditorEngine {

    /**
     * Builds the combined Android ColorMatrix for preset + fine-tune adjustments.
     * Used identically by both the Compose live preview and the Bitmap exporter.
     */
    fun buildCombinedColorMatrixArray(state: StudioEditState): FloatArray {
        val result = ColorMatrix(state.filter.matrixValues.copyOf())

        // Saturation
        val satMatrix = ColorMatrix()
        satMatrix.setSaturation(state.saturation.coerceIn(0f, 2f))
        result.postConcat(satMatrix)

        // Contrast + Brightness
        val c = state.contrast.coerceIn(0.5f, 1.8f)
        val translate = ((-0.5f * c + 0.5f) * 255f) + (state.brightness * 180f)
        val contrastBrightness = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, translate,
                0f, c, 0f, 0f, translate,
                0f, 0f, c, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        result.postConcat(contrastBrightness)

        // Warmth (shifts red/green slightly up & blue down when positive)
        val w = state.warmth.coerceIn(-0.5f, 0.5f) * 48f
        if (w != 0f) {
            val warmthMatrix = ColorMatrix(
                floatArrayOf(
                    1f, 0f, 0f, 0f, w,
                    0f, 1f, 0f, 0f, w * 0.25f,
                    0f, 0f, 1f, 0f, -w,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            result.postConcat(warmthMatrix)
        }

        return result.array
    }

    private suspend fun loadSourceBitmap(context: Context, source: PhotoSource): Bitmap {
        val request = ImageRequest.Builder(context)
            .data(source.toCoilModel())
            .allowHardware(false)
            .size(1600)
            .build()
        val result = context.imageLoader.execute(request)
        if (result is SuccessResult) {
            val drawable = result.drawable
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                return drawable.bitmap
            }
            val w = drawable.intrinsicWidth.coerceAtLeast(512)
            val h = drawable.intrinsicHeight.coerceAtLeast(512)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, w, h)
            drawable.draw(canvas)
            return bmp
        }
        error("Could not decode photo")
    }

    suspend fun renderAndSave(
        context: Context,
        state: StudioEditState,
        saveToGallery: Boolean = true
    ): Result<ExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val sourceBitmap = loadSourceBitmap(context, state.sourcePhoto.source)
            val rendered = renderEditedBitmap(context, sourceBitmap, state)

            val creationsDir = File(context.filesDir, "creations").apply { mkdirs() }
            val isPng = state.cropPreset.isCircle && state.frameStyle == StudioFrameStyle.NONE
            val ext = if (isPng) "png" else "jpg"
            val fileName = "photocat_${System.currentTimeMillis()}.$ext"
            val outFile = File(creationsDir, fileName)

            FileOutputStream(outFile).use { stream ->
                val format = if (isPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                rendered.compress(format, if (isPng) 100 else 92, stream)
            }

            val exportedToGallery = if (saveToGallery) {
                writeToMediaStore(context, rendered, fileName, isPng)
            } else {
                false
            }

            val ratio = rendered.width.toFloat() / rendered.height.coerceAtLeast(1).toFloat()
            ExportResult(
                internalFile = outFile,
                aspectRatio = ratio,
                savedToDeviceGallery = exportedToGallery
            )
        }
    }

    suspend fun shareEditedPhoto(
        context: Context,
        state: StudioEditState
    ): Result<Intent> = withContext(Dispatchers.IO) {
        runCatching {
            val sourceBitmap = loadSourceBitmap(context, state.sourcePhoto.source)
            val rendered = renderEditedBitmap(context, sourceBitmap, state)
            val shareDir = File(context.cacheDir, "shared_photos").apply { mkdirs() }
            val isPng = state.cropPreset.isCircle && state.frameStyle == StudioFrameStyle.NONE
            val ext = if (isPng) "png" else "jpg"
            val mime = if (isPng) "image/png" else "image/jpeg"
            val shareFile = File(shareDir, "photocat_share_${System.currentTimeMillis()}.$ext")
            FileOutputStream(shareFile).use { out ->
                val format = if (isPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                rendered.compress(format, if (isPng) 100 else 92, out)
            }
            buildShareIntent(context, shareFile, mime)
        }
    }

    fun shareExistingFile(context: Context, file: File): Intent {
        val mime = if (file.extension.equals("png", ignoreCase = true)) "image/png" else "image/jpeg"
        return buildShareIntent(context, file, mime)
    }

    suspend fun shareCatPhoto(context: Context, photo: CatPhoto): Result<Intent> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = loadSourceBitmap(context, photo.source)
            val shareDir = File(context.cacheDir, "shared_photos").apply { mkdirs() }
            val shareFile = File(shareDir, "photocat_${photo.id.take(16)}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(shareFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            buildShareIntent(context, shareFile, "image/jpeg")
        }
    }

    private fun buildShareIntent(context: Context, file: File, mime: String): Intent {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share PhotoCat")
    }

    private fun renderEditedBitmap(
        context: Context,
        src: Bitmap,
        state: StudioEditState
    ): Bitmap {
        val rotatedW = if (state.rotationDegrees % 180 != 0) src.height else src.width
        val rotatedH = if (state.rotationDegrees % 180 != 0) src.width else src.height
        val naturalRatio = rotatedW.toFloat() / rotatedH.coerceAtLeast(1).toFloat()
        val targetRatio = state.cropPreset.ratio ?: naturalRatio

        val maxSide = 1440
        val photoW: Int
        val photoH: Int
        if (targetRatio >= 1f) {
            photoW = maxSide
            photoH = (maxSide / targetRatio).roundToInt().coerceAtLeast(320)
        } else {
            photoH = maxSide
            photoW = (maxSide * targetRatio).roundToInt().coerceAtLeast(320)
        }

        // Compute outer frame dimensions
        val padSide: Int
        val padTop: Int
        val padBottom: Int
        val frameBgColor: Int?
        when (state.frameStyle) {
            StudioFrameStyle.NONE -> {
                padSide = 0; padTop = 0; padBottom = 0; frameBgColor = null
            }
            StudioFrameStyle.POLAROID -> {
                val base = min(photoW, photoH)
                padSide = (base * 0.065f).roundToInt()
                padTop = padSide
                padBottom = (base * 0.22f).roundToInt()
                frameBgColor = Color.parseColor("#FCF9F4")
            }
            StudioFrameStyle.GALLERY -> {
                val base = min(photoW, photoH)
                padSide = (base * 0.085f).roundToInt()
                padTop = padSide
                padBottom = padSide
                frameBgColor = Color.parseColor("#F4EDE3")
            }
            StudioFrameStyle.OBSIDIAN -> {
                val base = min(photoW, photoH)
                padSide = (base * 0.075f).roundToInt()
                padTop = padSide
                padBottom = padSide
                frameBgColor = Color.parseColor("#1B1612")
            }
        }

        val outW = photoW + padSide * 2
        val outH = photoH + padTop + padBottom
        val output = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        if (frameBgColor != null) {
            canvas.drawColor(frameBgColor)
        } else if (!state.cropPreset.isCircle) {
            canvas.drawColor(Color.parseColor("#1B1612"))
        }

        val photoRect = RectF(
            padSide.toFloat(),
            padTop.toFloat(),
            (padSide + photoW).toFloat(),
            (padTop + photoH).toFloat()
        )

        canvas.save()
        if (state.cropPreset.isCircle) {
            val clipPath = Path().apply {
                addOval(photoRect, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
        } else {
            canvas.clipRect(photoRect)
        }

        // Fit-cover scale from rotated source into photoRect
        val coverScale = max(photoW.toFloat() / rotatedW, photoH.toFloat() / rotatedH)
        val totalScale = coverScale * state.zoom.coerceIn(1f, 3f)

        val cx = photoRect.centerX() + (state.panX * photoW * 0.45f)
        val cy = photoRect.centerY() + (state.panY * photoH * 0.45f)

        canvas.translate(cx, cy)
        canvas.rotate(state.rotationDegrees.toFloat())
        val flipSign = if (state.flipHorizontal) -1f else 1f
        canvas.scale(totalScale * flipSign, totalScale)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(buildCombinedColorMatrixArray(state))
        }
        canvas.drawBitmap(src, -src.width / 2f, -src.height / 2f, paint)
        canvas.restore()

        // Draw subtle inner border for framed modes
        if (state.frameStyle != StudioFrameStyle.NONE && !state.cropPreset.isCircle) {
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(2f, photoW * 0.002f)
                color = if (state.frameStyle == StudioFrameStyle.OBSIDIAN) {
                    Color.argb(60, 255, 240, 224)
                } else {
                    Color.argb(28, 31, 25, 21)
                }
            }
            canvas.drawRect(photoRect, strokePaint)
        }

        // Draw Polaroid caption
        if (state.frameStyle == StudioFrameStyle.POLAROID && state.caption.isNotBlank()) {
            val serif = runCatching {
                ResourcesCompat.getFont(context, R.font.playfair_display)
            }.getOrNull() ?: Typeface.SERIF

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2B231D")
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(serif, Typeface.ITALIC)
                textSize = (padBottom * 0.28f).coerceAtLeast(28f)
            }
            val textY = photoRect.bottom + (padBottom * 0.58f)
            canvas.drawText(state.caption.trim(), outW / 2f, textY, textPaint)
        }

        return output
    }

    private fun writeToMediaStore(
        context: Context,
        bitmap: Bitmap,
        fileName: String,
        isPng: Boolean
    ): Boolean {
        return runCatching {
            val resolver = context.contentResolver
            val mime = if (isPng) "image/png" else "image/jpeg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, mime)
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
                val format = if (isPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                bitmap.compress(format, if (isPng) 100 else 92, stream)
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
