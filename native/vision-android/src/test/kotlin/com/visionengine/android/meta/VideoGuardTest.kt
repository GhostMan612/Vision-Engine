// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.android.meta

import com.visionengine.core.ExtractStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.cancellation.CancellationException

class VideoGuardTest {
    @Test
    fun videoReadFailureBecomesUnreadableInsteadOfAbortingThePage() {
        val result = guardedVideoRead {
            throw IllegalStateException("decoder boom")
        }
        assertEquals(ExtractStatus.unreadable, result.status)
        assertTrue(result.warnings.any { it.contains("decoder boom") })
    }

    @Test
    fun cancellationIsNeverSwallowed() {
        var thrown = false
        try {
            guardedVideoRead {
                throw CancellationException("page cancelled")
            }
        } catch (e: CancellationException) {
            thrown = true
        }
        assertTrue(thrown)
    }
}
