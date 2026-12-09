package com.cao.dap

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore.Audio.Media
import android.util.LruCache
import android.util.Size
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val track: Int,
    val uri: Uri,
    val mime: String = "",
)

data class Album(
    val id: Long,
    val name: String,
    val artist: String,
    val songs: List<Song>,
)

private val albumArtBase: Uri = Uri.parse("content://media/external/audio/albumart")

fun Song.toMediaItem(): MediaItem =
    MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(album)
                .setArtworkUri(ContentUris.withAppendedId(albumArtBase, albumId))
                .build()
        )
        .build()

fun List<Song>.toAlbums(): List<Album> =
    groupBy { it.albumId }
        .map { (id, list) ->
            val sorted = list.sortedBy { it.track }
            Album(id, sorted.first().album, sorted.first().artist, sorted)
        }
        .sortedBy { it.name.lowercase() }

object MusicRepository {
    /** Quét toàn bộ nhạc mà MediaStore đã index (bộ nhớ trong + thẻ microSD). */
    fun load(context: Context): List<Song> {
        val projection = arrayOf(
            Media._ID, Media.TITLE, Media.ARTIST, Media.ALBUM,
            Media.ALBUM_ID, Media.DURATION, Media.TRACK, Media.MIME_TYPE,
        )
        val selection = "${Media.IS_MUSIC} != 0 AND ${Media.DURATION} > 0"
        val out = ArrayList<Song>()

        context.contentResolver.query(
            Media.EXTERNAL_CONTENT_URI, projection, selection, null, null
        )?.use { c ->
            val idCol = c.getColumnIndexOrThrow(Media._ID)
            val titleCol = c.getColumnIndexOrThrow(Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(Media.ARTIST)
            val albumCol = c.getColumnIndexOrThrow(Media.ALBUM)
            val albumIdCol = c.getColumnIndexOrThrow(Media.ALBUM_ID)
            val durCol = c.getColumnIndexOrThrow(Media.DURATION)
            val trackCol = c.getColumnIndexOrThrow(Media.TRACK)
            val mimeCol = c.getColumnIndexOrThrow(Media.MIME_TYPE)

            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                out += Song(
                    id = id,
                    title = c.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Không tên",
                    artist = clean(c.getString(artistCol), "Không rõ nghệ sĩ"),
                    album = clean(c.getString(albumCol), "Không rõ album"),
                    albumId = c.getLong(albumIdCol),
                    durationMs = c.getLong(durCol),
                    track = c.getInt(trackCol),
                    uri = ContentUris.withAppendedId(Media.EXTERNAL_CONTENT_URI, id),
                    mime = c.getString(mimeCol) ?: "",
                )
            }
        }

        return out.sortedWith(
            compareBy<Song>({ it.artist.lowercase() }, { it.album.lowercase() }, { it.track }, { it.title.lowercase() })
        )
    }

    private fun clean(value: String?, fallback: String): String =
        if (value.isNullOrBlank() || value == "<unknown>") fallback else value
}

/** Cache ảnh bìa lấy từ chính file nhạc (ảnh nhúng trong tag). */
object ArtCache {
    private val cache = LruCache<String, Bitmap>(60)
    private val colors = HashMap<Long, Int>()

    /** Màu trung bình của ảnh bìa, dùng làm nền gradient kiểu Spotify. */
    suspend fun color(context: Context, song: Song): Int? {
        colors[song.albumId]?.let { return it }
        val b = get(context, song, 128) ?: return null
        val c = withContext(Dispatchers.Default) {
            try {
                val sw = if (b.config == Bitmap.Config.HARDWARE) b.copy(Bitmap.Config.ARGB_8888, false) else b
                Bitmap.createScaledBitmap(sw, 1, 1, true).getPixel(0, 0)
            } catch (e: Exception) {
                null
            }
        } ?: return null
        colors[song.albumId] = c
        return c
    }
    private val missing = HashSet<String>()

    suspend fun get(context: Context, song: Song, px: Int): Bitmap? {
        val key = "${song.albumId}:$px"
        cache.get(key)?.let { return it }
        if (key in missing) return null
        val bmp = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.loadThumbnail(song.uri, Size(px, px), null)
            } catch (e: Exception) {
                null
            }
        }
        if (bmp != null) cache.put(key, bmp) else missing += key
        return bmp
    }
}

/** Mô tả định dạng đang phát, ví dụ "FLAC • 44.1kHz • 16-bit" hoặc "MP3 • 44.1kHz • 320kbps". */
fun describeFormat(f: androidx.media3.common.Format?, mime: String): String {
    val sm = f?.sampleMimeType ?: ""
    val mm = mime.lowercase()
    val kind = when {
        sm == androidx.media3.common.MimeTypes.AUDIO_FLAC || "flac" in mm -> "FLAC"
        "wav" in mm -> "WAV"
        sm == androidx.media3.common.MimeTypes.AUDIO_MPEG || "mpeg" in mm || "mp3" in mm -> "MP3"
        sm == androidx.media3.common.MimeTypes.AUDIO_ALAC -> "ALAC"
        sm == androidx.media3.common.MimeTypes.AUDIO_AAC || "aac" in mm || "mp4" in mm -> "AAC"
        sm == androidx.media3.common.MimeTypes.AUDIO_OPUS || "opus" in mm -> "Opus"
        sm == androidx.media3.common.MimeTypes.AUDIO_VORBIS || "ogg" in mm -> "Vorbis"
        sm == androidx.media3.common.MimeTypes.AUDIO_RAW -> "PCM"
        mm.isNotBlank() -> mm.substringAfter("/").uppercase()
        else -> ""
    }
    val parts = mutableListOf<String>()
    if (kind.isNotEmpty()) parts += kind
    if (f != null && f.sampleRate > 0) {
        val khz = f.sampleRate / 1000.0
        parts += if (khz % 1.0 == 0.0) "${khz.toInt()}kHz" else "%.1fkHz".format(khz)
    }
    val bits = when (f?.pcmEncoding) {
        androidx.media3.common.C.ENCODING_PCM_8BIT -> 8
        androidx.media3.common.C.ENCODING_PCM_16BIT -> 16
        androidx.media3.common.C.ENCODING_PCM_24BIT -> 24
        androidx.media3.common.C.ENCODING_PCM_32BIT, androidx.media3.common.C.ENCODING_PCM_FLOAT -> 32
        else -> 0
    }
    if (bits > 0) parts += "$bits-bit"
    val lossy = kind in setOf("MP3", "AAC", "Opus", "Vorbis")
    if (lossy && f != null && f.bitrate > 0) parts += "${f.bitrate / 1000}kbps"
    return parts.joinToString(" • ")
}
