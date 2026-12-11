// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.android.saf

import android.content.ContentResolver
import android.content.Intent

fun persistedGrantUris(resolver: ContentResolver): Set<String> {
    // Read access is what "still persisted" means: a read-only grant is
    // still usable for the viewer and must not be reported LOST. Rename
    // paths fail honestly (grant-loss handling) if write is missing.
    return resolver.persistedUriPermissions
        .filter { it.isReadPermission }
        .map { it.uri.toString() }
        .toSet()
}

fun grantFlags(): Int {
    return Intent.FLAG_GRANT_READ_URI_PERMISSION or
        Intent.FLAG_GRANT_WRITE_URI_PERMISSION
}
