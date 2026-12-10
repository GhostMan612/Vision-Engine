// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine

import android.os.Handler
import android.os.Looper
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : FlutterActivity() {
    private val io: ExecutorService = Executors.newSingleThreadExecutor()
    private val main: Handler = Handler(Looper.getMainLooper())

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            "vision_engine/metadata",
        ).setMethodCallHandler { call, result ->
            io.execute { handleMetadata(call, result) }
        }
        MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            "vision_engine/exif_ops",
        ).setMethodCallHandler { call, result ->
            io.execute { handleExifOps(call, result) }
        }
    }

    private fun handleMetadata(call: MethodCall, result: MethodChannel.Result) {
        try {
            val path = call.argument<String>("path")
            if (path == null) {
                postError(result, "BAD_ARGS", "missing path")
                return
            }
            val payload = when (call.method) {
                "probePhoto" -> MetadataBridge.probePhoto(path)
                "probeVideo" -> MetadataBridge.probeVideo(path)
                "getVideoFrame" -> MetadataBridge.getVideoFrame(
                    path,
                    (call.argument<Number>("positionUs")?.toLong()) ?: 0L,
                )
                else -> {
                    postNotImplemented(result)
                    return
                }
            }
            postSuccess(result, payload)
        } catch (e: IllegalArgumentException) {
            postError(result, "UNREADABLE", e.message)
        } catch (e: SecurityException) {
            postError(result, "UNREADABLE", e.message)
        } catch (e: Exception) {
            postError(result, "PLATFORM_FAIL", e.message)
        }
    }

    private fun handleExifOps(call: MethodCall, result: MethodChannel.Result) {
        try {
            val path = call.argument<String>("path")
            if (path == null) {
                postError(result, "BAD_ARGS", "missing path")
                return
            }
            val payload = when (call.method) {
                "shiftDateTime" -> exifResult(
                    ExifOps.shiftDateTime(path, call.argument<Long>("minutes") ?: 0L),
                )
                "stripGps" -> exifResult(ExifOps.stripGps(path))
                "setOrientation" -> {
                    val orientation = call.argument<Long>("orientation")?.toInt()
                    if (orientation == null) {
                        postError(result, "BAD_ARGS", "missing orientation")
                        return
                    }
                    exifResult(ExifOps.setOrientation(path, orientation))
                }
                else -> {
                    postNotImplemented(result)
                    return
                }
            }
            postSuccess(result, payload)
        } catch (e: IllegalArgumentException) {
            postError(result, "UNREADABLE", e.message)
        } catch (e: SecurityException) {
            postError(result, "UNREADABLE", e.message)
        } catch (e: Exception) {
            postError(result, "PLATFORM_FAIL", e.message)
        }
    }

    private fun postSuccess(result: MethodChannel.Result, payload: Any?) {
        main.post { result.success(payload) }
    }

    private fun postError(
        result: MethodChannel.Result,
        code: String,
        message: String?,
    ) {
        main.post { result.error(code, message, null) }
    }

    private fun postNotImplemented(result: MethodChannel.Result) {
        main.post { result.notImplemented() }
    }

    override fun onDestroy() {
        io.shutdownNow()
        super.onDestroy()
    }

    private fun exifResult(r: ExifWriteResult): Map<String, Any> = mapOf(
        "changed" to r.changed,
        "verified" to r.verified,
        "warnings" to r.warnings,
    )
}
