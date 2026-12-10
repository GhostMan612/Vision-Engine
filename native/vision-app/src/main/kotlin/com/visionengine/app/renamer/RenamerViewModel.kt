// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.app.renamer

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.visionengine.android.saf.DiscoveryOutcome
import com.visionengine.android.saf.FolderState
import com.visionengine.android.saf.GrantEntry
import com.visionengine.android.saf.GrantState
import com.visionengine.android.saf.SafDiscovery
import com.visionengine.android.tracing.traceSection
import com.visionengine.core.MediaKind
import com.visionengine.core.rename.MANIFEST_STATUS_RESTORED
import com.visionengine.core.rename.ManifestRow
import com.visionengine.core.rename.RenameEntry
import com.visionengine.core.rename.RenameOp
import com.visionengine.core.rename.RenameReport
import com.visionengine.core.rename.buildPlan
import com.visionengine.core.rename.executionOrder
import com.visionengine.core.rename.isRestorable
import com.visionengine.core.rename.manifestRowsToCsv
import com.visionengine.core.rename.manifestToCsv
import com.visionengine.core.rename.parseManifestCsv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

class RenamerViewModel(
    private val filesDir: File,
    private val backendFactory: (ContentResolver) -> RenameBackend =
        { resolver -> SafRenameBackend(resolver) },
    private val discoveryFactory: (ContentResolver) -> SafDiscovery =
        { resolver -> SafDiscovery.withResolver(resolver) },
) : ViewModel() {
    private val _selectedGrant = MutableStateFlow<GrantEntry?>(null)
    val selectedGrant: StateFlow<GrantEntry?> = _selectedGrant.asStateFlow()

    private val _grantLost = MutableStateFlow(false)
    val grantLost: StateFlow<Boolean> = _grantLost.asStateFlow()

    private val _discovery = MutableStateFlow<DiscoveryCounts?>(null)
    val discovery: StateFlow<DiscoveryCounts?> = _discovery.asStateFlow()

    private val _plan = MutableStateFlow<RenameReport?>(null)
    val plan: StateFlow<RenameReport?> = _plan.asStateFlow()

    private val _planCounts = MutableStateFlow<PlanCounts?>(null)
    val planCounts: StateFlow<PlanCounts?> = _planCounts.asStateFlow()

    private val _skippedRows =
        MutableStateFlow<List<SkippedRow>>(emptyList())
    val skippedRows: StateFlow<List<SkippedRow>> =
        _skippedRows.asStateFlow()

    private val _previewFresh = MutableStateFlow(false)
    val previewFresh: StateFlow<Boolean> = _previewFresh.asStateFlow()

    private val _executing = MutableStateFlow(false)
    val executing: StateFlow<Boolean> = _executing.asStateFlow()

    private val _executeResult = MutableStateFlow<ExecuteResult?>(null)
    val executeResult: StateFlow<ExecuteResult?> =
        _executeResult.asStateFlow()

    private val _manifestFile = MutableStateFlow<File?>(null)
    val manifestFile: StateFlow<File?> = _manifestFile.asStateFlow()

    // Earlier rename manifests in filesDir that still hold restorable
    // rows, excluding the active manifest. A process death, a
    // re-select, or a cleared run orphans a manifest on disk; the
    // scan makes its undo resumable instead of lost.
    private val _resumableManifests =
        MutableStateFlow<List<File>>(emptyList())
    val resumableManifests: StateFlow<List<File>> =
        _resumableManifests.asStateFlow()

    private val _undoResult = MutableStateFlow<UndoResult?>(null)
    val undoResult: StateFlow<UndoResult?> = _undoResult.asStateFlow()

    private val _undoRemaining =
        MutableStateFlow<List<ManifestRow>>(emptyList())
    val undoRemaining: StateFlow<List<ManifestRow>> =
        _undoRemaining.asStateFlow()

    private val _reportText = MutableStateFlow("")
    val reportText: StateFlow<String> = _reportText.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val finalRunLock = Mutex()

    private var lastOutcome: DiscoveryOutcome? = null
    private var lastEntries: List<RenameEntry> = emptyList()
    private var lastExistingPaths: Set<String> = emptySet()
    private var lastContentUris: Map<String, String> = emptyMap()
    private var lastDiscoveryCounts: DiscoveryCounts? = null
    private var treeDocumentId: String? = null
    private var restoredNames: MutableSet<String> = mutableSetOf()

    fun onFoldersChanged(folders: List<FolderState>) {
        if (_executing.value) {
            return
        }
        val selected = _selectedGrant.value ?: return
        val matching = folders.firstOrNull {
            it.entry.uri == selected.uri
        }
        if (matching == null) {
            resetRunState()
            _selectedGrant.value = null
            _grantLost.value = false
            _discovery.value = null
            lastOutcome = null
            lastDiscoveryCounts = null
            treeDocumentId = null
            return
        }
        if (matching.state == GrantState.LOST) {
            _grantLost.value = true
            _previewFresh.value = false
        } else {
            _grantLost.value = false
        }
    }

    suspend fun selectGrant(folder: FolderState, resolver: ContentResolver) {
        if (_executing.value) {
            return
        }
        resetRunState()
        _selectedGrant.value = folder.entry
        if (folder.state == GrantState.LOST) {
            _grantLost.value = true
            _discovery.value = null
            lastOutcome = null
            lastDiscoveryCounts = null
            treeDocumentId = null
            return
        }
        _grantLost.value = false
        val discovered = try {
            discoverGrant(folder, resolver)
        } catch (e: SecurityException) {
            _grantLost.value = true
            _error.value = "Vision lost access to this folder."
            false
        }
        if (discovered) {
            scanResumableManifests()
        }
    }

    /**
     * Re-run discovery for the currently selected folder. After an
     * execute the snapshot is invalidated (see [invalidateSnapshot]),
     * so Preview refuses until the folder is re-scanned — a second
     * Preview/Execute must never run against pre-rename names and
     * dead URIs.
     */
    suspend fun rediscover(resolver: ContentResolver) {
        val grant = _selectedGrant.value
        if (grant == null) {
            _error.value = "Select a folder first."
            return
        }
        if (_grantLost.value) {
            _error.value = "Vision lost access to this folder."
            return
        }
        if (_executing.value) {
            return
        }
        _plan.value = null
        _planCounts.value = null
        _skippedRows.value = emptyList()
        _previewFresh.value = false
        val folder = FolderState(grant, GrantState.HEALTHY, null, emptyList())
        val discovered = try {
            discoverGrant(folder, resolver)
        } catch (e: SecurityException) {
            _grantLost.value = true
            _error.value = "Vision lost access to this folder."
            false
        }
        if (discovered) {
            scanResumableManifests()
        }
    }

    // Runs discovery for [folder] and rebuilds the snapshot (entries,
    // existing paths, content URIs, counts). Returns false when the
    // folder URI is invalid. Shared by selectGrant and rediscover so
    // the two paths cannot drift.
    private suspend fun discoverGrant(
        folder: FolderState,
        resolver: ContentResolver,
    ): Boolean {
        val treeUri = Uri.parse(folder.entry.uri)
        val docId = try {
            DocumentsContract.getTreeDocumentId(treeUri)
        } catch (e: IllegalArgumentException) {
            _discovery.value = null
            lastOutcome = null
            lastDiscoveryCounts = null
            treeDocumentId = null
            _error.value = "Invalid folder URI."
            return false
        }
        treeDocumentId = docId
        // ContentResolver queries are blocking binder I/O - never on Main.
        val outcome = withContext(Dispatchers.IO) {
            discoveryFactory(resolver).discover(treeUri)
        }
        lastOutcome = outcome
        val photos = outcome.sources.count { it.kind == MediaKind.photo }
        val videos = outcome.sources.count { it.kind == MediaKind.video }
        val unsupported = outcome.sources.count {
            it.kind == MediaKind.unsupported
        }
        val counts = discoveryCounts(
            photos = photos,
            videos = videos,
            unsupported = unsupported,
            skippedDirs = outcome.skippedDirs,
            skippedRows = outcome.skippedRows,
            warnings = outcome.warnings,
        )
        lastDiscoveryCounts = counts
        _discovery.value = counts
        val entries = mutableListOf<RenameEntry>()
        val existing = mutableSetOf<String>()
        val contentUris = mutableMapOf<String, String>()
        for (source in outcome.sources) {
            val path = "$docId/${source.displayName}"
            existing.add(path)
            if (source.kind == MediaKind.photo ||
                source.kind == MediaKind.video
            ) {
                entries.add(
                    RenameEntry(
                        path = path,
                        name = source.displayName,
                        isDir = false,
                        isFile = true,
                    ),
                )
                contentUris[path] =
                    source.documentUri ?: source.id
            }
        }
        lastEntries = entries
        lastExistingPaths = existing
        lastContentUris = contentUris
        _error.value = null
        return true
    }

    suspend fun preview() {
        val outcome = lastOutcome
        if (_selectedGrant.value == null) {
            _error.value = "Select a folder first."
            return
        }
        if (_grantLost.value) {
            _error.value = "Vision lost access to this folder."
            return
        }
        if (outcome == null) {
            _error.value =
                "Folder changed since the last run — tap Re-scan, " +
                    "then Preview."
            return
        }
        if (outcome.sources.isEmpty() && outcome.warnings.isNotEmpty()) {
            _error.value =
                "Discovery failed: " + outcome.warnings.joinToString("; ")
            return
        }
        val report = buildPlan(lastEntries, lastExistingPaths)
        _plan.value = report
        _planCounts.value = planCounts(report)
        _skippedRows.value = skippedRowsFor(
            report,
            lastEntries,
            outcome.sources
                .filter { it.kind == MediaKind.unsupported }
                .map { it.displayName },
        )
        _previewFresh.value = true
        _error.value = null
    }

    suspend fun execute(resolver: ContentResolver) {
        val report = _plan.value
        val grant = _selectedGrant.value
        val docId = treeDocumentId
        if (report == null || !_previewFresh.value || grant == null ||
            docId == null
        ) {
            _error.value = "Run Preview first."
            return
        }
        if (report.planned.isEmpty()) {
            _error.value = "Nothing to execute."
            return
        }
        if (_grantLost.value) {
            _error.value =
                "Vision lost access to this folder. Re-pick it first."
            return
        }
        if (!finalRunLock.tryLock()) {
            return
        }
        _executing.value = true
        _error.value = null
        try {
            executeLocked(resolver, report, grant, docId)
        } finally {
            _executing.value = false
            finalRunLock.unlock()
        }
    }

    private suspend fun executeLocked(
        resolver: ContentResolver,
        report: RenameReport,
        grant: GrantEntry,
        docId: String,
    ) {
        val backend = backendFactory(resolver)
        val (ordered, cyclic) = executionOrder(report.planned)
        // Preflight BEFORE any mutation: one enumeration up front turns a
        // half-executed batch into an actionable refusal. Chain destinations
        // that another pending op vacates are not conflicts.
        val existingNames = try {
            withContext(Dispatchers.IO) {
                backend.existingNames(grant.uri, docId)
            }
        } catch (e: SecurityException) {
            _grantLost.value = true
            _error.value =
                "Vision lost access to this folder. Re-pick it to restore access."
            return
        } catch (e: Exception) {
            null
        }
        if (existingNames != null) {
            val conflicts = preflightConflicts(ordered + cyclic, existingNames)
            if (conflicts.isNotEmpty()) {
                _error.value =
                    "Preflight: cannot start, target name(s) already exist: " +
                        conflicts.joinToString("; ")
                return
            }
        }
        // The manifest is written BEFORE any rename, with every row
        // `planned`, so a crash mid-batch still leaves a manifest
        // that names what was attempted. If even the planned manifest
        // cannot be written, nothing is renamed at all.
        val file = File(filesDir, manifestFileName())
        try {
            writeManifestAtomically(
                file,
                manifestToCsv(report.planned, lastContentUris),
            )
        } catch (e: IOException) {
            _error.value =
                "Manifest could not be written — nothing was renamed."
            return
        }
        _manifestFile.value = file
        val decided = LinkedHashMap<RenameOp, OpResult>()
        val manifestContentUris = lastContentUris.toMutableMap()

        fun decidedCsv(): String = manifestToCsv(
            report.planned,
            manifestContentUris,
            executed = true,
            renamedOps = decided.values
                .filter { it.outcome == OpOutcome.RENAMED }
                .map { it.op }.toSet(),
            renamedUnverifiedOps = decided.values
                .filter { it.outcome == OpOutcome.UNVERIFIED }
                .map { it.op }.toSet(),
            decidedOps = decided.keys.toSet(),
        )

        fun checkpoint(opResult: OpResult) {
            decided[opResult.op] = opResult
            opResult.postRenameUri?.let {
                manifestContentUris[opResult.op.srcPath] = it
            }
            try {
                writeManifestBlocking(file, decidedCsv())
            } catch (e: IOException) {
                // Keep renaming: the planned manifest still exists and the
                // final write reports the failure.
            }
        }

        val result = try {
            withContext(Dispatchers.IO) {
                traceSection("RenamerViewModel.execute") {
                    executePlan(
                        ordered = ordered,
                        cyclic = cyclic,
                        sourceUriOf = { op -> lastContentUris[op.srcPath] ?: "" },
                        treeUri = grant.uri,
                        treeDocumentId = docId,
                        backend = backend,
                        onResult = ::checkpoint,
                    )
                }
            }
        } catch (e: Throwable) {
            // A cancelled batch must still leave an accurate undo log and a
            // snapshot that cannot be re-executed: finalize outside
            // cancellation, then rethrow.
            withContext(NonCancellable + Dispatchers.IO) {
                try {
                    writeManifestBlocking(file, decidedCsv())
                    _undoRemaining.value =
                        parseManifestCsv(decidedCsv()).filter {
                            isRestorable(it)
                        }
                } catch (_: IOException) {
                }
            }
            _previewFresh.value = false
            invalidateSnapshot()
            if (e is SecurityException) {
                _grantLost.value = true
                _error.value =
                    "Vision lost access to this folder. Re-pick it to restore access."
                return
            }
            _error.value =
                "Batch interrupted — completed renames stay in the " +
                    "manifest for undo."
            throw e
        }
        _executeResult.value = result
        _previewFresh.value = false
        for ((op, uri) in result.renamedUris) {
            manifestContentUris[op.srcPath] = uri
        }
        val csv = manifestToCsv(
            report.planned,
            manifestContentUris,
            executed = true,
            renamedOps = result.renamedOps,
            renamedUnverifiedOps = result.renamedUnverifiedOps,
        )
        var manifestName: String? = null
        try {
            writeManifestAtomically(file, csv)
            manifestName = file.name
            _undoRemaining.value =
                parseManifestCsv(csv).filter { isRestorable(it) }
        } catch (e: IOException) {
            _undoRemaining.value = emptyList()
            _error.value =
                "Renames ran, but the manifest could not be updated " +
                    "— undo is unavailable."
        }
        _reportText.value = buildExecuteReportText(
            folderName = grant.displayName,
            discovery = lastDiscoveryCounts ?: discoveryCounts(
                photos = 0,
                videos = 0,
                unsupported = 0,
                skippedDirs = 0,
                skippedRows = 0,
                warnings = emptyList(),
            ),
            plan = _planCounts.value ?: planCounts(report),
            result = result,
            manifestName = manifestName,
            undoAvailable = _undoRemaining.value.isNotEmpty(),
        )
        invalidateSnapshot()
    }

    // After an execute the on-disk names and post-rename URIs have
    // changed, so the discovery snapshot is stale: a second
    // Preview/Execute would rename files under old names via dead
    // URIs. Clear it; Preview refuses until the folder is re-scanned.
    private fun invalidateSnapshot() {
        lastOutcome = null
        lastEntries = emptyList()
        lastExistingPaths = emptySet()
        lastContentUris = emptyMap()
        lastDiscoveryCounts = null
    }

    private fun manifestFileName(): String =
        "renames_" + UUID.randomUUID() + ".csv"

    // Publish [csv] as [file] atomically: write a sibling .tmp file
    // first, then rename it into place, so a crash mid-write never
    // leaves a truncated manifest and two runs can never share a
    // filename (the name carries a UUID).
    private suspend fun writeManifestAtomically(file: File, csv: String) {
        withContext(Dispatchers.IO) {
            writeManifestBlocking(file, csv)
        }
    }

    private fun writeManifestBlocking(file: File, csv: String) {
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(csv)
        if (!tmp.renameTo(file)) {
            tmp.delete()
            throw IOException(
                "could not publish manifest ${file.name}",
            )
        }
    }

    suspend fun undo(resolver: ContentResolver) {
        val file = _manifestFile.value
        val grant = _selectedGrant.value
        val docId = treeDocumentId
        if (file == null || grant == null || docId == null) {
            _error.value = "No manifest — nothing to undo."
            return
        }
        if (_grantLost.value) {
            _error.value =
                "Vision lost access to this folder. Re-pick it first."
            return
        }
        if (_executing.value) {
            return
        }
        val csv = try {
            withContext(Dispatchers.IO) {
                file.readText()
            }
        } catch (e: IOException) {
            _error.value = "Could not read the manifest."
            return
        }
        val rows = parseManifestCsv(csv)
        val remaining = rows.filter {
            isRestorable(it) && it.newName !in restoredNames
        }
        if (remaining.isEmpty()) {
            _error.value = "Nothing left to undo."
            return
        }
        if (!finalRunLock.tryLock()) {
            return
        }
        _executing.value = true
        _error.value = null
        try {
            undoLocked(resolver, file, grant, docId, remaining)
        } finally {
            _executing.value = false
            finalRunLock.unlock()
        }
    }

    private suspend fun undoLocked(
        resolver: ContentResolver,
        file: File,
        grant: GrantEntry,
        docId: String,
        rows: List<ManifestRow>,
    ) {
        val treeUri = Uri.parse(grant.uri)
        val backend = backendFactory(resolver)
        val result = withContext(Dispatchers.IO) {
            undoRows(
                rows = rows,
                documentUrisOf = { row ->
                    val candidates = mutableListOf<String>()
                    if (row.contentUri.isNotEmpty()) {
                        candidates.add(row.contentUri)
                    }
                    candidates.add(
                        documentUriForPath(treeUri, row.newPath),
                    )
                    candidates
                },
                treeUri = grant.uri,
                treeDocumentId = docId,
                backend = backend,
            )
        }
        _undoResult.value = result
        for (entry in result.results) {
            if (entry.outcome == UndoOutcome.RESTORED) {
                restoredNames.add(entry.row.newName)
            }
        }
        // Rewrite the manifest with restored rows re-stamped
        // `restored`, so the file itself — not just this process's
        // memory — records what undo already did. A later resume
        // reads the file and never re-offers a restored row.
        val fullCsv = try {
            withContext(Dispatchers.IO) { file.readText() }
        } catch (e: IOException) {
            null
        }
        if (fullCsv != null) {
            val updatedRows = parseManifestCsv(fullCsv).map { row ->
                if (row.newName in restoredNames) {
                    row.copy(status = MANIFEST_STATUS_RESTORED)
                } else {
                    row
                }
            }
            try {
                writeManifestAtomically(
                    file,
                    manifestRowsToCsv(updatedRows),
                )
            } catch (e: IOException) {
                _error.value =
                    "Undo ran, but the manifest could not be updated " +
                        "— some rows may still show as restorable."
            }
            _undoRemaining.value = updatedRows.filter {
                isRestorable(it) && it.newName !in restoredNames
            }
        } else {
            _undoRemaining.value = rows.filter {
                isRestorable(it) && it.newName !in restoredNames
            }
        }
        _reportText.value = buildUndoReportText(
            folderName = grant.displayName,
            result = result,
            manifestName = file.name,
        )
        scanResumableManifests()
    }

    /**
     * Attach an earlier manifest (found by [scanResumableManifests])
     * as the active undo source, so a batch orphaned by a process
     * death, a re-select, or a cleared run can still be undone. The
     * file's own statuses decide what remains: rows already stamped
     * `restored` are never re-offered.
     */
    suspend fun resumeManifest(file: File) {
        if (!file.isFile || !file.name.startsWith("renames_") ||
            !file.name.endsWith(".csv")
        ) {
            _error.value = "Not a rename manifest."
            return
        }
        val csv = try {
            withContext(Dispatchers.IO) { file.readText() }
        } catch (e: IOException) {
            _error.value = "Could not read the manifest."
            return
        }
        val remaining = parseManifestCsv(csv).filter { isRestorable(it) }
        if (remaining.isEmpty()) {
            _error.value = "Nothing left to undo in that manifest."
            return
        }
        _manifestFile.value = file
        _undoRemaining.value = remaining
        _undoResult.value = null
        _reportText.value =
            "Resumed manifest ${file.name}: ${remaining.size} " +
                "rename(s) available to undo."
        _error.value = null
        scanResumableManifests()
    }

    // Lists manifests in filesDir (excluding the active one and any
    // .tmp publish leftovers) that still hold restorable rows, newest
    // first. Unparseable files are skipped, never fatal.
    private suspend fun scanResumableManifests() {
        val current = _manifestFile.value
        val found = withContext(Dispatchers.IO) {
            (filesDir.listFiles() ?: emptyArray())
                .filter {
                    it.isFile && it.name.startsWith("renames_") &&
                        it.name.endsWith(".csv") && it != current
                }
                .filter { file ->
                    try {
                        parseManifestCsv(file.readText())
                            .any { isRestorable(it) }
                    } catch (e: Exception) {
                        false
                    }
                }
                .sortedByDescending { it.lastModified() }
        }
        _resumableManifests.value = found
    }

    suspend fun exportManifest(uri: Uri, resolver: ContentResolver) {
        val file = _manifestFile.value ?: return
        try {
            val text = withContext(Dispatchers.IO) {
                file.readText()
            }
            withContext(Dispatchers.IO) {
                val out = resolver.openOutputStream(uri)
                if (out == null) {
                    _error.value =
                        "Could not open the export destination."
                } else {
                    out.use { stream ->
                        stream.write(text.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        } catch (e: Exception) {
            _error.value =
                "Export failed: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    fun dismissError() {
        _error.value = null
    }

    private fun resetRunState() {
        _plan.value = null
        _planCounts.value = null
        _skippedRows.value = emptyList()
        _previewFresh.value = false
        _executing.value = false
        _executeResult.value = null
        _manifestFile.value = null
        _resumableManifests.value = emptyList()
        _undoResult.value = null
        _undoRemaining.value = emptyList()
        _reportText.value = ""
        _error.value = null
        lastEntries = emptyList()
        lastExistingPaths = emptySet()
        lastContentUris = emptyMap()
        restoredNames = mutableSetOf()
    }
}

class RenamerViewModelFactory(
    private val filesDir: File,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RenamerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RenamerViewModel(filesDir) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
