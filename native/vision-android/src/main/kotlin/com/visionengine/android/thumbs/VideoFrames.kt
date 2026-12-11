// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.android.thumbs

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import com.visionengine.android.tracing.traceSection
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileDescriptor

data class VideoFrame(
    val bytes: ByteArray,
    val width: Int,
    val height: Int,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is VideoFrame) {
            return false
        }
        return width == other.width &&
            height == other.height &&
            bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

object VideoFrames {
    fun grabFrame(
        path: String,
        positionUs: Long = 0L,
        maxSide: Int = 512,
    ): VideoFrame? {
        return traceSection("VideoFrames.grabFrame") {
            grabFrameInner(path, positionUs, maxSide)
        }
    }

    private fun grabFrameInner(
        path: String,
        positionUs: Long = 0L,
        maxSide: Int = 512,
    ): VideoFrame? {
        val file = File(path)
        if (!file.isFile) {
            return null
        }
        val retriever = MediaMetadataRetriever()
        try {
            try {
                retriever.setDataSource(path)
            } catch (e: Exception) {
                return null
            }
            return frameToJpeg(retriever, positionUs, maxSide)
        } finally {
            releaseQuietly(retriever)
        }
    }

    fun grabFrameDescriptor(
        descriptor: FileDescriptor,
        positionUs: Long = 0L,
        maxSide: Int = 512,
    ): VideoFrame? {
        return traceSection("VideoFrames.grabFrameDescriptor") {
            grabFrameDescriptorInner(descriptor, positionUs, maxSide)
        }
    }

    private fun grabFrameDescriptorInner(
        descriptor: FileDescriptor,
        positionUs: Long = 0L,
        maxSide: Int = 512,
    ): VideoFrame? {
        val retriever = MediaMetadataRetriever()
        try {
            try {
                retriever.setDataSource(descriptor)
            } catch (e: Exception) {
                return null
            }
            return frameToJpeg(retriever, positionUs, maxSide)
        } finally {
            releaseQuietly(retriever)
        }
    }

    private fun frameToJpeg(
        retriever: MediaMetadataRetriever,
        positionUs: Long,
        maxSide: Int,
    ): VideoFrame? {
        val frame = try {
            retriever.getFrameAtTime(
                positionUs,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
            )
        } catch (e: Exception) {
            null
        } ?: return null
        try {
            val scale = minOf(
                maxSide.toFloat() / frame.width,
                maxSide.toFloat() / frame.height,
                1f,
            )
            val target = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    frame,
                    (frame.width * scale).toInt(),
                    (frame.height * scale).toInt(),
                    true,
                )
            } else {
                frame
            }
            if (target !== frame) {
                frame.recycle()
            }
            try {
                val out = ByteArrayOutputStream()
                try {
                    if (!target.compress(
                            Bitmap.CompressFormat.JPEG,
                            85,
                            out,
                        )
                    ) {
                        return null
                    }
                    return VideoFrame(
                        out.toByteArray(),
                        target.width,
                        target.height,
                    )
                } finally {
                    out.close()
                }
            } finally {
                target.recycle()
            }
        } catch (e: Exception) {
            return null
        }
    }

    private fun releaseQuietly(retriever: MediaMetadataRetriever) {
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
