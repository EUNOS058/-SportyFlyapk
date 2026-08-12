package com.example.data.util

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(UnstableApi::class)
object PlayerManager {

    @Volatile
    private var exoPlayerInstance: ExoPlayer? = null

    fun getPlayer(context: Context): ExoPlayer {
        val appContext = context.applicationContext
        return exoPlayerInstance ?: synchronized(this) {
            exoPlayerInstance ?: createPlayer(appContext).also { exoPlayerInstance = it }
        }
    }

    private fun createPlayer(appContext: Context): ExoPlayer {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/118.0.0.0 Mobile Safari/537.36 SportyFly/1.0")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(4000) // 4 second hard connection timeout
            .setReadTimeoutMs(4000)    // 4 second hard read timeout
            .setDefaultRequestProperties(
                mapOf(
                    "User-Agent" to "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/118.0.0.0 Mobile Safari/537.36 SportyFly/1.0",
                    "Accept" to "*/*"
                )
            )

        val mediaSourceFactory = DefaultMediaSourceFactory(appContext)
            .setDataSourceFactory(httpDataSourceFactory)

        return ExoPlayer.Builder(appContext)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
    }

    suspend fun prepareAndPlay(context: Context, streamUrl: String, autoPlay: Boolean = true) = withContext(Dispatchers.IO) {
        val player = getPlayer(context)
        val uri = Uri.parse(streamUrl)
        val mediaItemBuilder = MediaItem.Builder().setUri(uri)
        if (streamUrl.contains(".m3u8", ignoreCase = true)) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        } else if (streamUrl.contains(".mpd", ignoreCase = true)) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
        } else if (streamUrl.contains(".mp4", ignoreCase = true)) {
            mediaItemBuilder.setMimeType(MimeTypes.VIDEO_MP4)
        }
        val mediaItem = mediaItemBuilder.build()

        withContext(Dispatchers.Main) {
            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = autoPlay
        }
    }

    fun release() {
        synchronized(this) {
            exoPlayerInstance?.apply {
                stop()
                clearMediaItems()
                release()
            }
            exoPlayerInstance = null
        }
    }
}
