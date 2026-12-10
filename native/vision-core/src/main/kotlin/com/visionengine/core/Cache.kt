// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.core

data class CachedThumb(
    val key: String,
    val bytes: ByteArray,
    val width: Int,
    val height: Int,
) {
    val byteSize: Int
        get() = bytes.size

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is CachedThumb) {
            return false
        }
        return key == other.key &&
            bytes.contentEquals(other.bytes) &&
            width == other.width &&
            height == other.height
    }

    override fun hashCode(): Int {
        var result = key.hashCode()
        result = 31 * result + bytes.contentHashCode()
        result = 31 * result + width
        result = 31 * result + height
        return result
    }
}

class ThumbnailCache(
    val maxEntries: Int = 100,
    val maxBytes: Long = 32L * 1024L * 1024L,
) {
    private val lock = Any()
    private val entries = HashMap<String, CachedThumb>()
    private val order = mutableListOf<String>()
    private var hitCount: Int = 0
    private var missCount: Int = 0
    private var evictionCount: Int = 0

    val hits: Int
        get() = synchronized(lock) { hitCount }

    val misses: Int
        get() = synchronized(lock) { missCount }

    val evictions: Int
        get() = synchronized(lock) { evictionCount }

    val length: Int
        get() = synchronized(lock) { entries.size }

    val currentBytes: Long
        get() = synchronized(lock) { bytesLocked() }

    private fun bytesLocked(): Long {
        var total = 0L
        for (entry in entries.values) {
            total += entry.byteSize
        }
        return total
    }

    fun get(key: String): CachedThumb? = synchronized(lock) {
        val hit = entries[key]
        if (hit == null) {
            missCount += 1
            return@synchronized null
        }
        hitCount += 1
        order.remove(key)
        order.add(key)
        hit
    }

    fun put(thumb: CachedThumb) {
        synchronized(lock) {
            order.remove(thumb.key)
            entries.remove(thumb.key)
            entries[thumb.key] = thumb
            order.add(thumb.key)
            while (entries.size > maxEntries || bytesLocked() > maxBytes) {
                val oldest = order.removeAt(0)
                entries.remove(oldest)
                evictionCount += 1
            }
        }
    }

    fun clear() {
        synchronized(lock) {
            entries.clear()
            order.clear()
        }
    }
}
