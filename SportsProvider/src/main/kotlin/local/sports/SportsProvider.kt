package local.sports

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*

class SportsProvider : MainAPI() {

    override var name = "Live Sports"
    override var mainUrl = "https://test-streams.mux.dev"
    override var lang = "de"
    override val supportedTypes = setOf(TvType.Live)
    override val hasMainPage = true

    private val testUrl = "$mainUrl/x36xhzz/x36xhzz.m3u8"

    override val mainPage = mainPageOf(
        "test" to "Teststreams"
    )

    private fun testEvent(): SearchResponse {
        return newLiveSearchResponse(
            "HLS Wiedergabetest",
            testUrl,
            TvType.Live
        )
    }

    override suspend fun getMainPage(
        page: Int,
        request: MainPageRequest
    ): HomePageResponse {
        return newHomePageResponse(
            request.name,
            listOf(testEvent()),
            hasNext = false
        )
    }

    override suspend fun search(
        query: String
    ): List<SearchResponse> {
        return if (
            "HLS Wiedergabetest".contains(query, ignoreCase = true)
        ) {
            listOf(testEvent())
        } else {
            emptyList()
        }
    }

    override suspend fun load(url: String): LoadResponse {
        return newLiveStreamLoadResponse(
            "HLS Wiedergabetest",
            url,
            testUrl
        ) {
            plot = "Oeffentlicher Teststream zur Pruefung der Wiedergabe."
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {

        callback(
            newExtractorLink(
                "Live Sports",
                "HLS Teststream",
                testUrl,
                ExtractorLinkType.M3U8
            )
        )

        return true
    }
}
