package io.github.jqssun.airplay.audio

import android.graphics.Bitmap
import android.graphics.BitmapFactory

data class TrackInfo(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val genre: String = "",
    val durationMs: Long = 0,
    val coverArt: Bitmap? = null,
) {
    /** False when the current cover cannot be right for [other]. YouTube Music sends the album up to 1 s after the cover. */
    fun sharesCoverWith(other: TrackInfo): Boolean =
        if (title == other.title) album == other.album || album.isEmpty() || other.album.isEmpty()
        else album.isNotEmpty() && album == other.album

    companion object {
        // the height of a 4K screen
        private const val MAX_COVER_PX = 2160

        /** Android stops the app when it draws a bitmap above 100 MB, and any device on the network can send a cover. */
        fun decodeCover(data: ByteArray): Bitmap? {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(data, 0, data.size, options)
            val longest = maxOf(options.outWidth, options.outHeight)
            options.inSampleSize = 1
            while (longest / options.inSampleSize > MAX_COVER_PX) options.inSampleSize *= 2
            options.inJustDecodeBounds = false
            return BitmapFactory.decodeByteArray(data, 0, data.size, options)
        }

        fun fromDmap(map: Map<String, Any>, existingArt: Bitmap? = null): TrackInfo {
            // DMAP data is often wrapped in mlit container
            val flat = _flatten(map)
            return TrackInfo(
                title = flat["minm"] as? String ?: "",
                artist = flat["asar"] as? String ?: "",
                album = flat["asal"] as? String ?: "",
                genre = flat["asgn"] as? String ?: "",
                durationMs = (flat["astm"] as? Long) ?: 0L,
                coverArt = existingArt,
            )
        }

        @Suppress("UNCHECKED_CAST")
        private fun _flatten(map: Map<String, Any>): Map<String, Any> {
            val result = mutableMapOf<String, Any>()
            for ((k, v) in map) {
                if (v is Map<*, *>) {
                    result.putAll(_flatten(v as Map<String, Any>))
                } else {
                    result[k] = v
                }
            }
            return result
        }
    }
}
