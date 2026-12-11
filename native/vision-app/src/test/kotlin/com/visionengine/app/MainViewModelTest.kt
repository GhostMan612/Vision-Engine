// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.visionengine.android.saf.DisplayNameSource
import com.visionengine.android.saf.GrantEntry
import com.visionengine.android.saf.GrantState
import com.visionengine.android.saf.GrantStore
import com.visionengine.android.saf.deriveFolderStates
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainViewModelTest {
    @Test
    fun initialState() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = MainViewModel(GrantStore(context))
        assertEquals("Vision Engine", viewModel.uiState.value.appName)
        assertTrue(viewModel.uiState.value.ready)
        val folders =
            viewModel.foldersUiState.first() as FoldersUiState.Loaded
        assertNull(folders.pickFailure)
    }

    @Test
    fun markUnhealthyDemotesGrantToNeverVerified() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = GrantStore(context)
        val uri = "content://com.example.docs/tree/health-${System.nanoTime()}"
        store.save(
            GrantEntry(
                uri = uri,
                displayName = "Pictures",
                displayNameSource = DisplayNameSource.TREE_DOCUMENT_ID,
                grantedMs = 1L,
                lastSeenHealthyMs = 5L,
            ),
        )
        assertEquals(
            5L,
            store.entries.first().first { it.uri == uri }.lastSeenHealthyMs,
        )
        store.markUnhealthy(uri)
        val after = store.entries.first().first { it.uri == uri }
        assertNull(after.lastSeenHealthyMs)
        assertEquals(
            GrantState.NEVER_VERIFIED,
            deriveFolderStates(store.entries.first(), setOf(uri), emptyMap())
                .first { it.entry.uri == uri }
                .state,
        )
    }
}
