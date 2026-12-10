// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.android.saf

import android.content.ContentResolver
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.DocumentsContract

const val EXTERNAL_STORAGE_AUTHORITY: String = "com.android.externalstorage.documents"

fun picturesTreeUri(): Uri {
    return DocumentsContract.buildTreeDocumentUri(
        EXTERNAL_STORAGE_AUTHORITY,
        "primary:Pictures",
    )
}

/**
 * Initial folder for the picker: DCIM/Camera when it has entries (that
 * is where camera files live), else Pictures.
 */
fun defaultPickerTreeUri(resolver: ContentResolver): Uri {
    return defaultPickerTreeUri { uri ->
        resolver.query(
            uri,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID),
            null,
            null,
            null,
        )
    }
}

internal fun defaultPickerTreeUri(query: (Uri) -> Cursor?): Uri {
    val camera = DocumentsContract.buildTreeDocumentUri(
        EXTERNAL_STORAGE_AUTHORITY,
        "primary:DCIM/Camera",
    )
    val children = DocumentsContract.buildChildDocumentsUriUsingTree(
        camera,
        DocumentsContract.getTreeDocumentId(camera),
    )
    val hasCamera = try {
        query(children)?.use { it.count > 0 } ?: false
    } catch (e: Exception) {
        false
    }
    return if (hasCamera) camera else picturesTreeUri()
}

fun buildTreePickerIntent(initialUri: Uri?): Intent {
    return Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
        addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION,
        )
        if (initialUri != null) {
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, initialUri)
        }
    }
}
