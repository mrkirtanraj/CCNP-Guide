package com.ccnpguide.ebook.data.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class OfflinePdfRepository(private val context: Context) {

    companion object {
        private const val ASSET_PDF_NAME = "ccnp_combo.pdf"
        private const val LOCAL_PDF_NAME = "ccnp_combo_offline.pdf"
    }

    private val renderMutex = Mutex()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null

    private val bitmapCache: LruCache<String, Bitmap> by lazy {
        val maxKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        val cacheSizeKb = (maxKb / 7).coerceAtLeast(16 * 1024)
        object : LruCache<String, Bitmap>(cacheSizeKb) {
            override fun sizeOf(key: String, value: Bitmap): Int =
                value.byteCount / 1024
        }
    }

    suspend fun ensureInitialized(): Int = withContext(Dispatchers.IO) {
        renderMutex.withLock {
            openRendererLocked()
            pdfRenderer?.pageCount ?: 0
        }
    }

    suspend fun renderPage(
        pageIndex: Int,
        targetWidthPx: Int,
        nightInvert: Boolean
    ): Bitmap? = withContext(Dispatchers.IO) {
        val safeWidth = targetWidthPx.coerceIn(720, 2200)
        val cacheKey = "${pageIndex}_${safeWidth}_$nightInvert"
        bitmapCache.get(cacheKey)?.let { cached ->
            if (!cached.isRecycled) return@withContext cached
        }

        renderMutex.withLock {
            bitmapCache.get(cacheKey)?.let { cached ->
                if (!cached.isRecycled) return@withLock cached
            }

            openRendererLocked()
            val renderer = pdfRenderer ?: return@withLock null
            if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withLock null

            val rawBitmap = renderer.openPage(pageIndex).use { page ->
                val aspectRatio = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                val targetHeight = (safeWidth * aspectRatio).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(safeWidth, targetHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(android.graphics.Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }

            val finalBitmap = if (nightInvert) {
                invertBitmap(rawBitmap).also { rawBitmap.recycle() }
            } else {
                rawBitmap
            }

            bitmapCache.put(cacheKey, finalBitmap)
            finalBitmap
        }
    }

    suspend fun prefetchAround(pageIndex: Int, targetWidthPx: Int, nightInvert: Boolean) {
        for (offset in listOf(1, -1)) {
            val target = pageIndex + offset
            if (target in 0 until com.ccnpguide.ebook.model.CcnpCatalog.TOTAL_PDF_PAGES) {
                runCatching { renderPage(target, targetWidthPx, nightInvert) }
            }
        }
    }

    private fun openRendererLocked() {
        if (pdfRenderer != null) return
        val localFile = File(context.filesDir, LOCAL_PDF_NAME)
        val expectedSize = runCatching {
            context.assets.openFd(ASSET_PDF_NAME).use { it.length }
        }.getOrDefault(-1L)

        if (!localFile.exists() || (expectedSize > 0L && localFile.length() != expectedSize)) {
            val tempFile = File(context.filesDir, "$LOCAL_PDF_NAME.tmp")
            context.assets.open(ASSET_PDF_NAME).use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            }
            if (localFile.exists()) localFile.delete()
            tempFile.renameTo(localFile)
        }

        val pfd = ParcelFileDescriptor.open(localFile, ParcelFileDescriptor.MODE_READ_ONLY)
        fileDescriptor = pfd
        pdfRenderer = PdfRenderer(pfd)
    }

    private fun invertBitmap(source: Bitmap): Bitmap {
        val inverted = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(inverted)
        val matrix = ColorMatrix(
            floatArrayOf(
                -0.90f, 0f, 0f, 0f, 240f,
                0f, -0.90f, 0f, 0f, 242f,
                0f, 0f, -0.86f, 0f, 248f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return inverted
    }

    fun close() {
        runCatching { pdfRenderer?.close() }
        runCatching { fileDescriptor?.close() }
        pdfRenderer = null
        fileDescriptor = null
        bitmapCache.evictAll()
    }
}
