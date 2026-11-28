package local.sports
import com.lagradost.cloudstream3.*
class SportsProvider : MainAPI() {
    override var name = "Live Sports"
    override var mainUrl = "https://example.org"
    override var lang = "de"
    override val supportedTypes = setOf(TvType.Live)
    override val hasMainPage = false
    override suspend fun search(query: String): List<SearchResponse> = emptyList()
    override suspend fun load(url: String): LoadResponse? = null
}
