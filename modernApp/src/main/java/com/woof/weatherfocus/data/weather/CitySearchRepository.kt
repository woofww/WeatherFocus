package com.woof.weatherfocus.data.weather

import com.woof.weatherfocus.core.model.CitySearchResult
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

/** Provider-independent city search, used only on explicit user input. */
interface CitySearchRepository {
    suspend fun search(query: String): List<CitySearchResult>
}

/** Minimum query length before a search is issued (avoids noisy lookups). */
const val CITY_SEARCH_MIN_QUERY_LENGTH = 2

/** Maximum results returned per lookup. */
const val CITY_SEARCH_MAX_RESULTS = 10

fun isValidCityQuery(query: String): Boolean =
    query.trim().length >= CITY_SEARCH_MIN_QUERY_LENGTH

/** Raw GeoAPI item, provider-specific but pure (JVM-testable mapping). */
internal data class CitySearchRaw(
    val id: String?,
    val name: String?,
    val lat: String?,
    val lon: String?,
    val admin2: String?,
    val admin1: String?,
    val country: String?,
)

internal fun CitySearchRaw.toCitySearchResultOrNull(): CitySearchResult? {
    val id = id?.takeIf { it.isNotBlank() } ?: return null
    val name = name?.takeIf { it.isNotBlank() } ?: return null
    val latitude = lat?.toDoubleOrNull() ?: return null
    val longitude = lon?.toDoubleOrNull() ?: return null
    return CitySearchResult(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        admin2 = admin2?.takeIf { it.isNotBlank() },
        admin1 = admin1?.takeIf { it.isNotBlank() },
        country = country.orEmpty(),
    )
}

internal fun JSONObject.toCitySearchRaw(): CitySearchRaw = CitySearchRaw(
    id = optString("id"),
    name = optString("name"),
    lat = optString("lat"),
    lon = optString("lon"),
    admin2 = optString("adm2"),
    admin1 = optString("adm1"),
    country = optString("country"),
)

class QWeatherCitySearchRepository(
    apiHost: String,
    private val apiKey: String,
    private val languageProvider: suspend () -> String = ::defaultCitySearchLanguage,
    private val cacheTtlMs: Long = 60_000,
) : CitySearchRepository {
    private val baseUrl = "https://${apiHost.trim().removePrefix("https://").trimEnd('/')}"
    private val cache = ConcurrentHashMap<String, CacheEntry>()

    override suspend fun search(query: String): List<CitySearchResult> {
        val trimmed = query.trim()
        if (!isValidCityQuery(trimmed)) return emptyList()
        val language = languageProvider()
        val cacheKey = "$language|$trimmed"
        cache[cacheKey]?.let { entry ->
            if (System.currentTimeMillis() - entry.timestamp < cacheTtlMs) return entry.results
        }
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val path = "/geo/v2/city/lookup?location=$encoded&lang=$language&number=$CITY_SEARCH_MAX_RESULTS"
        val results = runCatching { qweatherGetJson(baseUrl, apiKey, path) }
            .mapCatching { json -> parseLookup(json) }
            .getOrDefault(emptyList())
        cache[cacheKey] = CacheEntry(results, System.currentTimeMillis())
        return results
    }

    private fun parseLookup(json: JSONObject): List<CitySearchResult> {
        if (json.optString("code") != "200") return emptyList()
        val array = json.optJSONArray("location") ?: return emptyList()
        return buildList {
            for (index in 0 until minOf(array.length(), CITY_SEARCH_MAX_RESULTS)) {
                val item = array.optJSONObject(index) ?: continue
                item.toCitySearchRaw().toCitySearchResultOrNull()?.let(::add)
            }
        }
    }

    private data class CacheEntry(val results: List<CitySearchResult>, val timestamp: Long)

    private companion object {
        fun defaultCitySearchLanguage(): String =
            if (Locale.getDefault().language == Locale.CHINESE.language) "zh-hans" else "en"
    }
}
