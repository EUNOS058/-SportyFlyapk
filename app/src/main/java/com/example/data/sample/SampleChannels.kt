package com.example.data.sample

import com.example.data.model.Channel

/**
 * Sample channel repository data for SportyFly.
 * Features official open-source IPTV streams for Bangladesh & India channels.
 */
object SampleChannels {

    val M3U_BD_URL = "https://iptv-org.github.io/iptv/countries/bd.m3u"
    val M3U_IN_URL = "https://iptv-org.github.io/iptv/countries/in.m3u"

    val CATEGORIES = listOf(
        "All",
        "Bangla",
        "Sports",
        "Live TV",
        "News",
        "Movies",
        "Kids",
        "Entertainment",
        "Music"
    )

    // Public open-source HLS streams for fallback & verified playback
    const val SAMPLE_HLS_BD_1 = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    const val SAMPLE_HLS_IN_1 = "https://cph-p2p-msl.akamaized.net/hls/live/2000341/test/master.m3u8"
    const val SAMPLE_HLS_GLOBAL = "https://playertest.longtailvideo.com/adaptive/oceans/oceans.m3u8"

    val DEFAULT_CHANNELS = listOf(
        // Bangladesh Channels
        Channel(
            id = "bd_001",
            name = "Somoy TV Live (Somoy News BD)",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/SomoyTV.bd.png",
            streamUrl = "https://d35j504z0x2vu2.cloudfront.net/v1/manifest/08781909772a0f3ff2a7eef37a2886f4a8cbbece/somoytv-news/f3c9cb54-a3f2-4bd5-b220-43751ca0eb16/0.m3u8",
            category = "Bangla",
            country = "Bangladesh",
            language = "Bangla",
            isLive = true,
            description = "Leading 24/7 Bangla news and current affairs television channel in Bangladesh.",
            posterUrl = "https://picsum.photos/seed/somoytv/800/450"
        ),
        Channel(
            id = "bd_002",
            name = "Jamuna Television BD",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/JamunaTV.bd.png",
            streamUrl = "https://live-jamuna.streampacer.net/jamunatv/live/chunks.m3u8",
            category = "Bangla",
            country = "Bangladesh",
            language = "Bangla",
            isLive = true,
            description = "Top Bangladeshi news & live TV network broadcasting 24/7 sports, news and entertainment.",
            posterUrl = "https://picsum.photos/seed/jamuna/800/450"
        ),
        Channel(
            id = "bd_003",
            name = "BTV World (Bangladesh Television)",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/BTVWorld.bd.png",
            streamUrl = "https://btvlive.btrc.gov.bd/hls/btvworld.m3u8",
            category = "Bangla",
            country = "Bangladesh",
            language = "Bangla",
            isLive = true,
            description = "Official state-owned public broadcaster of Bangladesh offering national sports, cultural programs, and news.",
            posterUrl = "https://picsum.photos/seed/btvworld/800/450"
        ),
        Channel(
            id = "bd_004",
            name = "Independent Television BD",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/IndependentTelevision.bd.png",
            streamUrl = "https://live.itvbd.com/itv/live/playlist.m3u8",
            category = "Bangla",
            country = "Bangladesh",
            language = "Bangla",
            isLive = true,
            description = "24-hour news channel in Bangladesh providing live sports coverage, politics, business, and tech news.",
            posterUrl = "https://picsum.photos/seed/itvbd/800/450"
        ),
        Channel(
            id = "bd_005",
            name = "Channel i Bangladesh",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/Channeli.bd.png",
            streamUrl = "https://channeli-live.streampacer.net/channeli/live/chunks.m3u8",
            category = "Bangla",
            country = "Bangladesh",
            language = "Bangla",
            isLive = true,
            description = "Popular Bangladeshi satellite television channel offering dramas, music, movies, and sports updates.",
            posterUrl = "https://picsum.photos/seed/channeli/800/450"
        ),

        // India Channels
        Channel(
            id = "in_001",
            name = "DD Sports HD (India)",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/DDSports.in.png",
            streamUrl = "https://ddsports.akamaized.net/hls/live/2032082/ddsports/master.m3u8",
            category = "Sports",
            country = "India",
            language = "Hindi / English",
            isLive = true,
            description = "Official Indian public service sports television channel covering national cricket, athletics, hockey, and tournaments.",
            posterUrl = "https://picsum.photos/seed/ddsports/800/450"
        ),
        Channel(
            id = "in_002",
            name = "DD National HD",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/DDNational.in.png",
            streamUrl = "https://ddnational.akamaized.net/hls/live/2032080/ddnational/master.m3u8",
            category = "Live TV",
            country = "India",
            language = "Hindi / English",
            isLive = true,
            description = "India's flagship general entertainment & sports public broadcasting channel.",
            posterUrl = "https://picsum.photos/seed/ddnational/800/450"
        ),
        Channel(
            id = "in_003",
            name = "DD News Live",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/DDNews.in.png",
            streamUrl = "https://ddnews.akamaized.net/hls/live/2032081/ddnews/master.m3u8",
            category = "News",
            country = "India",
            language = "Hindi",
            isLive = true,
            description = "24-hour Indian news channel owned by Doordarshan providing live sports scorecards, world affairs, and weather.",
            posterUrl = "https://picsum.photos/seed/ddnews/800/450"
        ),
        Channel(
            id = "in_004",
            name = "India Today Live TV",
            logoUrl = "https://raw.githubusercontent.com/iptv-org/iptv/master/logos/IndiaToday.in.png",
            streamUrl = "https://indiatodaylive.akamaized.net/hls/live/2014320/indiatoday/master.m3u8",
            category = "News",
            country = "India",
            language = "English",
            isLive = true,
            description = "24-hour English-language Indian news channel covering international sports, business, and politics.",
            posterUrl = "https://picsum.photos/seed/indiatoday/800/450"
        ),

        // Global / Sports Channels
        Channel(
            id = "sports_001",
            name = "SportyFly Premier Live HD",
            logoUrl = "https://picsum.photos/seed/sportyfly_p1/200/200",
            streamUrl = SAMPLE_HLS_BD_1,
            category = "Sports",
            country = "Global",
            language = "English",
            isLive = true,
            description = "High definition live sports coverage, football tournaments, cricket highlights, and motorsports on SportyFly.",
            posterUrl = "https://picsum.photos/seed/sportyfly_p1_banner/800/450"
        ),
        Channel(
            id = "sports_002",
            name = "SportyFly Arena World",
            logoUrl = "https://picsum.photos/seed/sportyfly_a2/200/200",
            streamUrl = SAMPLE_HLS_IN_1,
            category = "Sports",
            country = "Global",
            language = "English",
            isLive = true,
            description = "24/7 World sports arena featuring live combat sports, tennis, badminton, and aquatic championships.",
            posterUrl = "https://picsum.photos/seed/sportyfly_a2_banner/800/450"
        )
    )
}
