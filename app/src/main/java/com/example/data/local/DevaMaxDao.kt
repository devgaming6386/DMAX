package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DevaMaxDao {
    @Query("SELECT * FROM media_items ORDER BY addedAt DESC")
    fun observeAllMedia(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE lastPositionMs > 2000 OR lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT 10")
    fun observeContinuePlaying(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE uri = :uri LIMIT 1")
    suspend fun getMediaByUri(uri: String): MediaItemEntity?

    @Query("SELECT COUNT(*) FROM media_items")
    suspend fun getMediaCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(item: MediaItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMedia(items: List<MediaItemEntity>)

    @Query("UPDATE media_items SET isFavorite = :isFav WHERE id = :mediaId")
    suspend fun updateFavorite(mediaId: Long, isFav: Boolean)

    @Query("UPDATE media_items SET lastPositionMs = :positionMs, lastPlayedAt = :playedAt WHERE id = :mediaId")
    suspend fun updatePlaybackPosition(mediaId: Long, positionMs: Long, playedAt: Long)

    @Query("UPDATE media_items SET playCount = playCount + 1, lastPlayedAt = :playedAt WHERE id = :mediaId")
    suspend fun incrementPlayCount(mediaId: Long, playedAt: Long)

    @Query("UPDATE media_items SET subtitleUri = :subtitleUri WHERE id = :mediaId")
    suspend fun updateSubtitleUri(mediaId: Long, subtitleUri: String?)

    @Query("UPDATE media_items SET durationMs = :durationMs, resolution = :resolution WHERE id = :mediaId")
    suspend fun updateMediaSpecs(mediaId: Long, durationMs: Long, resolution: String)

    @Query("UPDATE media_items SET lastPositionMs = 0, lastPlayedAt = 0")
    suspend fun clearAllHistory()

    @Query("DELETE FROM media_items WHERE id = :mediaId")
    suspend fun deleteMediaById(mediaId: Long)

    @Transaction
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylistsWithMedia(): Flow<List<PlaylistWithMedia>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :playlistId")
    suspend fun renamePlaylist(playlistId: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMediaToPlaylist(crossRef: PlaylistCrossRef)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND mediaId = :mediaId")
    suspend fun removeMediaFromPlaylist(playlistId: Long, mediaId: Long)

    @Query("SELECT * FROM bookmarks WHERE mediaId = :mediaId ORDER BY positionMs ASC")
    fun observeBookmarksForMedia(mediaId: Long): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmark(bookmarkId: Long)
}
