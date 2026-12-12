package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.local.DevaMaxDao
import com.example.data.local.MediaItemEntity
import com.example.data.local.PlaylistCrossRef
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistWithMedia
import com.example.data.model.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MediaRepository(
    private val context: Context,
    private val dao: DevaMaxDao
) {
    val allMedia: Flow<List<MediaItemEntity>> = dao.observeAllMedia()
    val continuePlaying: Flow<List<MediaItemEntity>> = dao.observeContinuePlaying()
    val playlists: Flow<List<PlaylistWithMedia>> = dao.observePlaylistsWithMedia()

    fun observeBookmarks(mediaId: Long): Flow<List<BookmarkEntity>> =
        dao.observeBookmarksForMedia(mediaId)

    suspend fun seedBuiltInSamplesIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.getMediaCount() > 0) return@withContext
        val pkg = context.packageName
        val samples = listOf(
            MediaItemEntity(
                uri = "android.resource://$pkg/${R.raw.devamax_ambient_horizon}",
                title = "Ambient Horizon (Studio Master)",
                artist = "DevaMax Acoustic Lab",
                album = "DevaMax Reference Audio",
                mediaType = MediaType.AUDIO,
                mimeType = "audio/wav",
                durationMs = 20_000L,
                isBuiltInSample = true
            ),
            MediaItemEntity(
                uri = "android.resource://$pkg/${R.raw.devamax_midnight_synth}",
                title = "Midnight Synthwave Pulse",
                artist = "DevaMax Acoustic Lab",
                album = "DevaMax Reference Audio",
                mediaType = MediaType.AUDIO,
                mimeType = "audio/wav",
                durationMs = 20_000L,
                isBuiltInSample = true
            )
        )
        dao.insertAllMedia(samples)
    }

    suspend fun importLocalUri(uri: Uri, preferredIsVideo: Boolean? = null): MediaItemEntity =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            val uriStr = uri.toString()
            val existing = dao.getMediaByUri(uriStr)
            if (existing != null) return@withContext existing

            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri) ?: ""
            var displayName = uri.lastPathSegment ?: "Untitled Media"

            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        displayName = cursor.getString(idx) ?: displayName
                    }
                }
            }

            val cleanTitle = displayName.substringBeforeLast('.').ifBlank { displayName }
            var durationMs = 0L
            var artist = ""
            var album = ""
            var resolution = ""
            var detectedVideo = preferredIsVideo ?: mimeType.startsWith("video/")

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST) ?: ""
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM) ?: ""
                val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                if (hasVideo == "yes" || (!w.isNullOrBlank() && !h.isNullOrBlank())) {
                    detectedVideo = true
                    if (!w.isNullOrBlank() && !h.isNullOrBlank()) {
                        resolution = "${w}x${h}"
                    }
                } else if (preferredIsVideo == null && mimeType.startsWith("audio/")) {
                    detectedVideo = false
                }
            } catch (_: Exception) {
                // Keep defaults when metadata retriever cannot inspect container
            } finally {
                runCatching { retriever.release() }
            }

            val mediaType = if (detectedVideo) MediaType.VIDEO else MediaType.AUDIO
            val entity = MediaItemEntity(
                uri = uriStr,
                title = cleanTitle,
                artist = artist,
                album = album,
                mediaType = mediaType,
                mimeType = mimeType,
                durationMs = durationMs,
                resolution = resolution
            )
            val id = dao.insertMedia(entity)
            entity.copy(id = id)
        }

    suspend fun addStreamUrl(
        url: String,
        title: String,
        isVideoStream: Boolean
    ): MediaItemEntity = withContext(Dispatchers.IO) {
        val trimmedUrl = url.trim()
        val existing = dao.getMediaByUri(trimmedUrl)
        if (existing != null) return@withContext existing

        val derivedTitle = title.trim().ifBlank {
            Uri.parse(trimmedUrl).lastPathSegment?.substringBeforeLast('.')?.ifBlank { null }
                ?: "Network Stream"
        }
        val mediaType = if (isVideoStream) MediaType.STREAM_VIDEO else MediaType.STREAM_AUDIO
        val mime = when {
            trimmedUrl.contains(".m3u8", ignoreCase = true) -> "application/x-mpegURL"
            trimmedUrl.contains(".mpd", ignoreCase = true) -> "application/dash+xml"
            isVideoStream -> "video/mp4"
            else -> "audio/mpeg"
        }
        val entity = MediaItemEntity(
            uri = trimmedUrl,
            title = derivedTitle,
            artist = "Network Stream",
            mediaType = mediaType,
            mimeType = mime
        )
        val id = dao.insertMedia(entity)
        entity.copy(id = id)
    }

    suspend fun toggleFavorite(mediaId: Long, isFavorite: Boolean) =
        dao.updateFavorite(mediaId, isFavorite)

    suspend fun savePosition(mediaId: Long, positionMs: Long) =
        dao.updatePlaybackPosition(mediaId, positionMs.coerceAtLeast(0L), System.currentTimeMillis())

    suspend fun recordPlay(mediaId: Long) =
        dao.incrementPlayCount(mediaId, System.currentTimeMillis())

    suspend fun updateSubtitleUri(mediaId: Long, subtitleUri: String?) =
        dao.updateSubtitleUri(mediaId, subtitleUri)

    suspend fun updateMediaSpecs(mediaId: Long, durationMs: Long, resolution: String) =
        dao.updateMediaSpecs(mediaId, durationMs, resolution)

    suspend fun clearHistory() = dao.clearAllHistory()

    suspend fun deleteMedia(mediaId: Long) = dao.deleteMediaById(mediaId)

    suspend fun createPlaylist(name: String): Long =
        dao.insertPlaylist(PlaylistEntity(name = name.trim()))

    suspend fun renamePlaylist(playlistId: Long, name: String) =
        dao.renamePlaylist(playlistId, name.trim())

    suspend fun deletePlaylist(playlistId: Long) = dao.deletePlaylist(playlistId)

    suspend fun addToPlaylist(playlistId: Long, mediaId: Long) =
        dao.addMediaToPlaylist(PlaylistCrossRef(playlistId = playlistId, mediaId = mediaId))

    suspend fun removeFromPlaylist(playlistId: Long, mediaId: Long) =
        dao.removeMediaFromPlaylist(playlistId, mediaId)

    suspend fun addBookmark(mediaId: Long, positionMs: Long, label: String) =
        dao.insertBookmark(
            BookmarkEntity(
                mediaId = mediaId,
                positionMs = positionMs,
                label = label.trim().ifBlank { "Bookmark" }
            )
        )

    suspend fun deleteBookmark(bookmarkId: Long) = dao.deleteBookmark(bookmarkId)
}
