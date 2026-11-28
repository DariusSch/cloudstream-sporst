package local.sports

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*

class SportsProvider : MainAPI() {

    override var name = "Live Sports"
    override var mainUrl = "https://iptv-org.github.io"
    override var lang = "de"
    override val supportedTypes = setOf(TvType.Live)
    override val hasMainPage = true

    private val playlistUrl =
        "$mainUrl/iptv/categories/sports.m3u"

    private data class Channel(
        val title: String,
        val url: String,
        val logo: String?,
        val group: String
    )

    private var cachedChannels = emptyList<Channel>()
    private var lastUpdate = 0L

    override val mainPage = mainPageOf(
        "all" to "Alle Sportsender",
        "de" to "Deutschsprachige Sender",
        "international" to "Internationale Sender"
    )

    private suspend fun getChannels(): List<Channel> {

        val now = System.currentTimeMillis()

        if (
            cachedChannels.isNotEmpty() &&
            now - lastUpdate < 300000
        ) {
            return cachedChannels
        }

        val content = app.get(playlistUrl).text
        val channels = mutableListOf<Channel>()

        var title = ""
        var logo: String? = null
        var group = ""

        fun attribute(line: String, key: String): String? {
            return Regex(
                """${Regex.escape(key)}="([^"]*)""""
            ).find(line)?.groupValues?.get(1)
        }

        for (rawLine in content.lines()) {

            val line = rawLine.trim()

            if (line.startsWith("#EXTINF:")) {

                title = line.substringAfterLast(",").trim()

                logo = attribute(line, "tvg-logo")

                group = attribute(line, "group-title")
                    ?: "Sports"

            } else if (
                line.startsWith("https://") ||
                line.startsWith("http://")
            ) {

                if (title.isNotBlank()) {

                    channels.add(
                        Channel(
                            title,
                            line,
                            logo,
                            group
                        )
                    )
                }

                title = ""
                logo = null
                group = ""
            }
        }

        cachedChannels = channels.distinctBy { it.url }
        lastUpdate = now

        return cachedChannels
    }

    private fun Channel.toSearchResponse(): SearchResponse {

        return newLiveSearchResponse(
            title,
            url,
            TvType.Live,
            fix = false
        ) {
            posterUrl = logo
        }
    }

    private fun isGerman(channel: Channel): Boolean {

        val keywords = listOf(
            "Deutschland",
            "Germany",
            "German",
            "Deutsch",
            "Sport1",
            "ARD",
            "ZDF",
            "ORF",
            "ServusTV"
        )

        return keywords.any {
            channel.title.contains(it, true) ||
            channel.group.contains(it, true)
        }
    }

    override suspend fun getMainPage(
        page: Int,
        request: MainPageRequest
    ): HomePageResponse {

        val channels = getChannels()

        val filtered = when (request.data) {

            "de" -> channels.filter {
                isGerman(it)
            }

            "international" -> channels.filterNot {
                isGerman(it)
            }

            else -> channels
        }

        val pageSize = 50

        val results = filtered
            .drop((page - 1).coerceAtLeast(0) * pageSize)
            .take(pageSize)
            .map { it.toSearchResponse() }

        return newHomePageResponse(
            request.name,
            results,
            hasNext = page * pageSize < filtered.size
        )
    }

    override suspend fun search(
        query: String
    ): List<SearchResponse> {

        return getChannels()
            .filter {
                it.title.contains(query, true)
            }
            .map {
                it.toSearchResponse()
            }
    }

    override suspend fun load(
        url: String
    ): LoadResponse {

        val channel = getChannels().firstOrNull {
            it.url == url
        }

        return newLiveStreamLoadResponse(
            channel?.title ?: "Live Stream",
            url,
            url
        ) {
            posterUrl = channel?.logo
            plot = "Live-Sport und internationale Sportsender"
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {

        if (!data.startsWith("http")) {
            return false
        }

        callback(
            newExtractorLink(
                name,
                "Live Stream",
                data,
                if (data.contains(".m3u8", true)) {
                    ExtractorLinkType.M3U8
                } else {
                    ExtractorLinkType.VIDEO
                }
            )
        )

        return true
    }
}
