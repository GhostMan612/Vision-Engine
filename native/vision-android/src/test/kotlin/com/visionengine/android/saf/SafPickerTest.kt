// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.android.saf

import android.database.MatrixCursor
import android.provider.DocumentsContract
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SafPickerTest {
    @Test
    fun cameraIsTheDefaultWhenItHasEntries() {
        val uri = defaultPickerTreeUri { _ ->
            MatrixCursor(
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID),
            ).apply {
                addRow(arrayOf("primary:DCIM/Camera/IMG_1.jpg"))
            }
        }
        assertEquals(EXTERNAL_STORAGE_AUTHORITY, uri.authority)
        assertEquals(
            "primary:DCIM/Camera",
            DocumentsContract.getTreeDocumentId(uri),
        )
    }

    @Test
    fun picturesIsTheFallbackWhenCameraIsEmptyOrUnreadable() {
        val empty = defaultPickerTreeUri { _ ->
            MatrixCursor(arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID))
        }
        assertEquals(
            "primary:Pictures",
            DocumentsContract.getTreeDocumentId(empty),
        )
        val failing = defaultPickerTreeUri {
            throw SecurityException("no access")
        }
        assertEquals(
            "primary:Pictures",
            DocumentsContract.getTreeDocumentId(failing),
        )
    }
}
