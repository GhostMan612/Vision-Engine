// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.android.tracing

import androidx.tracing.Trace

@PublishedApi
internal val tracingAvailable: Boolean by lazy {
    try {
        Trace.beginSection("visionengine-probe")
        Trace.endSection()
        true
    } catch (e: RuntimeException) {
        false
    }
}

inline fun <T> traceSection(name: String, block: () -> T): T {
    if (!tracingAvailable) {
        return block()
    }
    Trace.beginSection(name)
    try {
        return block()
    } finally {
        Trace.endSection()
    }
}
