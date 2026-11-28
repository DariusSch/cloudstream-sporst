package local.sports
import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin
@CloudstreamPlugin
class SportsPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(SportsProvider())
    }
}
