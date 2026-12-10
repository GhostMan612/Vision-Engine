// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.app.renamer

import com.visionengine.core.rename.ManifestRow
import com.visionengine.core.rename.RenameEntry
import com.visionengine.core.rename.RenameOp
import com.visionengine.core.rename.RenameReport
import com.visionengine.core.rename.isRestorable
import com.visionengine.core.rename.stripLeadingPrefix
import com.visionengine.core.rename.undoOrder
import kotlin.coroutines.cancellation.CancellationException

enum class OpOutcome {
    RENAMED,
    SKIPPED,
    ERROR,
    UNVERIFIED,
}

data class OpResult(
    val op: RenameOp,
    val outcome: OpOutcome,
    val detail: String,
    val postRenameUri: String? = null,
)

data class ExecuteResult(val results: List<OpResult>) {
    val renamedOps: Set<RenameOp> =
        results.filter { it.outcome == OpOutcome.RENAMED }
            .map { it.op }.toSet()
    val renamedUnverifiedOps: Set<RenameOp> =
        results.filter { it.outcome == OpOutcome.UNVERIFIED }
            .map { it.op }.toSet()
    // Every op that really renamed, verified or not, keyed by its
    // post-rename URI: the manifest needs that URI for undo, and an
    // unverified rename is still a rename that must be restorable.
    val renamedUris: Map<RenameOp, String> =
        results.filter {
            (it.outcome == OpOutcome.RENAMED ||
                it.outcome == OpOutcome.UNVERIFIED) &&
                it.postRenameUri != null
        }.associate { it.op to it.postRenameUri!! }
    val renamedCount: Int =
        results.count { it.outcome == OpOutcome.RENAMED }
    val skippedCount: Int =
        results.count { it.outcome == OpOutcome.SKIPPED }
    val errorCount: Int =
        results.count { it.outcome == OpOutcome.ERROR }
    val unverifiedCount: Int =
        results.count { it.outcome == OpOutcome.UNVERIFIED }
}

interface RenameBackend {
    fun rename(documentUri: String, newName: String): String?
    fun displayName(documentUri: String): String?
    fun destinationExists(
        treeUri: String,
        treeDocumentId: String,
        name: String,
    ): Boolean

    fun existingNames(treeUri: String, treeDocumentId: String): Set<String>? =
        null
}

private fun messageOf(e: Exception): String =
    e.message ?: e.javaClass.simpleName

/**
 * Read a document's display name, retrying once. A provider can
 * serve a stale cached name (or fail the read) immediately after a
 * rename; downgrading a successful rename to UNVERIFIED on a single
 * stale read hides a rename that really happened. Returns the
 * expected name on success, the last mismatched name seen when the
 * document consistently reports another name, or null when the
 * document could not be re-read at all. A read error and an
 * unreadable document are the same outcome here — both mean "could
 * not verify", never "did not rename".
 */
private fun readVerifiedName(
    backend: RenameBackend,
    documentUri: String,
    expectedName: String,
): String? {
    var lastSeen: String? = null
    repeat(2) {
        val actual = try {
            backend.displayName(documentUri)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        if (actual == expectedName) {
            return actual
        }
        if (actual != null) {
            lastSeen = actual
        }
    }
    return lastSeen
}

/**
 * Up-front batch validation: planned destinations that already exist and
 * are not vacated by another pending op (chain renames). Empty = safe to
 * start. Advisory only - the per-op check at execution time stays the
 * authoritative TOCTOU guard.
 */
fun preflightConflicts(
    planned: List<RenameOp>,
    existingNames: Set<String>,
): List<String> {
    val vacated = planned.map { it.oldName }.toSet()
    return planned
        .filter { it.newName in existingNames && it.newName !in vacated }
        .map { "${it.oldName} -> ${it.newName} (target exists)" }
        .distinct()
}

fun executePlan(    ordered: List<RenameOp>,
    cyclic: List<RenameOp>,
    sourceUriOf: (RenameOp) -> String,
    treeUri: String,
    treeDocumentId: String,
    backend: RenameBackend,
    onResult: ((OpResult) -> Unit)? = null,
): ExecuteResult {
    val results = mutableListOf<OpResult>()

    fun process(op: RenameOp): OpResult {
        val occupied = try {
            backend.destinationExists(treeUri, treeDocumentId, op.newName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            throw e
        } catch (e: Exception) {
            return OpResult(
                op,
                OpOutcome.SKIPPED,
                "could not check destination: ${messageOf(e)}",
            )
        }
        if (occupied) {
            return OpResult(op, OpOutcome.SKIPPED, "target already exists")
        }
        val sourceUri = sourceUriOf(op)
        val newUri = try {
            backend.rename(sourceUri, op.newName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            throw e
        } catch (e: Exception) {
            return OpResult(
                op,
                OpOutcome.ERROR,
                "rename failed: ${messageOf(e)}",
            )
        }
        if (newUri == null) {
            return OpResult(op, OpOutcome.SKIPPED, "rename refused")
        }
        // The rename ran (newUri is non-null): the file IS renamed on
        // disk. A failed verification read must never downgrade it to
        // a skip — the result keeps the post-rename URI so the
        // manifest stamps it renamed_unverified, which stays
        // restorable.
        val actual = readVerifiedName(backend, newUri, op.newName)
        if (actual == null) {
            return OpResult(
                op,
                OpOutcome.UNVERIFIED,
                "rename reported success but the document " +
                    "could not be re-read",
                newUri,
            )
        }
        if (actual != op.newName) {
            return OpResult(
                op,
                OpOutcome.UNVERIFIED,
                "rename reported success but the document is " +
                    "still named $actual",
                newUri,
            )
        }
        return OpResult(op, OpOutcome.RENAMED, "renamed", newUri)
    }

    for (op in ordered) {
        val result = process(op)
        results.add(result)
        onResult?.invoke(result)
    }
    for (op in cyclic) {
        val result = OpResult(op, OpOutcome.ERROR, "cyclic rename order")
        results.add(result)
        onResult?.invoke(result)
    }
    return ExecuteResult(results)
}

enum class UndoOutcome {
    RESTORED,
    SKIPPED,
    ERROR,
}

data class UndoRowResult(
    val row: ManifestRow,
    val outcome: UndoOutcome,
    val detail: String,
)

data class UndoResult(val results: List<UndoRowResult>) {
    val restoredCount: Int =
        results.count { it.outcome == UndoOutcome.RESTORED }
    val skippedCount: Int =
        results.count { it.outcome == UndoOutcome.SKIPPED }
    val errorCount: Int =
        results.count { it.outcome == UndoOutcome.ERROR }
}

fun undoRows(
    rows: List<ManifestRow>,
    documentUrisOf: (ManifestRow) -> List<String>,
    treeUri: String,
    treeDocumentId: String,
    backend: RenameBackend,
): UndoResult {
    val results = mutableListOf<UndoRowResult>()
    for (row in undoOrder(rows)) {
        if (!isRestorable(row)) {
            results.add(
                UndoRowResult(
                    row,
                    UndoOutcome.SKIPPED,
                    "not a completed rename",
                ),
            )
            continue
        }
        val occupied = try {
            backend.destinationExists(
                treeUri,
                treeDocumentId,
                row.originalName,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            results.add(
                UndoRowResult(
                    row,
                    UndoOutcome.ERROR,
                    "could not check destination: ${messageOf(e)}",
                ),
            )
            continue
        }
        if (occupied) {
            results.add(
                UndoRowResult(
                    row,
                    UndoOutcome.ERROR,
                    "target already exists",
                ),
            )
            continue
        }
        val candidates = documentUrisOf(row)
            .distinct()
            .filter { it.isNotEmpty() }
        if (candidates.isEmpty()) {
            results.add(
                UndoRowResult(
                    row,
                    UndoOutcome.ERROR,
                    "no document URI to restore from",
                ),
            )
            continue
        }
        var lastDetail = "rename refused"
        var restored = false
        for (documentUri in candidates) {
            val newUri = try {
                backend.rename(documentUri, row.originalName)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastDetail = "rename failed: ${messageOf(e)}"
                continue
            }
            if (newUri == null) {
                lastDetail = "rename refused"
                continue
            }
            // Same retry as the execute path: a stale cached name
            // immediately after the restore must not fail it.
            val actual = readVerifiedName(
                backend,
                newUri,
                row.originalName,
            )
            if (actual != row.originalName) {
                lastDetail = "rename reported success but the document " +
                    "could not be verified"
                continue
            }
            restored = true
            break
        }
        if (restored) {
            results.add(
                UndoRowResult(
                    row,
                    UndoOutcome.RESTORED,
                    "restored",
                ),
            )
        } else {
            results.add(
                UndoRowResult(
                    row,
                    UndoOutcome.ERROR,
                    lastDetail,
                ),
            )
        }
    }
    return UndoResult(results)
}

data class DiscoveryCounts(
    val scanned: Int,
    val photos: Int,
    val videos: Int,
    val unsupported: Int,
    val skippedDirs: Int,
    val skippedRows: Int,
    val warnings: List<String>,
)

fun discoveryCounts(
    photos: Int,
    videos: Int,
    unsupported: Int,
    skippedDirs: Int,
    skippedRows: Int,
    warnings: List<String>,
): DiscoveryCounts {
    return DiscoveryCounts(
        scanned = photos + videos + unsupported + skippedDirs + skippedRows,
        photos = photos,
        videos = videos,
        unsupported = unsupported,
        skippedDirs = skippedDirs,
        skippedRows = skippedRows,
        warnings = warnings,
    )
}

data class PlanCounts(
    val toRename: Int,
    val clean: Int,
    val collisions: Int,
    val emptyResults: Int,
    val symlinks: Int,
    val scanned: Int,
)

fun planCounts(report: RenameReport): PlanCounts {
    return PlanCounts(
        toRename = report.toRename,
        clean = report.skippedNoPrefix,
        collisions = report.collisionCount,
        emptyResults = report.skippedEmptyResult,
        symlinks = report.skippedSymlink,
        scanned = report.scanned,
    )
}

fun countsReconcile(
    discovery: DiscoveryCounts,
    plan: PlanCounts,
): Boolean {
    val planAddsUp =
        plan.toRename + plan.clean + plan.emptyResults +
            plan.collisions + plan.symlinks == plan.scanned
    val discoveryAddsUp =
        plan.scanned + discovery.unsupported + discovery.skippedDirs +
            discovery.skippedRows == discovery.scanned
    return planAddsUp && discoveryAddsUp
}

data class SkippedRow(
    val name: String,
    val reason: String,
)

fun skippedRowsFor(
    report: RenameReport,
    entries: List<RenameEntry>,
    unsupportedNames: List<String>,
): List<SkippedRow> {
    val rows = mutableListOf<SkippedRow>()
    val plannedOld = report.planned.map { it.oldName }.toSet()
    val stayingPaths = entries
        .filter { it.isFile && stripLeadingPrefix(it.name) == null }
        .map { it.path }
        .toSet()
    val collisionByName = mutableMapOf<String, Pair<String, String>>()
    for (line in report.skippedCollision) {
        val name = line.substringBefore(" -> ", "")
        val stripped = line.substringAfter(" -> ", "")
            .substringBeforeLast(" (", "")
        val reason = line.substringAfterLast("(", "").removeSuffix(")")
        if (name.isNotEmpty() && stripped.isNotEmpty() &&
            reason.isNotEmpty()
        ) {
            collisionByName[name] = stripped to reason
        }
    }
    for (entry in entries) {
        if (entry.name in plannedOld) {
            continue
        }
        val collision = collisionByName[entry.name]
        if (collision != null) {
            val (stripped, reason) = collision
            val display = when (reason) {
                "target exists" -> {
                    val destination = entry.path
                        .dropLast(entry.name.length) + stripped
                    if (destination in stayingPaths) {
                        "target is a file staying put"
                    } else {
                        "target already exists"
                    }
                }
                "duplicate target in batch" ->
                    "duplicate target in this batch"
                else -> reason
            }
            rows.add(SkippedRow(entry.name, display))
            continue
        }
        val stripped = stripLeadingPrefix(entry.name)
        when {
            stripped == null -> rows.add(
                SkippedRow(entry.name, "no camera prefix"),
            )
            stripped.isEmpty() -> rows.add(
                SkippedRow(entry.name, "empty result"),
            )
            else -> rows.add(
                SkippedRow(entry.name, "target already exists"),
            )
        }
    }
    for (name in unsupportedNames) {
        rows.add(SkippedRow(name, "unsupported file type"))
    }
    return rows.sortedBy { it.name }
}

fun buildExecuteReportText(
    folderName: String,
    discovery: DiscoveryCounts,
    plan: PlanCounts,
    result: ExecuteResult,
    manifestName: String?,
    undoAvailable: Boolean,
): String {
    val out = StringBuilder()
    out.append("Renamer report — ").append(folderName).append('\n')
    out.append("Scanned=").append(discovery.scanned)
        .append(" photos=").append(discovery.photos)
        .append(" videos=").append(discovery.videos)
        .append(" unsupported=").append(discovery.unsupported)
        .append(" dirs=").append(discovery.skippedDirs).append('\n')
    out.append("Plan to-rename=").append(plan.toRename)
        .append(" clean=").append(plan.clean)
        .append(" collisions=").append(plan.collisions)
        .append(" empty=").append(plan.emptyResults).append('\n')
    out.append("DONE renamed=").append(result.renamedCount)
        .append('/').append(result.results.size)
        .append(" skipped=").append(result.skippedCount)
        .append(" errors=").append(result.errorCount)
        .append(" unverified=").append(result.unverifiedCount).append('\n')
    for (entry in result.results) {
        if (entry.outcome == OpOutcome.RENAMED) {
            continue
        }
        out.append(entry.outcome.name).append(' ')
            .append(entry.op.oldName).append(" -> ")
            .append(entry.op.newName).append(": ")
            .append(entry.detail).append('\n')
    }
    if (manifestName != null) {
        out.append("Manifest: ").append(manifestName)
            .append(" (app-private storage; clearing app data ")
            .append("loses undo history)").append('\n')
    } else {
        out.append("Manifest: not written — undo is unavailable")
            .append('\n')
    }
    if (undoAvailable) {
        out.append("Undo available").append('\n')
    }
    return out.toString()
}

fun buildUndoReportText(
    folderName: String,
    result: UndoResult,
    manifestName: String?,
): String {
    val out = StringBuilder()
    out.append("Undo report — ").append(folderName).append('\n')
    out.append("UNDO restored=").append(result.restoredCount)
        .append(" skipped=").append(result.skippedCount)
        .append(" errors=").append(result.errorCount).append('\n')
    for (entry in result.results) {
        if (entry.outcome == UndoOutcome.RESTORED) {
            continue
        }
        out.append(entry.outcome.name).append(' ')
            .append(entry.row.newName).append(" -> ")
            .append(entry.row.originalName).append(": ")
            .append(entry.detail).append('\n')
    }
    if (manifestName != null) {
        out.append("Manifest: ").append(manifestName).append('\n')
    }
    return out.toString()
}
