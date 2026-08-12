package com.example.data.util

import com.example.data.model.Channel
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object M3uParser {

    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .writeTimeout(4, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun fetchAndParseM3u(url: String, country: String, defaultLanguage: String): List<Channel> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/118.0.0.0 Mobile Safari/537.36")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val content = response.body?.string() ?: return@withContext emptyList()
                parseM3uContent(content, country, defaultLanguage)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun parseM3uContent(m3uContent: String, country: String, defaultLanguage: String): List<Channel> = withContext(Dispatchers.IO) {
        val channels = mutableListOf<Channel>()
        val lines = m3uContent.lines()

        var currentTvgName: String? = null
        var currentTvgLogo: String? = null
        var currentGroup: String? = null
        var currentDisplayName: String? = null

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            if (line.startsWith("#EXTINF:", ignoreCase = true)) {
                currentTvgName = extractAttribute(line, "tvg-name")
                currentTvgLogo = extractAttribute(line, "tvg-logo")
                currentGroup = extractAttribute(line, "group-title")

                val commaIndex = line.lastIndexOf(',')
                currentDisplayName = if (commaIndex != -1 && commaIndex < line.length - 1) {
                    line.substring(commaIndex + 1).trim()
                } else {
                    currentTvgName ?: "Live Channel"
                }
            } else if (line.startsWith("#EXTGRP:", ignoreCase = true)) {
                currentGroup = line.substringAfter(":").trim()
            } else if (!line.startsWith("#") && (line.startsWith("http://", ignoreCase = true) || line.startsWith("https://", ignoreCase = true))) {
                val streamUrl = line
                val channelName = currentDisplayName?.takeIf { it.isNotBlank() }
                    ?: currentTvgName?.takeIf { it.isNotBlank() }
                    ?: "Live Channel $country ${channels.size + 1}"

                val logo: String = currentTvgLogo?.takeIf { it.isNotBlank() }
                    ?: "https://picsum.photos/seed/${channelName.hashCode()}/200/200"

                val category = determineCategory(currentGroup, country)
                val safeName = channelName.lowercase().replace(Regex("[^a-z0-9]"), "_")
                val id = "${country.lowercase()}_${channels.size + 1}_$safeName"

                channels.add(
                    Channel(
                        id = id,
                        name = channelName,
                        logoUrl = logo,
                        streamUrl = streamUrl,
                        category = category,
                        country = country,
                        language = defaultLanguage,
                        isLive = true,
                        description = "Open-source IPTV stream ($country) • Category: $category",
                        posterUrl = logo
                    )
                )

                // Reset state
                currentTvgName = null
                currentTvgLogo = null
                currentGroup = null
                currentDisplayName = null
            }
        }
        channels
    }

    private fun extractAttribute(line: String, attrName: String): String? {
        val regex = Regex("""$attrName="([^"]*)"""", RegexOption.IGNORE_CASE)
        val match = regex.find(line)
        return match?.groupValues?.get(1)?.takeIf { it.isNotBlank() }
    }

    private fun determineCategory(groupTitle: String?, country: String): String {
        val group = groupTitle?.lowercase() ?: ""
        return when {
            group.contains("sport") -> "Sports"
            group.contains("news") -> "News"
            group.contains("movie") || group.contains("cinema") || group.contains("film") -> "Movies"
            group.contains("kid") || group.contains("child") || group.contains("cartoon") || group.contains("animation") -> "Kids"
            group.contains("music") || group.contains("song") -> "Music"
            group.contains("entertainment") || group.contains("series") -> "Entertainment"
            country.equals("Bangladesh", ignoreCase = true) -> "Bangla"
            else -> "Live TV"
        }
    }
}
