package eu.kanade.tachiyomi.animeextension.fr.adkami

import android.app.Application
import android.content.SharedPreferences
import android.util.Log
import androidx.preference.CheckBoxPreference
import androidx.preference.ListPreference
import androidx.preference.PreferenceScreen
import eu.kanade.tachiyomi.animesource.ConfigurableAnimeSource
import eu.kanade.tachiyomi.animesource.model.AnimeFilterList
import eu.kanade.tachiyomi.animesource.model.SAnime
import eu.kanade.tachiyomi.animesource.model.SEpisode
import eu.kanade.tachiyomi.animesource.model.Video
import eu.kanade.tachiyomi.animesource.online.ParsedAnimeHttpSource
import eu.kanade.tachiyomi.lib.doodextractor.DoodExtractor
import eu.kanade.tachiyomi.lib.sendvidextractor.SendvidExtractor
import eu.kanade.tachiyomi.lib.sibnetextractor.SibnetExtractor
import eu.kanade.tachiyomi.lib.streamtapeextractor.StreamTapeExtractor
import eu.kanade.tachiyomi.lib.vidmolyextractor.VidMolyExtractor
import eu.kanade.tachiyomi.lib.vkextractor.VkExtractor
import eu.kanade.tachiyomi.lib.voeextractor.VoeExtractor
import eu.kanade.tachiyomi.network.GET
import eu.kanade.tachiyomi.util.asJsoup
import okhttp3.Headers
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import okhttp3.Response
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

class Adkami : ParsedAnimeHttpSource(), ConfigurableAnimeSource {

    override val name = "Adkami"
    override val baseUrl = "https://hentai.adkami.com"
    override val lang = "fr"
    override val supportsLatest = true

    override fun headersBuilder(): Headers.Builder = Headers.Builder()
        .add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
        .add("Referer", baseUrl)

    private val preferences: SharedPreferences by lazy {
        Injekt.get<Application>().getSharedPreferences("source_$id", 0x0000)
    }

    companion object {
        private const val TAG = "Adkami"
        const val PREFIX_SEARCH = "id:"
        private const val IMAGE_CDN = "https://image.adkami.com"

        private const val PREF_THUMBNAIL_TYPE = "thumbnail_type"
        private const val DEFAULT_THUMBNAIL_TYPE = "banner"

        private val THUMBNAIL_ENTRIES = arrayOf(
            "Banner (grande image)",
            "Cover (petite image)",
        )
        private val THUMBNAIL_VALUES = arrayOf(
            "banner",
            "cover",
        )

        private const val PREF_SHOW_BANNER_DESC = "show_banner_in_description"
        private const val DEFAULT_SHOW_BANNER_DESC = false

        private const val PREF_PREFERRED_PLAYER = "preferred_player"
        private const val DEFAULT_PREFERRED_PLAYER = "vidmoly"

        private val PLAYER_ENTRIES = arrayOf(
            "Vidmoly",
            "Voe",
            "StreamTape",
            "Dood",
            "Sibnet",
            "VK",
            "Sendvid",
        )
        private val PLAYER_VALUES = arrayOf(
            "vidmoly",
            "voe",
            "streamtape",
            "dood",
            "sibnet",
            "vk",
            "sendvid",
        )
    }

    // ============================== Settings ===============================

    override fun setupPreferenceScreen(screen: PreferenceScreen) {
        ListPreference(screen.context).apply {
            key = PREF_THUMBNAIL_TYPE
            title = "Type de miniature"
            entries = THUMBNAIL_ENTRIES
            entryValues = THUMBNAIL_VALUES
            setDefaultValue(DEFAULT_THUMBNAIL_TYPE)
            summary = "Choisissez le type d'image à afficher pour les miniatures.\n\nActuel: %s"
        }.also { screen.addPreference(it) }

        CheckBoxPreference(screen.context).apply {
            key = PREF_SHOW_BANNER_DESC
            title = "Afficher le banner dans la description"
            summary = "Ajoute l'image banner en bas de la description de l'anime."
            setDefaultValue(DEFAULT_SHOW_BANNER_DESC)
        }.also { screen.addPreference(it) }

        ListPreference(screen.context).apply {
            key = PREF_PREFERRED_PLAYER
            title = "Lecteur préféré"
            entries = PLAYER_ENTRIES
            entryValues = PLAYER_VALUES
            setDefaultValue(DEFAULT_PREFERRED_PLAYER)
            summary = "Le lecteur sélectionné sera affiché en premier.\n\nActuel: %s"
        }.also { screen.addPreference(it) }
    }

    private fun buildThumbnailUrl(id: String?): String? {
        if (id == null) return null
        val thumbnailType = preferences.getString(PREF_THUMBNAIL_TYPE, DEFAULT_THUMBNAIL_TYPE)!!
        return when (thumbnailType) {
            "cover" -> "$IMAGE_CDN/cover/250/$id.jpg"
            else -> "$IMAGE_CDN/$id.jpg"
        }
    }

    // ============================== Popular ===============================

    override fun popularAnimeRequest(page: Int): Request {
        // t=4 = Hentai only, order=3 = popularity
        val url = "$baseUrl/video?t=4&order=3&page=$page"
        Log.d(TAG, "popularAnimeRequest: $url")
        return GET(url, headers)
    }

    override fun popularAnimeSelector(): String = "div.video-item-list"

    override fun popularAnimeFromElement(element: Element): SAnime = SAnime.create().apply {
        // Get the hentai link
        val link = element.selectFirst("a[href*='/hentai/']")

        val url = link?.attr("href") ?: ""

        if (url.isEmpty()) {
            setUrlWithoutDomain("/invalid")
            title = ""
            thumbnail_url = null
            return@apply
        }

        setUrlWithoutDomain(url)

        // Get the title
        title = element.selectFirst("span.title")?.text()?.trim() ?: ""

        // Extract ID from URL (last non-empty part)
        val urlParts = url.split("/").filter { it.isNotEmpty() }
        val id = urlParts.lastOrNull()

        // Build thumbnail URL based on user preference
        thumbnail_url = buildThumbnailUrl(id)

        Log.d(TAG, "popularAnimeFromElement: title=$title, url=$url, id=$id, thumbnail=$thumbnail_url")
    }

    override fun popularAnimeNextPageSelector(): String = "div.pagination a:not(.actuel):has(button)"

    // =============================== Latest ===============================

    override fun latestUpdatesRequest(page: Int): Request {
        // t=4 = Hentai only, order=0 = alphabetique
        val url = "$baseUrl/video?t=4&order=0&page=$page"
        Log.d(TAG, "latestUpdatesRequest: $url")
        return GET(url, headers)
    }

    override fun latestUpdatesSelector(): String = popularAnimeSelector()

    override fun latestUpdatesFromElement(element: Element): SAnime = popularAnimeFromElement(element)

    override fun latestUpdatesNextPageSelector(): String = popularAnimeNextPageSelector()

    // =============================== Search ===============================

    override fun searchAnimeRequest(page: Int, query: String, filters: AnimeFilterList): Request {
        Log.d(TAG, "searchAnimeRequest: query=$query, page=$page")

        // Handle direct ID search from deep links
        if (query.startsWith(PREFIX_SEARCH)) {
            val id = query.removePrefix(PREFIX_SEARCH)
            val directUrl = "$baseUrl/hentai/$id"
            Log.d(TAG, "searchAnimeRequest: Direct ID search - $directUrl")
            return GET(directUrl, headers)
        }

        val url = "$baseUrl/video".toHttpUrl().newBuilder()

        // Initialize parameters - t=4 forces Hentai only
        url.addQueryParameter("search", query)
        url.addQueryParameter("t", "4") // Force Hentai type
        url.addQueryParameter("order", "0")

        filters.forEach { filter ->
            when (filter) {
                is AdkamiFilters.GenreFilter -> {
                    filter.state.filter { it.state }.forEach {
                        url.addQueryParameter("genres[]", it.id)
                    }
                }
                is AdkamiFilters.RatingFilter -> {
                    if (filter.state > 0) {
                        url.addQueryParameter("n", filter.state.toString())
                    }
                }
                is AdkamiFilters.StatusFilter -> {
                    if (filter.state > 0) {
                        url.addQueryParameter("s", filter.state.toString())
                    }
                }
                is AdkamiFilters.OrderFilter -> {
                    url.setQueryParameter("order", filter.state.toString())
                }
                is AdkamiFilters.EpisodeCountFilter -> {
                    if (filter.state > 0) {
                        url.addQueryParameter("e", filter.state.toString())
                    }
                }
                is AdkamiFilters.QualityFilter -> {
                    if (filter.state > 0) {
                        url.addQueryParameter("q", filter.state.toString())
                    }
                }
                else -> {}
            }
        }

        // Add page parameter at the end
        url.addQueryParameter("page", page.toString())

        val finalUrl = url.build().toString()
        Log.d(TAG, "searchAnimeRequest: Final URL - $finalUrl")
        return GET(finalUrl, headers)
    }

    override fun searchAnimeSelector(): String = popularAnimeSelector()

    override fun searchAnimeFromElement(element: Element): SAnime = popularAnimeFromElement(element)

    override fun searchAnimeNextPageSelector(): String = popularAnimeNextPageSelector()

    // ============================ Anime Details ============================

    override fun animeDetailsParse(document: Document): SAnime = SAnime.create().apply {
        Log.d(TAG, "animeDetailsParse: URL - ${document.location()}")

        title = document.selectFirst("h1")?.text()?.trim() ?: ""

        genre = document.select("a[href*='genres[]=']").joinToString { it.text() }

        // Extract ID from current URL for images
        // URL format: https://hentai.adkami.com/hentai/ID
        val urlParts = document.location().split("/").filter { it.isNotEmpty() }
        val hentaiIndex = urlParts.indexOf("hentai")
        val id = if (hentaiIndex >= 0 && hentaiIndex + 1 < urlParts.size) {
            urlParts[hentaiIndex + 1]
        } else {
            null
        }

        // Build description with optional banner
        val descText = document.select("p").firstOrNull { it.text().length > 50 }?.text() ?: ""
        val showBanner = preferences.getBoolean(PREF_SHOW_BANNER_DESC, DEFAULT_SHOW_BANNER_DESC)
        description = if (showBanner && id != null) {
            val bannerUrl = "$IMAGE_CDN/$id.jpg"
            "$descText\n\n![Banner]($bannerUrl)"
        } else {
            descText
        }

        // Build thumbnail URL based on user preference
        thumbnail_url = buildThumbnailUrl(id)

        status = SAnime.UNKNOWN

        Log.d(TAG, "animeDetailsParse: title=$title, id=$id, genres=$genre, thumbnail=$thumbnail_url")
    }

    // ============================== Episodes ===============================

    override fun episodeListSelector(): String = "ul li"

    override fun episodeFromElement(element: Element): SEpisode = throw UnsupportedOperationException("Not used")

    override fun episodeListParse(response: Response): List<SEpisode> {
        val document = response.asJsoup()
        val episodes = mutableListOf<SEpisode>()

        Log.d(TAG, "episodeListParse: URL - ${response.request.url}")

        var currentSeason = 1

        // Parse all list items, tracking current season
        document.select("ul li").forEach { li ->
            // Check if this is a season marker
            if (li.hasClass("saison")) {
                // Extract season number from text like "saison 1", "saison 2"
                val seasonText = li.text().lowercase()
                val seasonMatch = Regex("""saison\s*(\d+)""").find(seasonText)
                currentSeason = seasonMatch?.groupValues?.get(1)?.toIntOrNull() ?: currentSeason
                Log.d(TAG, "episodeListParse: Found season marker - Saison $currentSeason")
            } else {
                // Check if this li contains an episode link
                val link = li.selectFirst("a[href*='/hentai/']")
                if (link != null) {
                    val href = link.attr("href")
                    // Filter out non-episode links:
                    // - /hentai/{id} (anime page itself)
                    // - /hentai/{id}/info (info page)
                    // Valid episode URLs have format: /hentai/{id}/{episode}/{...}
                    // We need at least 3 segments after "hentai": id, episode, and more
                    val urlParts = href.split("/").filter { it.isNotEmpty() }
                    val hentaiIndex = urlParts.indexOf("hentai")
                    // Valid: hentai/5340/1/1/2/1 -> at least 4 parts after hentai index
                    val isValidEpisodeUrl = hentaiIndex >= 0 &&
                        urlParts.size > hentaiIndex + 3 &&
                        !href.endsWith("/info")
                    if (isValidEpisodeUrl) {
                        try {
                            val episode = parseEpisode(link, currentSeason)
                            episodes.add(episode)
                        } catch (e: Exception) {
                            Log.e(TAG, "episodeListParse: Error parsing episode", e)
                        }
                    }
                }
            }
        }

        Log.d(TAG, "episodeListParse: Found ${episodes.size} episodes")

        // Sort by season (desc), then by episode number (desc)
        // so that the latest episode is first in the list
        val finalEpisodes = episodes.sortedWith(
            compareByDescending<SEpisode> { ep ->
                // Extract season from name "S1 - ..."
                Regex("""S(\d+)""").find(ep.name)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            }.thenByDescending { it.episode_number },
        )

        Log.d(TAG, "episodeListParse: Final count - ${finalEpisodes.size} episodes")

        // Log final episode list
        finalEpisodes.forEach { ep ->
            Log.d(TAG, "episodeListParse: Final - ${ep.name} -> ${ep.url}")
        }

        return finalEpisodes
    }

    private fun parseEpisode(link: Element, season: Int): SEpisode = SEpisode.create().apply {
        val episodeUrl = link.attr("href")
        setUrlWithoutDomain(episodeUrl)

        // Get the original episode text (e.g., "Episode 001 vostfr")
        val episodeText = link.text().trim()

        // Extract episode number from URL pattern: /hentai/ID/EPISODE/...
        // URL can be absolute (https://hentai.adkami.com/hentai/5340/1/...) or relative (/hentai/5340/1/...)
        val urlParts = episodeUrl.split("/").filter { it.isNotEmpty() }
        val hentaiIndex = urlParts.indexOf("hentai")
        // Episode number is 2 positions after "hentai" (hentai -> ID -> episode)
        val episodeNum = if (hentaiIndex >= 0 && hentaiIndex + 2 < urlParts.size) {
            urlParts[hentaiIndex + 2].toFloatOrNull() ?: 0f
        } else {
            0f
        }
        episode_number = episodeNum

        // Format: "S1 - Episode 001 vostfr"
        name = "S$season - $episodeText"
        date_upload = 0L

        Log.d(TAG, "parseEpisode: season=$season, ep=$episodeNum, name=$name, url=$episodeUrl")
    }

    // ============================== Videos =================================

    override fun videoListParse(response: Response): List<Video> {
        val document = response.asJsoup()
        val videos = mutableListOf<Video>()

        Log.d(TAG, "videoListParse: URL - ${response.request.url}")

        // Initialize extractors
        val vidmolyExtractor = VidMolyExtractor(client, headers)
        val voeExtractor = VoeExtractor(client, headers)
        val streamtapeExtractor = StreamTapeExtractor(client)
        val doodExtractor = DoodExtractor(client)
        val sibnetExtractor = SibnetExtractor(client)
        val vkExtractor = VkExtractor(client, headers)
        val sendvidExtractor = SendvidExtractor(client, headers)

        // Find video blocks with data-url and data-name
        val videoBlocks = document.select("div#video div.video-iframe.video-block[data-url][data-name]")
        Log.d(TAG, "videoListParse: Found ${videoBlocks.size} video blocks")

        videoBlocks.forEach { block ->
            val encodedUrl = block.attr("data-url")
            val playerName = block.attr("data-name").lowercase()
            val quality = block.parent()?.selectFirst("span.qualite")?.text() ?: ""

            Log.d(TAG, "videoListParse: Player=$playerName, Quality=$quality, EncodedURL=$encodedUrl")

            try {
                // Decode the URL (remove youtube prefix and decode base64)
                val realUrl = decodeVideoUrl(encodedUrl)
                if (realUrl.isNullOrBlank()) {
                    Log.w(TAG, "videoListParse: Failed to decode URL for $playerName")
                    return@forEach
                }

                Log.d(TAG, "videoListParse: Decoded URL for $playerName: $realUrl")

                val extractedVideos = when {
                    playerName.contains("vidmoly") -> {
                        vidmolyExtractor.videosFromUrl(realUrl, "$playerName: ")
                    }
                    playerName.contains("voe") -> {
                        voeExtractor.videosFromUrl(realUrl, "$playerName: ")
                    }
                    playerName.contains("streamtape") -> {
                        streamtapeExtractor.videosFromUrl(realUrl, "$playerName: ")
                    }
                    playerName.contains("dood") -> {
                        doodExtractor.videosFromUrl(realUrl, "$playerName: ")
                    }
                    playerName.contains("sibnet") -> {
                        sibnetExtractor.videosFromUrl(realUrl, "$playerName: ")
                    }
                    playerName.contains("vk") -> {
                        vkExtractor.videosFromUrl(realUrl, "$playerName: ")
                    }
                    playerName.contains("sendvid") -> {
                        sendvidExtractor.videosFromUrl(realUrl, "$playerName: ")
                    }
                    else -> {
                        // For unsupported players, create a direct video entry
                        Log.w(TAG, "videoListParse: No extractor for $playerName, trying direct URL")
                        listOf(Video(realUrl, "$playerName ($quality)", realUrl))
                    }
                }
                Log.d(TAG, "videoListParse: Extracted ${extractedVideos.size} videos from $playerName")
                videos.addAll(extractedVideos)
            } catch (e: Exception) {
                Log.e(TAG, "videoListParse: Failed to extract from $playerName", e)
            }
        }

        Log.d(TAG, "videoListParse: Total videos found - ${videos.size}")
        return sortVideosByPreference(videos)
    }

    private fun sortVideosByPreference(videos: List<Video>): List<Video> {
        val preferredPlayer = preferences.getString(PREF_PREFERRED_PLAYER, DEFAULT_PREFERRED_PLAYER)!!
        return videos.sortedByDescending { video ->
            video.quality.lowercase().contains(preferredPlayer)
        }
    }

    private fun decodeVideoUrl(encodedUrl: String): String? {
        // The URL format is: https://www.youtube.com/embed/ + base64 encoded and XOR encrypted URL
        val prefix = "https://www.youtube.com/embed/"
        if (!encodedUrl.startsWith(prefix)) {
            Log.w(TAG, "decodeVideoUrl: URL doesn't start with expected prefix")
            return null
        }

        val encoded = encodedUrl.removePrefix(prefix)
        Log.d(TAG, "decodeVideoUrl: Encoded part = $encoded")

        return try {
            // Base64 decode
            val decodedBytes = android.util.Base64.decode(encoded, android.util.Base64.DEFAULT)

            // XOR with 175 then subtract key character
            val key = "ETEfazefzeaZa13MnZEe"
            val result = StringBuilder()
            var keyIndex = 0

            for (byte in decodedBytes) {
                val xored = 175 xor byte.toInt().and(0xFF)
                val subtracted = xored - key[keyIndex].code
                result.append(subtracted.toChar())
                keyIndex = if (keyIndex > key.length - 2) 0 else keyIndex + 1
            }

            val decoded = result.toString()
            Log.d(TAG, "decodeVideoUrl: Decoded = $decoded")
            decoded
        } catch (e: Exception) {
            Log.e(TAG, "decodeVideoUrl: Decode failed", e)
            null
        }
    }

    override fun videoListSelector(): String = throw UnsupportedOperationException("Not used")

    override fun videoFromElement(element: Element): Video = throw UnsupportedOperationException("Not used")

    override fun videoUrlParse(document: Document): String = throw UnsupportedOperationException("Not used")

    // =============================== Filters ===============================

    override fun getFilterList(): AnimeFilterList = AdkamiFilters.getFilterList()
}
