package ink.blavingad.colis.geo

import ink.blavingad.colis.data.GeoCacheEntity
import ink.blavingad.colis.data.GeoDao
import ink.blavingad.colis.net.execJson
import ink.blavingad.colis.net.s
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonArray
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

/** Géocodage Nominatim (OSM) avec cache Room permanent et limite d'une requête par seconde. */
class Geocoder(private val http: OkHttpClient, private val dao: GeoDao) {
    private val mutex = Mutex()
    private var last = 0L

    suspend fun geocode(location: String): Pair<Double, Double>? {
        val key = location.lowercase().replace(Regex("\\s+"), " ").trim()
        if (key.length < 3 || key.all { it.isDigit() || it == ' ' }) return null
 dao.get(key)?.let { c -> return if (c.lat != null && c.lon != null) c.lat to c.lon else null }

        return mutex.withLock {
     val wait = 1100 - (System.currentTimeMillis() - last)
     if (wait > 0) delay(wait)
     last = System.currentTimeMillis()
     val req = Request.Builder()
         .url("https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&q=" + URLEncoder.encode(key, "UTF-8"))
         .header("User-Agent", "ParcelTracker/1.6 (contact: me@blavingad.ink)")
         .build()
     val res = runCatching { http.execJson(req) }.getOrNull() ?: return@withLock null // pas de cache si erreur réseau
            val first = (res as? JsonArray)?.firstOrNull()
     val lat = first.s("lat")?.toDoubleOrNull()
     val lon = first.s("lon")?.toDoubleOrNull()
     dao.put(GeoCacheEntity(key, lat, lon, System.currentTimeMillis()))
     if (lat != null && lon != null) lat to lon else null
        }
    }
}
