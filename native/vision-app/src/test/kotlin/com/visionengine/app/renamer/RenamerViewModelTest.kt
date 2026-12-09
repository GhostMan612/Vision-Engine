// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.app.renamer

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.test.core.app.ApplicationProvider
import com.visionengine.android.saf.DisplayNameSource
import com.visionengine.android.saf.FolderState
import com.visionengine.android.saf.GrantEntry
import com.visionengine.android.saf.GrantState
import com.visionengine.core.rename.parseManifestCsv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.supervisorScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException

@RunWith(RobolectricTestRunner::class)
class RenamerViewModelTest {
    private lateinit var context: Context
    private lateinit var treeUri: Uri

    private fun docUri(name: String): String {
        return documentUriForPath(
            treeUri,
            "primary:Pictures/$name",
        )
    }

    private fun folderRows(): List<Map<String, Any?>> {
        return listOf(
            safDocRow(
                "primary:Pictures/IMG_a.jpg",
                "IMG_a.jpg",
                "image/jpeg",
            ),
            safDocRow(
                "primary:Pictures/VID_b.mp4",
                "VID_b.mp4",
                "video/mp4",
            ),
            safDocRow(
                "primary:Pictures/keep.jpg",
                "keep.jpg",
                "image/jpeg",
            ),
            safDocRow(
                "primary:Pictures/cloud.jpg",
                "cloud.jpg",
                "image/jpeg",
                DocumentsContract.Document.FLAG_VIRTUAL_DOCUMENT,
            ),
        )
    }

    private fun grantEntry(): GrantEntry {
        return GrantEntry(
            uri = treeUri.toString(),
            displayName = "Pictures",
            displayNameSource = DisplayNameSource.TREE_DOCUMENT_ID,
            grantedMs = 100L,
            lastSeenHealthyMs = 100L,
        )
    }

    private fun backendFor(vararg names: String): FakeRenameBackend {
        val backend = FakeRenameBackend(
            newUriOf = { _, newName ->
                documentUriForPath(treeUri, "primary:Pictures/$newName")
            },
        )
        for (name in names) {
            backend.liveUris.add(docUri(name))
            backend.names[docUri(name)] = name
        }
        return backend
    }

    private fun viewModel(
        backend: FakeRenameBackend,
        rows: List<Map<String, Any?>> = folderRows(),
    ): RenamerViewModel {
        return RenamerViewModel(
            filesDir = context.filesDir,
            backendFactory = { backend },
            discoveryFactory = { scriptedDiscovery(rows) },
        )
    }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        treeUri = Uri.parse(
            "content://com.example.docs/tree/primary%3APictures",
        )
    }

    @Test
    fun selectHealthyGrantDiscoversCounts() = runBlocking {
        val model = viewModel(backendFor())
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        val counts = model.discovery.value
        assertNotNull(counts)
        assertEquals(4, counts!!.scanned)
        assertEquals(2, counts.photos)
        assertEquals(1, counts.videos)
        assertEquals(1, counts.unsupported)
        assertEquals(
            listOf("virtual document: cloud.jpg"),
            counts.warnings,
        )
        assertEquals("Pictures", model.selectedGrant.value?.displayName)
    }

    @Test
    fun previewBuildsPlanWithReconciliation() = runBlocking {
        val model = viewModel(backendFor())
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        val report = model.plan.value
        assertNotNull(report)
        assertEquals(2, report!!.toRename)
        assertEquals(1, report.skippedNoPrefix)
        assertEquals(0, report.collisionCount)
        assertTrue(model.previewFresh.value)
        val skipped = model.skippedRows.value
        assertEquals(2, skipped.size)
        assertTrue(
            skipped.any {
                it.name == "keep.jpg" &&
                    it.reason == "no camera prefix"
            },
        )
        assertTrue(
            skipped.any {
                it.name == "cloud.jpg" &&
                    it.reason == "unsupported file type"
            },
        )
        assertTrue(
            countsReconcile(
                model.discovery.value!!,
                model.planCounts.value!!,
            ),
        )
    }

    @Test
    fun previewBlockedOnWarningsOnlyDiscovery() = runBlocking {
        val model = RenamerViewModel(
            filesDir = context.filesDir,
            backendFactory = { backendFor() },
            discoveryFactory = {
                scriptedDiscovery(emptyList(), returnNull = true)
            },
        )
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        assertNull(model.plan.value)
        assertTrue(
            (model.error.value ?: "").contains("Discovery failed"),
        )
    }

    @Test
    fun lostGrantBlocksPreview() = runBlocking {
        val model = viewModel(backendFor())
        model.selectGrant(
            FolderState(grantEntry(), GrantState.LOST, null, emptyList()),
            context.contentResolver,
        )
        assertTrue(model.grantLost.value)
        assertNull(model.discovery.value)
        model.preview()
        assertNull(model.plan.value)
        assertTrue(
            (model.error.value ?: "").contains("lost access"),
        )
    }

    @Test
    fun executeWritesHonestManifestAndReport() = runBlocking {
        val backend = backendFor("IMG_a.jpg", "VID_b.mp4")
        val model = viewModel(backend)
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        model.execute(context.contentResolver)
        val result = model.executeResult.value
        assertNotNull(result)
        assertEquals(2, result!!.renamedCount)
        assertEquals(0, result.skippedCount)
        assertEquals(0, result.errorCount)
        assertEquals(0, result.unverifiedCount)
        val file = model.manifestFile.value
        assertNotNull(file)
        assertTrue(file!!.name.startsWith("renames_"))
        assertTrue(file.name.endsWith(".csv"))
        val rows = parseManifestCsv(file.readText())
        assertEquals(2, rows.size)
        assertTrue(rows.all { it.status == "renamed" })
        assertTrue(rows.all { it.contentUri.isNotEmpty() })
        assertEquals(
            docUri("a.jpg"),
            rows.first { it.originalName == "IMG_a.jpg" }.contentUri,
        )
        assertEquals(
            docUri("b.mp4"),
            rows.first { it.originalName == "VID_b.mp4" }.contentUri,
        )
        assertTrue(model.reportText.value.contains("renamed=2/2"))
        assertTrue(model.reportText.value.contains(file.name))
        assertEquals(2, model.undoRemaining.value.size)
    }

    @Test
    fun undoRestoresAfterExecute() = runBlocking {
        val backend = backendFor("IMG_a.jpg", "VID_b.mp4")
        val model = viewModel(backend)
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        model.execute(context.contentResolver)
        model.undo(context.contentResolver)
        val undo = model.undoResult.value
        assertNotNull(undo)
        assertEquals(2, undo!!.restoredCount)
        assertEquals(0, undo.skippedCount)
        assertEquals(0, undo.errorCount)
        assertTrue(model.reportText.value.contains("restored=2"))
        assertTrue(model.undoRemaining.value.isEmpty())
    }

    @Test
    fun executeInvalidatesSnapshotUntilRescan() = runBlocking {
        val backend = backendFor("IMG_a.jpg", "VID_b.mp4")
        val model = viewModel(backend)
        val folder = FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList())
        model.selectGrant(folder, context.contentResolver)
        model.preview()
        model.execute(context.contentResolver)
        assertEquals(2, model.executeResult.value!!.renamedCount)
        assertNotNull(model.manifestFile.value)
        // A second Preview runs on the stale snapshot: refused until
        // the folder is re-scanned.
        model.preview()
        assertTrue(
            (model.error.value ?: "").contains("Re-scan"),
        )
        model.rediscover(context.contentResolver)
        assertNull(model.error.value)
        model.preview()
        assertTrue(model.previewFresh.value)
        assertNotNull(model.plan.value)
    }

    @Test
    fun executePublishesManifestAtomicallyWithNoTmpLeft() = runBlocking {
        val backend = backendFor("IMG_a.jpg", "VID_b.mp4")
        val model = viewModel(backend)
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        model.execute(context.contentResolver)
        val file = model.manifestFile.value
        assertNotNull(file)
        assertTrue(file!!.name.startsWith("renames_"))
        assertTrue(file.name.endsWith(".csv"))
        val leftovers = context.filesDir.listFiles()
            ?.filter { it.name.endsWith(".tmp") } ?: emptyList()
        assertTrue(leftovers.isEmpty())
        val rows = parseManifestCsv(file.readText())
        assertEquals(2, rows.size)
        assertTrue(rows.all { it.status == "renamed" })
    }

    @Test
    fun undoRewritesManifestWithRestoredStatus() = runBlocking {
        val backend = backendFor("IMG_a.jpg", "VID_b.mp4")
        val model = viewModel(backend)
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        model.execute(context.contentResolver)
        model.undo(context.contentResolver)
        assertEquals(2, model.undoResult.value!!.restoredCount)
        val rows = parseManifestCsv(model.manifestFile.value!!.readText())
        assertEquals(2, rows.size)
        assertTrue(rows.all { it.status == "restored" })
        assertTrue(model.undoRemaining.value.isEmpty())
        // A second undo has nothing left to do.
        model.undo(context.contentResolver)
        assertTrue(
            (model.error.value ?: "").contains("Nothing left to undo"),
        )
    }

    @Test
    fun cancelledBatchKeepsUndoTruthForCompletedRenames() = runBlocking {
        val backend = backendFor("IMG_a.jpg", "VID_b.mp4")
        var calls = 0
        backend.newUriOf = { _, newName ->
            calls += 1
            if (calls == 2) {
                throw CancellationException("simulated cancel")
            }
            documentUriForPath(treeUri, "primary:Pictures/$newName")
        }
        val model = viewModel(
            backend,
            rows = listOf(
                safDocRow(
                    "primary:Pictures/IMG_a.jpg",
                    "IMG_a.jpg",
                    "image/jpeg",
                ),
                safDocRow(
                    "primary:Pictures/VID_b.mp4",
                    "VID_b.mp4",
                    "video/mp4",
                ),
            ),
        )
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        supervisorScope {
            val job = launch { model.execute(context.contentResolver) }
            job.join()
        }
        assertFalse(model.previewFresh.value)
        assertTrue((model.error.value ?: "").contains("interrupted"))
        val rows = parseManifestCsv(model.manifestFile.value!!.readText())
        assertEquals(1, rows.count { it.status == "renamed" })
        assertEquals(1, rows.count { it.status == "planned" })
        assertEquals(1, model.undoRemaining.value.size)
    }

    @Test
    fun selectAndExecuteDuringRunningBatchAreIgnored() = runBlocking {
        val backend = backendFor("IMG_a.jpg")
        val gate = CountDownLatch(1)
        val entered = CountDownLatch(1)
        backend.newUriOf = { _, newName ->
            entered.countDown()
            gate.await(5, TimeUnit.SECONDS)
            documentUriForPath(treeUri, "primary:Pictures/$newName")
        }
        val model = viewModel(
            backend,
            rows = listOf(
                safDocRow(
                    "primary:Pictures/IMG_a.jpg",
                    "IMG_a.jpg",
                    "image/jpeg",
                ),
            ),
        )
        val folder =
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList())
        model.selectGrant(folder, context.contentResolver)
        model.preview()
        val original = model.selectedGrant.value
        val job = launch(Dispatchers.Default) {
            model.execute(context.contentResolver)
        }
        assertTrue(entered.await(5, TimeUnit.SECONDS))
        model.selectGrant(folder, context.contentResolver)
        model.execute(context.contentResolver)
        assertEquals(original, model.selectedGrant.value)
        gate.countDown()
        job.join()
        assertEquals(1, backend.renameCalls.size)
    }

    @Test
    fun preflightAbortsBeforeAnyRenameWhenTargetAppears() = runBlocking {
        val backend = backendFor("IMG_a.jpg")
        val model = viewModel(
            backend,
            rows = listOf(
                safDocRow(
                    "primary:Pictures/IMG_a.jpg",
                    "IMG_a.jpg",
                    "image/jpeg",
                ),
            ),
        )
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        backend.liveUris.add(docUri("a.jpg"))
        backend.names[docUri("a.jpg")] = "a.jpg"
        model.execute(context.contentResolver)
        assertTrue(backend.renameCalls.isEmpty())
        assertTrue((model.error.value ?: "").contains("Preflight"))
    }

    @Test
    fun grantLossDuringExecuteIsReportedInsteadOfThrown() = runBlocking {
        val backend = backendFor("IMG_a.jpg")
        backend.securityOn = setOf("a.jpg")
        val model = viewModel(
            backend,
            rows = listOf(
                safDocRow(
                    "primary:Pictures/IMG_a.jpg",
                    "IMG_a.jpg",
                    "image/jpeg",
                ),
            ),
        )
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        model.execute(context.contentResolver)
        assertTrue(model.grantLost.value)
        assertTrue((model.error.value ?: "").contains("lost access"))
        assertFalse(model.previewFresh.value)
    }

    @Test
    fun resumableManifestOfferedOnSelectAndResumed() = runBlocking {
        val backend = backendFor("a.jpg")
        val seeded = File(context.filesDir, "renames_earlier.csv")
        seeded.writeText(
            "original_name,new_name,original_path,new_path,content_uri,status\n" +
                "IMG_a.jpg,a.jpg,primary:Pictures/IMG_a.jpg," +
                "primary:Pictures/a.jpg,${docUri("a.jpg")},renamed\n",
        )
        val model = viewModel(backend)
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        assertTrue(
            model.resumableManifests.value.any {
                it.name == "renames_earlier.csv"
            },
        )
        val resumable = model.resumableManifests.value.first {
            it.name == "renames_earlier.csv"
        }
        model.resumeManifest(resumable)
        assertEquals(1, model.undoRemaining.value.size)
        assertEquals(seeded, model.manifestFile.value)
        assertTrue(
            model.resumableManifests.value.none {
                it.name == "renames_earlier.csv"
            },
        )
        model.undo(context.contentResolver)
        assertEquals(1, model.undoResult.value!!.restoredCount)
        assertEquals(
            "restored",
            parseManifestCsv(seeded.readText())[0].status,
        )
    }

    @Test
    fun executeSkipsDestinationAppearingMidBatch() = runBlocking {
        val backend = backendFor("IMG_a.jpg", "IMG_b.jpg")
        backend.appearAfterCalls = 1
        backend.appearing = setOf("b.jpg")
        val model = RenamerViewModel(
            filesDir = context.filesDir,
            backendFactory = { backend },
            discoveryFactory = {
                scriptedDiscovery(
                    listOf(
                        safDocRow(
                            "primary:Pictures/IMG_a.jpg",
                            "IMG_a.jpg",
                            "image/jpeg",
                        ),
                        safDocRow(
                            "primary:Pictures/IMG_b.jpg",
                            "IMG_b.jpg",
                            "image/jpeg",
                        ),
                    ),
                )
            },
        )
        model.selectGrant(
            FolderState(grantEntry(), GrantState.HEALTHY, null, emptyList()),
            context.contentResolver,
        )
        model.preview()
        model.execute(context.contentResolver)
        val result = model.executeResult.value
        assertNotNull(result)
        assertEquals(1, result!!.renamedCount)
        assertEquals(1, result.skippedCount)
        assertEquals(0, result.errorCount)
        val rows = parseManifestCsv(model.manifestFile.value!!.readText())
        assertEquals(
            "renamed",
            rows.first { it.originalName == "IMG_a.jpg" }.status,
        )
        assertEquals(
            "skipped",
            rows.first { it.originalName == "IMG_b.jpg" }.status,
        )
    }
}
