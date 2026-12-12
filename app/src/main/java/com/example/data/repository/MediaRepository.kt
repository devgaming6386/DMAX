package com.example.data.repository

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.core.net.toUri
import android.provider.DocumentsContract
import android.provider.MediaStore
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
            var detectedVideo = preferredIsVideo ?: detectIsVideo(displayName, mimeType)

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

    suspend fun scanAccessibleMediaStore(): Int = withContext(Dispatchers.IO) {
        var added = 0
        added += queryMediaStoreCollection(
            collectionUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            isVideo = true
        )
        added += queryMediaStoreCollection(
            collectionUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            isVideo = false
        )
        added
    }

    private suspend fun queryMediaStoreCollection(
        collectionUri: Uri,
        isVideo: Boolean
    ): Int {
        val resolver = context.contentResolver
        val projection = if (isVideo) {
            arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.TITLE,
                MediaStore.Video.Media.MIME_TYPE,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT
            )
        } else {
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.MIME_TYPE,
                MediaStore.Audio.Media.DURATION
            )
        }

        var count = 0
        runCatching {
            resolver.query(collectionUri, projection, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndex(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                val titleCol = cursor.getColumnIndex(MediaStore.MediaColumns.TITLE)
                val mimeCol = cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
                val durCol = cursor.getColumnIndex(MediaStore.MediaColumns.DURATION)
                val artistCol = if (!isVideo) cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST) else -1
                val albumCol = if (!isVideo) cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM) else -1
                val widthCol = if (isVideo) cursor.getColumnIndex(MediaStore.Video.Media.WIDTH) else -1
                val heightCol = if (isVideo) cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT) else -1

                while (cursor.moveToNext()) {
                    if (idCol < 0) continue
                    val id = cursor.getLong(idCol)
                    val contentUri = ContentUris.withAppendedId(collectionUri, id)
                    val uriStr = contentUri.toString()
                    if (dao.getMediaByUri(uriStr) != null) continue

                    val displayName = if (nameCol >= 0) cursor.getString(nameCol) ?: "" else ""
                    val rawTitle = if (titleCol >= 0) cursor.getString(titleCol) ?: "" else ""
                    val title = rawTitle.ifBlank {
                        displayName.substringBeforeLast('.').ifBlank { "Untitled Media" }
                    }
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol) ?: "" else ""
                    val durationMs = if (durCol >= 0) cursor.getLong(durCol).coerceAtLeast(0L) else 0L
                    val artist = if (artistCol >= 0) {
                        cursor.getString(artistCol)?.takeIf { it != "<unknown>" }.orEmpty()
                    } else ""
                    val album = if (albumCol >= 0) {
                        cursor.getString(albumCol)?.takeIf { it != "<unknown>" }.orEmpty()
                    } else ""
                    val w = if (widthCol >= 0) cursor.getInt(widthCol) else 0
                    val h = if (heightCol >= 0) cursor.getInt(heightCol) else 0
                    val resolution = if (w > 0 && h > 0) "${w}x${h}" else ""

                    if (!isSupportedMediaFile(displayName, mime) && durationMs <= 0L) continue

                    dao.insertMedia(
                        MediaItemEntity(
                            uri = uriStr,
                            title = title,
                            artist = artist,
                            album = album,
                            mediaType = if (isVideo) MediaType.VIDEO else MediaType.AUDIO,
                            mimeType = mime,
                            durationMs = durationMs,
                            resolution = resolution
                        )
                    )
                    count++
                }
            }
        }
        return count
    }

    suspend fun scanDocumentTree(treeUri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val resolver = context.contentResolver
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?: return@withContext 0

        val queue = ArrayDeque<String>()
        queue.add(rootDocId)
        var newlyAdded = 0
        var scannedDirs = 0
        val maxDirs = 300

        while (queue.isNotEmpty() && scannedDirs < maxDirs) {
            val parentDocId = queue.removeFirst()
            scannedDirs++
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
            runCatching {
                resolver.query(
                    childrenUri,
                    arrayOf(
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE
                    ),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    while (cursor.moveToNext()) {
                        val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                        val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "" else ""
                        val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "" else ""

                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            if (name.isNotBlank() && !name.startsWith(".")) {
                                queue.add(docId)
                            }
                        } else if (isSupportedMediaFile(name, mime)) {
                            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                            val uriStr = docUri.toString()
                            if (dao.getMediaByUri(uriStr) == null) {
                                importTreeDocument(docUri, name, mime)
                                newlyAdded++
                            }
                        }
                    }
                }
            }
        }
        newlyAdded
    }

    private suspend fun importTreeDocument(
        docUri: Uri,
        displayName: String,
        mimeType: String
    ): MediaItemEntity {
        val cleanTitle = displayName.substringBeforeLast('.').ifBlank { displayName }
        var durationMs = 0L
        var artist = ""
        var album = ""
        var resolution = ""
        var detectedVideo = detectIsVideo(displayName, mimeType)

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, docUri)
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
            } else if (mimeType.startsWith("audio/")) {
                detectedVideo = false
            }
        } catch (_: Exception) {
            // Keep extension/MIME-derived defaults
        } finally {
            runCatching { retriever.release() }
        }

        val entity = MediaItemEntity(
            uri = docUri.toString(),
            title = cleanTitle,
            artist = artist,
            album = album,
            mediaType = if (detectedVideo) MediaType.VIDEO else MediaType.AUDIO,
            mimeType = mimeType,
            durationMs = durationMs,
            resolution = resolution
        )
        val id = dao.insertMedia(entity)
        return entity.copy(id = id)
    }

    private fun isSupportedMediaFile(name: String, mime: String): Boolean {
        if (mime.startsWith("video/") || mime.startsWith("audio/")) return true
        if (mime == "application/ogg" || mime == "application/x-matroska") return true
        val ext = name.substringAfterLast('.', "").lowercase()
        return ext in VIDEO_EXTENSIONS || ext in AUDIO_EXTENSIONS
    }

    private fun detectIsVideo(name: String, mime: String): Boolean {
        if (mime.startsWith("video/") || mime == "application/x-matroska") return true
        if (mime.startsWith("audio/") || mime == "application/ogg") return false
        val ext = name.substringAfterLast('.', "").lowercase()
        return ext in VIDEO_EXTENSIONS
    }

    private companion object {
        val VIDEO_EXTENSIONS = setOf(
            "mp4", "mkv", "webm", "mov", "avi", "3gp", "3gpp", "m4v", "ts", "m2ts",
            "flv", "f4v", "wmv", "mpg", "mpeg", "m2v", "vob", "ogv", "rmvb", "asf", "divx"
        )
        val AUDIO_EXTENSIONS = setOf(
            "mp3", "wav", "flac", "aac", "m4a", "m4b", "m4p", "mp2", "ogg", "opus",
            "wma", "amr", "3ga", "mid", "midi", "aiff", "alac", "mka", "ac3", "dts", "ape", "wv", "caf"
        )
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
            trimmedUrl.toUri().lastPathSegment?.substringBeforeLast('.')?.ifBlank { null }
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
