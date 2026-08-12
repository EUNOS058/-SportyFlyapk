package com.example.data.repository

import com.example.data.local.ChannelDao
import com.example.data.local.FavoriteEntity
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.Channel
import com.example.data.sample.SampleChannels
import com.example.data.util.M3uParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ChannelRepository(private val channelDao: ChannelDao) {

    private val dynamicChannelsState = MutableStateFlow(SampleChannels.DEFAULT_CHANNELS)

    // Flow of channels augmented with real-time Room favorite status
    val channelsFlow: Flow<List<Channel>> = combine(
        dynamicChannelsState,
        channelDao.getFavoriteChannelIds()
    ) { channels, favoriteIds ->
        val favSet = favoriteIds.toSet()
        channels.map { channel ->
            channel.copy(isFavorite = favSet.contains(channel.id))
        }
    }

    // Flow of favorited channels only
    val favoriteChannelsFlow: Flow<List<Channel>> = channelsFlow.map { channels ->
        channels.filter { it.isFavorite }
    }

    // Flow of recently watched channels (up to 20)
    val recentlyWatchedChannelsFlow: Flow<List<Channel>> = channelDao.getRecentlyWatchedIds()
        .combine(channelsFlow) { historyIds, channels ->
            val channelMap = channels.associateBy { it.id }
            historyIds.mapNotNull { id -> channelMap[id] }
        }

    suspend fun refreshM3uPlaylists() = withContext(Dispatchers.IO) {
        try {
            val bdChannels = M3uParser.fetchAndParseM3u(
                url = SampleChannels.M3U_BD_URL,
                country = "Bangladesh",
                defaultLanguage = "Bangla"
            )

            val inChannels = M3uParser.fetchAndParseM3u(
                url = SampleChannels.M3U_IN_URL,
                country = "India",
                defaultLanguage = "Hindi"
            )

            if (bdChannels.isNotEmpty() || inChannels.isNotEmpty()) {
                val combined = mutableListOf<Channel>()
                combined.addAll(SampleChannels.DEFAULT_CHANNELS)

                // Add non-duplicate BD and IN channels
                val existingUrls = combined.map { it.streamUrl }.toSet()
                val existingNames = combined.map { it.name.lowercase() }.toSet()

                (bdChannels + inChannels).forEach { channel ->
                    if (channel.streamUrl !in existingUrls && channel.name.lowercase() !in existingNames) {
                        combined.add(channel)
                    }
                }

                dynamicChannelsState.value = combined
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun toggleFavorite(channelId: String, currentFavorite: Boolean) {
        if (currentFavorite) {
            channelDao.removeFavorite(channelId)
        } else {
            channelDao.addFavorite(FavoriteEntity(channelId = channelId))
        }
    }

    suspend fun recordWatchHistory(channelId: String) {
        channelDao.recordWatchHistory(WatchHistoryEntity(channelId = channelId))
    }

    suspend fun clearWatchHistory() {
        channelDao.clearWatchHistory()
    }

    suspend fun clearFavorites() {
        channelDao.clearFavorites()
    }

    fun getChannelById(id: String, channels: List<Channel>): Channel? {
        return channels.find { it.id == id } ?: dynamicChannelsState.value.find { it.id == id }
    }
}
