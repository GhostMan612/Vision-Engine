// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine

import androidx.exifinterface.media.ExifInterface
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExifWriteResult(
    val changed: Boolean,
    val verified: Boolean,
    val warnings: List<String> = emptyList(),
)

object ExifOps {
    private const val DATE_FORMAT = "yyyy:MM:dd HH:mm:ss"
    private const val MINUTES_PER_HOUR = 60L

    private val gpsTags = listOf(
        ExifInterface.TAG_GPS_LATITUDE,
        ExifInterface.TAG_GPS_LATITUDE_REF,
        ExifInterface.TAG_GPS_LONGITUDE,
        ExifInterface.TAG_GPS_LONGITUDE_REF,
        ExifInterface.TAG_GPS_ALTITUDE,
        ExifInterface.TAG_GPS_ALTITUDE_REF,
        ExifInterface.TAG_GPS_SPEED,
        ExifInterface.TAG_GPS_SPEED_REF,
        ExifInterface.TAG_GPS_DEST_BEARING,
        ExifInterface.TAG_GPS_DEST_BEARING_REF,
        ExifInterface.TAG_GPS_DATESTAMP,
        ExifInterface.TAG_GPS_DEST_LATITUDE,
        ExifInterface.TAG_GPS_DEST_LATITUDE_REF,
        ExifInterface.TAG_GPS_DEST_LONGITUDE,
        ExifInterface.TAG_GPS_DEST_LONGITUDE_REF,
        ExifInterface.TAG_GPS_DEST_DISTANCE,
        ExifInterface.TAG_GPS_DEST_DISTANCE_REF,
        ExifInterface.TAG_GPS_H_POSITIONING_ERROR,
    )

    fun shiftDateTime(path: String, minutes: Long): ExifWriteResult {
        val exif = ExifInterface(path)
        val raw = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
            ?: exif.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED)
        if (raw == null) {
            return ExifWriteResult(
                changed = false,
                verified = false,
                warnings = listOf("no date-time tag to shift"),
            )
        }
        val shifted = shiftTimestamp(raw, minutes)
            ?: return ExifWriteResult(
                changed = false,
                verified = false,
                warnings = listOf("unparseable date-time value: $raw"),
            )
        val tag = if (exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) != null) {
            ExifInterface.TAG_DATETIME_ORIGINAL
        } else {
            ExifInterface.TAG_DATETIME_DIGITIZED
        }
        exif.setAttribute(tag, shifted)
        return writeAndVerify(exif, path, tag, shifted)
    }

    fun stripGps(path: String): ExifWriteResult {
        val exif = ExifInterface(path)
        val latLongBefore = FloatArray(2)
        val hadGps = exif.getLatLong(latLongBefore)
        for (tag in gpsTags) {
            exif.setAttribute(tag, null)
        }
        val result = writeAndVerify(exif, path, ExifInterface.TAG_GPS_LATITUDE, null)
        val fresh = try {
            ExifInterface(path)
        } catch (e: IOException) {
            return result.copy(
                changed = false,
                verified = false,
                warnings = result.warnings + "read-back failed: ${e.message}",
            )
        }
        val latLongAfter = FloatArray(2)
        val gpsGone = !fresh.getLatLong(latLongAfter) &&
            !fresh.hasAttribute(ExifInterface.TAG_GPS_LATITUDE) &&
            !fresh.hasAttribute(ExifInterface.TAG_GPS_LONGITUDE)
        return ExifWriteResult(
            changed = hadGps && result.verified && gpsGone,
            verified = result.verified && gpsGone,
            warnings = result.warnings + if (gpsGone) {
                emptyList()
            } else {
                listOf("GPS still readable after strip")
            },
        )
    }

    fun setOrientation(path: String, orientation: Int): ExifWriteResult {
        val exif = ExifInterface(path)
        exif.setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
        return writeAndVerify(exif, path, ExifInterface.TAG_ORIENTATION, orientation.toString())
    }

    private fun shiftTimestamp(raw: String, minutes: Long): String? {
        val format = SimpleDateFormat(DATE_FORMAT, Locale.US).apply { isLenient = false }
        val date = try {
            format.parse(raw)
        } catch (e: ParseException) {
            null
        } ?: return null
        val shifted = date.time + minutes * MINUTES_PER_HOUR * 1000L
        return SimpleDateFormat(DATE_FORMAT, Locale.US).format(Date(shifted))
    }

    private fun writeAndVerify(
        exif: ExifInterface,
        path: String,
        tag: String,
        expected: String?,
    ): ExifWriteResult {
        try {
            exif.saveAttributes()
        } catch (e: IOException) {
            return ExifWriteResult(
                changed = false,
                verified = false,
                warnings = listOf("save failed: ${e.message}"),
            )
        }
        val fresh = try {
            ExifInterface(path)
        } catch (e: IOException) {
            return ExifWriteResult(
                changed = false,
                verified = false,
                warnings = listOf("read-back failed: ${e.message}"),
            )
        }
        val actual = fresh.getAttribute(tag)
        val verified = if (expected == null) actual == null else actual == expected
        val warnings = mutableListOf<String>()
        if (!verified) {
            warnings.add("read-back mismatch on $tag: expected=$expected actual=$actual")
        }
        return ExifWriteResult(
            changed = expected != null && verified,
            verified = verified,
            warnings = warnings,
        )
    }
}
