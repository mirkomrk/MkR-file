package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Thread-safe PDF first-page thumbnail generator backed by Android's native [PdfRenderer].
 * Uses a two-level cache (in-memory LRU + disk JPEG cache in cacheDir/pdf_thumbs) and a
 * global [Mutex] because native PDF rendering calls should not run concurrently.
 */
object PdfThumbnailCache {
    private const val CACHE_SUBDIR = "pdf_thumbs"
    private const val MAX_MEMORY_BYTES = 8 * 1024 * 1024 // 8 MB

    private val renderMutex = Mutex()

    private val memoryCache = object : LruCache<String, Bitmap>(MAX_MEMORY_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun clearMemoryCache() {
        memoryCache.evictAll()
    }

    suspend fun getThumbnail(
        context: Context,
        filePath: String,
        lastModifiedMillis: Long,
        targetWidthPx: Int = 240,
    ): Bitmap? {
        val safeWidth = targetWidthPx.coerceIn(96, 480)
        val cacheKey = buildCacheKey(filePath, lastModifiedMillis, safeWidth)

        memoryCache.get(cacheKey)?.let { cached ->
            if (!cached.isRecycled) return cached
        }

        return withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists() || !file.canRead() || file.length() == 0L) {
                return@withContext null
            }

            val thumbFile = File(File(context.cacheDir, CACHE_SUBDIR), "$cacheKey.jpg")
            if (thumbFile.exists() && thumbFile.length() > 0L) {
                val diskBitmap = runCatching { BitmapFactory.decodeFile(thumbFile.absolutePath) }.getOrNull()
                if (diskBitmap != null) {
                    memoryCache.put(cacheKey, diskBitmap)
                    return@withContext diskBitmap
                }
            }

            renderMutex.withLock {
                // Double-check after acquiring the mutex in case another coroutine rendered it.
                memoryCache.get(cacheKey)?.let { cached ->
                    if (!cached.isRecycled) return@withLock cached
                }

                val rendered = runCatching {
                    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            if (renderer.pageCount <= 0) return@use null
                            renderer.openPage(0).use { page ->
                                val aspect = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                                val outHeight = (safeWidth * aspect).toInt().coerceIn(64, (safeWidth * 1.8f).toInt())
                                val bmp = Bitmap.createBitmap(safeWidth, outHeight, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                bmp
                            }
                        }
                    }
                }.getOrNull()

                if (rendered != null) {
                    memoryCache.put(cacheKey, rendered)
                    runCatching {
                        thumbFile.parentFile?.mkdirs()
                        FileOutputStream(thumbFile).use { out ->
                            rendered.compress(Bitmap.CompressFormat.JPEG, 82, out)
                        }
                    }
                }
                rendered
            }
        }
    }

    private fun buildCacheKey(path: String, lastModified: Long, widthPx: Int): String {
        val raw = "$path|$lastModified|$widthPx"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.take(16).joinToString("") { "%02x".format(it) }
    }
}
