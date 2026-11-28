package local.sports

import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class SportsPlugin : BasePlugin() {
    override fun load() {
        registerMainAPI(SportsProvider())
    }
}
