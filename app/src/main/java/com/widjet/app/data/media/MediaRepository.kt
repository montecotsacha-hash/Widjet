package com.widjet.app.data.media

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import com.widjet.app.core.util.scaleToMax
import com.widjet.app.core.util.withRoundedCorners

data class NowPlaying(
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val artwork: Bitmap?,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val packageName: String = "",
    val isDemo: Boolean = false,
)

object MediaRepository {

    fun hasAccess(context: Context): Boolean {
        val manager = context.getSystemService(MediaSessionManager::class.java) ?: return false
        return runCatching {
            manager.getActiveSessions(listenerComponent(context))
            true
        }.getOrDefault(false)
    }

    fun readNowPlaying(context: Context): NowPlaying? = runCatching {
        val controller = activeController(context) ?: return null
        val metadata = controller.metadata
        val description = metadata?.description
        val title = description?.title?.toString()?.trim()?.takeIf { it.isNotBlank() }
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim()?.takeIf { it.isNotBlank() }
            ?: return null
        val artist = description?.subtitle?.toString()?.trim()?.takeIf { it.isNotBlank() }
            ?: description?.description?.toString()?.trim()?.takeIf { it.isNotBlank() }
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)?.trim()?.takeIf { it.isNotBlank() }
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)?.trim()?.takeIf { it.isNotBlank() }
            ?: "Lecture en cours"

        val rawArtwork = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: description?.iconBitmap
            ?: description?.iconUri?.let { loadArtworkFromUri(context, it) }
        val artwork = rawArtwork?.scaleToMax(320)?.withRoundedCorners(0.22f)
        val state = controller.playbackState

        NowPlaying(
            title = title,
            artist = artist,
            isPlaying = state?.state == PlaybackState.STATE_PLAYING,
            artwork = artwork,
            durationMs = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L,
            positionMs = state?.position ?: 0L,
            packageName = controller.packageName.orEmpty(),
        )
    }.getOrNull()

    /** Actions : "toggle", "next", "previous". Renvoie false si aucun lecteur actif n'est accessible. */
    fun control(context: Context, action: String): Boolean = runCatching {
        val controller = activeController(context) ?: return false
        val controls = controller.transportControls
        when (action) {
            "toggle" -> {
                if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) controls.pause() else controls.play()
            }
            "next" -> controls.skipToNext()
            "previous" -> controls.skipToPrevious()
            else -> return false
        }
        true
    }.getOrDefault(false)

    private fun activeController(context: Context): MediaController? {
        val manager = context.getSystemService(MediaSessionManager::class.java) ?: return null
        val sessions = runCatching { manager.getActiveSessions(listenerComponent(context)) }.getOrNull() ?: return null
        if (sessions.isEmpty()) return null
        return sessions.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: sessions.firstOrNull { it.metadata?.description?.title != null }
            ?: sessions.firstOrNull { it.playbackState != null }
    }

    private fun listenerComponent(context: Context) =
        ComponentName(context.applicationContext, MediaListenerService::class.java)

    private fun loadArtworkFromUri(context: Context, uri: Uri): Bitmap? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream) }
    }.getOrNull()
}
