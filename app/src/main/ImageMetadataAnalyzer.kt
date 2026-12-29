package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.DrawableRes
import com.example.model.ImageMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

object ImageMetadataAnalyzer {

    suspend fun analyzeUri(context: Context, uri: Uri): ImageMetrics? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val width = bounds.outWidth
            val height = bounds.outHeight
            if (width <= 0 || height <= 0) return@withContext null

            val fileSize = queryFileSize(context, uri)
            val sampleBitmap = decodeScaledBitmap(context, uri, width, height)
            val stats = sampleBitmap?.let { bmp ->
                val result = computeVisualStats(bmp)
                bmp.recycle()
                result
            } ?: VisualStats(0.45f, 0.22f, 0.3f)

            buildMetrics(width, height, fileSize, stats)
        }.getOrNull()
    }

    suspend fun analyzeDrawable(context: Context, @DrawableRes resId: Int): ImageMetrics? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            val width = bounds.outWidth
            val height = bounds.outHeight
            if (width <= 0 || height <= 0) return@withContext null

            val sampleOpts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(width, height, 96, 54)
            }
            val bmp = BitmapFactory.decodeResource(context.resources, resId, sampleOpts)
            val stats = bmp?.let {
                val result = computeVisualStats(it)
                it.recycle()
                result
            } ?: VisualStats(0.45f, 0.22f, 0.3f)

            buildMetrics(width, height, null, stats)
        }.getOrNull()
    }

    private fun buildMetrics(
        width: Int,
        height: Int,
        fileSize: Long?,
        stats: VisualStats,
    ): ImageMetrics {
        val ratio = width.toFloat() / height.toFloat()
        val is169 = abs(ratio - (16f / 9f)) <= 0.04f
        val isHd = width >= 1280 && height >= 720
        return ImageMetrics(
            widthPx = width,
            heightPx = height,
            fileSizeBytes = fileSize,
            aspectRatio = ratio,
            isSixteenByNine = is169,
            isHdOrBetter = isHd,
            averageLuminance = stats.avgLuminance,
            contrastSpread = stats.contrastSpread,
            cornerBusyness = stats.cornerBusyness,
        )
    }

    private fun queryFileSize(context: Context, uri: Uri): Long? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (idx >= 0 && !cursor.isNull(idx)) cursor.getLong(idx) else null
            } else null
        }
    }.getOrNull()

    private fun decodeScaledBitmap(
        context: Context,
        uri: Uri,
        width: Int,
        height: Int,
    ): Bitmap? = runCatching {
        val opts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(width, height, 96, 54)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }.getOrNull()

    private fun calculateInSampleSize(
        width: Int,
        height: Int,
        reqWidth: Int,
        reqHeight: Int,
    ): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private data class VisualStats(
        val avgLuminance: Float,
        val contrastSpread: Float,
        val cornerBusyness: Float,
    )

    private fun computeVisualStats(bitmap: Bitmap): VisualStats {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return VisualStats(0.45f, 0.22f, 0.3f)

        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        var sumLum = 0.0
        var sumSqLum = 0.0
        val count = pixels.size.toDouble()

        val lums = FloatArray(pixels.size)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = ((c shr 16) and 0xFF) / 255f
            val g = ((c shr 8) and 0xFF) / 255f
            val b = (c and 0xFF) / 255f
            val lum = 0.2126f * r + 0.7152f * g + 0.0722f * b
            lums[i] = lum
            sumLum += lum
            sumSqLum += lum * lum
        }

        val mean = (sumLum / count).toFloat()
        val variance = (sumSqLum / count - mean * mean).coerceAtLeast(0.0)
        val stdDev = sqrt(variance).toFloat()

        // Measure edge intensity inside YouTube timestamp safe zone (bottom-right 22% x 22%)
        val startX = (w * 0.76f).toInt().coerceIn(0, w - 1)
        val startY = (h * 0.76f).toInt().coerceIn(0, h - 1)
        var gradSum = 0.0
        var gradCount = 0
        for (y in startY until (h - 1)) {
            for (x in startX until (w - 1)) {
                val idx = y * w + x
                val dx = abs(lums[idx + 1] - lums[idx])
                val dy = abs(lums[idx + w] - lums[idx])
                gradSum += (dx + dy) * 0.5
                gradCount++
            }
        }
        val cornerBusy = if (gradCount > 0) {
            ((gradSum / gradCount).toFloat() * 4.5f).coerceIn(0f, 1f)
        } else 0.25f

        return VisualStats(
            avgLuminance = mean.coerceIn(0f, 1f),
            contrastSpread = (stdDev * 2.5f).coerceIn(0f, 1f),
            cornerBusyness = cornerBusy,
        )
    }
}
