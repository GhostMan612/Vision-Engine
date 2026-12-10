// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.android.meta

import android.content.ContentResolver
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.exifinterface.media.ExifInterface
import com.visionengine.core.ExtractStatus
import java.io.File
import java.io.FileInputStream
import kotlin.coroutines.cancellation.CancellationException

class AndroidMetadataExtractor(
    private val resolver: ContentResolver,
    private val openDescriptor: (Uri) -> ParcelFileDescriptor? =
        { uri -> resolver.openFileDescriptor(uri, "r") },
) {
    fun probePhotoFile(path: String, mime: String?): PhotoResult {
        val file = File(path)
        if (!file.isFile) {
            return PhotoResult(
                emptyPhoto(),
                ExtractStatus.unreadable,
                listOf("UNREADABLE: not a file"),
            )
        }
        return try {
            val exif = ExifInterface(path)
            ExifReader.readPhoto(exif, file.length(), mime)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            PhotoResult(
                emptyPhoto(),
                ExtractStatus.unreadable,
                listOf("UNREADABLE"),
            )
        }
    }

    fun probePhotoUri(uri: Uri, sizeBytes: Long?, mime: String?): PhotoResult {
        return try {
            openDescriptor(uri)?.use { descriptor ->
                FileInputStream(descriptor.fileDescriptor).use { stream ->
                    val exif = ExifInterface(stream)
                    ExifReader.readPhoto(exif, sizeBytes, mime)
                }
            } ?: PhotoResult(
                emptyPhoto(),
                ExtractStatus.unreadable,
                listOf("UNREADABLE: no descriptor"),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            PhotoResult(
                emptyPhoto(),
                ExtractStatus.unreadable,
                listOf("UNREADABLE"),
            )
        }
    }

    fun probeVideoFile(path: String, mime: String?): VideoResult {
        val file = File(path)
        if (!file.isFile) {
            return VideoResult(
                emptyVideo(),
                ExtractStatus.unreadable,
                listOf("UNREADABLE: not a file"),
            )
        }
        val retriever = MediaMetadataRetriever()
        return try {
            try {
                retriever.setDataSource(path)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return VideoResult(
                    emptyVideo(),
                    ExtractStatus.unreadable,
                    listOf("UNREADABLE"),
                )
            }
            guardedVideoRead {
                VideoReader.readVideo(
                    { key -> retriever.extractMetadata(key) },
                    file.length(),
                    mime,
                )
            }
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                android.util.Log.w(
                    "VisionEngine",
                    "retriever release: ${e.message}",
                )
            }
        }
    }

    fun probeVideoUri(
        uri: Uri,
        sizeBytes: Long?,
        mime: String?,
    ): VideoResult {
        val descriptor = try {
            openDescriptor(uri)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        } ?: return VideoResult(
            emptyVideo(),
            ExtractStatus.unreadable,
            listOf("UNREADABLE: no descriptor"),
        )
        val retriever = MediaMetadataRetriever()
        return try {
            try {
                retriever.setDataSource(descriptor.fileDescriptor)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return VideoResult(
                    emptyVideo(),
                    ExtractStatus.unreadable,
                    listOf("UNREADABLE"),
                )
            }
            guardedVideoRead {
                VideoReader.readVideo(
                    { key -> retriever.extractMetadata(key) },
                    sizeBytes,
                    mime,
                )
            }
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                android.util.Log.w(
                    "VisionEngine",
                    "retriever release: ${e.message}",
                )
            }
            try {
                descriptor.close()
            } catch (e: Exception) {
                android.util.Log.w(
                    "VisionEngine",
                    "descriptor close: ${e.message}",
                )
            }
        }
    }
}

internal fun guardedVideoRead(block: () -> VideoResult): VideoResult {
    return try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        VideoResult(
            emptyVideo(),
            ExtractStatus.unreadable,
            listOf("UNREADABLE: ${e.message ?: e.javaClass.simpleName}"),
        )
    }
}
