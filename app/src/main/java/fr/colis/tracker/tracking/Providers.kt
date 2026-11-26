package fr.colis.tracker.tracking

import fr.colis.tracker.data.Carrier
import fr.colis.tracker.data.ParcelStatus
import fr.colis.tracker.data.ParcelStatus.*
import fr.colis.tracker.net.*
import kotlinx.serialization.json.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder

data class TrackingEvent(
    val timestamp: Long, val description: String, val location: String?,
    val status: ParcelStatus, val lat: Double? = null, val lon: Double? = null,
)
data class TrackingResult(val status: ParcelStatus, val events: List<TrackingEvent>, val eta: Long? = null)
class TrackingException(msg: String) : Exception(msg)

interface TrackingProvider {
    val name: String
    suspend fun track(number: String, carrier: Carrier, postcode: String?): TrackingResult
}

/** Affine un statut générique à partir du libellé (FR/EN). Ne « promeut » jamais vers LIVRÉ. */
object StatusHeuristics {
    private val pickup = Regex("(?i)(point relais|relay point|disponible (en|au|dans)|available for (pick ?up|collection)|locker|consigne|pickup point|à retirer|attend (au|en) (bureau|guichet))")
    private val out = Regex("(?i)(en cours de livraison|out for delivery|mis en distribution|en livraison aujourd|with (the )?delivery courier)")
    fun refine(s: ParcelStatus, d: String): ParcelStatus = when {
        s !in setOf(UNKNOWN, IN_TRANSIT, INFO_RECEIVED) -> s
        pickup.containsMatchIn(d) -> AVAILABLE_FOR_PICKUP
        out.containsMatchIn(d) -> OUT_FOR_DELIVERY
        else -> s
    }
}

/** API Suivi v2 de La Poste (Colissimo, Chronopost, courrier suivi) — clé gratuite sur developer.laposte.fr */
class LaPosteProvider(private val http: OkHttpClient, private val key: String) : TrackingProvider {
    override val name = "La Poste"
    override suspend fun track(number: String, carrier: Carrier, postcode: String?): TrackingResult {
        val req = Request.Builder()
            .url("https://api.laposte.fr/suivi/v2/idships/$number?lang=fr_FR")
            .header("X-Okapi-Key", key).header("Accept", "application/json").build()
        val root = http.execJson(req)
        val sh = root.o("shipment") ?: throw TrackingException(root.s("returnMessage") ?: "Numéro inconnu chez La Poste")
        val events = sh.a("event").mapNotNull { e ->
            val t = parseTime(e.s("date")) ?: return@mapNotNull null
            val code = e.s("code").orEmpty()
            TrackingEvent(t, e.s("label") ?: code, e.s("site") ?: e.s("location"), map(code))
        }
        val status = events.maxByOrNull { it.timestamp }?.status ?: UNKNOWN
        return TrackingResult(status, events, parseTime(sh.s("estimDate")))
    }

    private fun map(c: String) = when {
        c.startsWith("DI") -> DELIVERED
        c.startsWith("AG") -> AVAILABLE_FOR_PICKUP
        c == "MD2" -> OUT_FOR_DELIVERY
        c.startsWith("DR") -> INFO_RECEIVED
        c.startsWith("RE") -> RETURNED
        c.startsWith("PB") || c.startsWith("ND") -> EXCEPTION
        else -> IN_TRANSIT
    }
}

/** API DHL Unified Shipment Tracking — clé gratuite sur developer.dhl.com */
class DhlProvider(private val http: OkHttpClient, private val key: String) : TrackingProvider {
    override val name = "DHL"
    override suspend fun track(number: String, carrier: Carrier, postcode: String?): TrackingResult {
        val pc = postcode?.let { "&recipientPostalCode=" + URLEncoder.encode(it, "UTF-8") }.orEmpty()
        val req = Request.Builder()
            .url("https://api-eu.dhl.com/track/shipments?trackingNumber=$number&language=fr$pc")
            .header("DHL-API-Key", key).header("Accept", "application/json").build()
        val s = http.execJson(req).a("shipments").firstOrNull() ?: throw TrackingException("Envoi introuvable chez DHL")
        val events = s.a("events").mapNotNull { e ->
            val t = parseTime(e.s("timestamp")) ?: return@mapNotNull null
            val addr = e.o("location").o("address")
            val loc = listOfNotNull(addr.s("addressLocality"), addr.s("countryCode")).joinToString(", ").ifBlank { null }
            val desc = e.s("description") ?: e.s("status").orEmpty()
            TrackingEvent(t, desc, loc, map(e.s("statusCode"), desc))
        }
        val st = s.o("status")
        return TrackingResult(map(st.s("statusCode"), st.s("description").orEmpty()), events, parseTime(s.s("estimatedTimeOfDelivery")))
    }

    private fun map(code: String?, d: String) = when (code) {
        "delivered" -> DELIVERED
        "pre-transit" -> INFO_RECEIVED
        "failure" -> EXCEPTION
        "transit" -> StatusHeuristics.refine(IN_TRANSIT, d)
        else -> UNKNOWN
    }
}

/** Ship24 : agrégateur de plus de 1 500 transporteurs (couvre la totalité de la liste). */
class Ship24Provider(private val http: OkHttpClient, private val key: String) : TrackingProvider {
    override val name = "Ship24"
    override suspend fun track(number: String, carrier: Carrier, postcode: String?): TrackingResult {
        val body = buildJsonObject {
            put("trackingNumber", number)
            postcode?.takeIf { it.isNotBlank() }?.let { put("destinationPostCode", it) }
        }
        val req = Request.Builder()
            .url("https://api.ship24.com/public/v1/trackers/track")
            .header("Authorization", "Bearer $key")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()
        val t = http.execJson(req).o("data").a("trackings").firstOrNull()
            ?: throw TrackingException("Aucune donnée de suivi pour l'instant")
        val events = t.a("events").mapNotNull { e ->
            val ts = parseTime(e.s("occurrenceDatetime") ?: e.s("datetime")) ?: return@mapNotNull null
            TrackingEvent(ts, e.s("status") ?: "—", e.s("location"), milestone(e.s("statusMilestone")))
        }
        val sh = t.o("shipment")
        return TrackingResult(milestone(sh.s("statusMilestone")), events, parseTime(sh.o("delivery").s("estimatedDeliveryDate")))
    }

    private fun milestone(m: String?) = when (m) {
        "info_received" -> INFO_RECEIVED
        "in_transit" -> IN_TRANSIT
        "out_for_delivery" -> OUT_FOR_DELIVERY
        "available_for_pickup" -> AVAILABLE_FOR_PICKUP
        "delivered" -> DELIVERED
        "failed_attempt", "exception" -> EXCEPTION
        else -> UNKNOWN
    }
}
