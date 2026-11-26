package fr.colis.tracker.tracking

import androidx.room.withTransaction
import fr.colis.tracker.data.*
import fr.colis.tracker.geo.Geocoder
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import java.security.MessageDigest

data class RefreshOutcome(val parcel: ParcelEntity, val newEvents: List<EventEntity>, val statusChanged: Boolean)

class TrackingRepository(
    private val db: ColisDatabase,
    private val settings: SettingsStore,
    private val http: OkHttpClient,
    private val geocoder: Geocoder,
) {
    private val dao = db.parcelDao()
    private val minInterval = 10 * 60_000L // cache : pas de nouvel appel API avant 10 min

    fun observeParcels(archived: Boolean) = dao.observe(archived)
    fun observeParcel(id: Long) = dao.observeParcel(id)
    fun observeEvents(id: Long) = dao.observeEvents(id)

    suspend fun add(number: String, carrierId: String, label: String?, postcode: String?, pickupCode: String?): Long {
 val n = CarrierDetector.normalize(number)
        dao.findByNumber(n)?.let { existing ->
            if (existing.archived) dao.update(existing.copy(archived = false, archivedAt = null))
     return existing.id
 }
        val id = dao.insert(
     ParcelEntity(
         trackingNumber = n, carrierId = carrierId,
         label = label?.trim()?.ifBlank { null }, postcode = postcode?.trim()?.ifBlank { null },
         pickupCode = pickupCode?.trim()?.ifBlank { null },
     )
 )
        runCatching { refresh(id, force = true) }
 return id
    }

    private suspend fun providersFor(c: Carrier): List<TrackingProvider> {
        val s = settings.current()
 return buildList {
     if (c.provider == ProviderKind.LA_POSTE && s.laPosteKey.isNotBlank()) add(LaPosteProvider(http, s.laPosteKey))
     if (c.provider == ProviderKind.DHL && s.dhlKey.isNotBlank()) add(DhlProvider(http, s.dhlKey))
     if (s.ship24Key.isNotBlank()) add(Ship24Provider(http, s.ship24Key)) // solution de secours universelle
        }
    }

    suspend fun refresh(id: Long, force: Boolean = false): RefreshOutcome? {
        val p = dao.get(id) ?: return null
 val now = System.currentTimeMillis()
        if (!force && p.lastCheckedAt != null && now - p.lastCheckedAt < minInterval) return null

 val carrier = Carriers.byId(p.carrierId) ?: Carriers.auto
        val providers = providersFor(carrier)
        if (providers.isEmpty()) {
     dao.update(p.copy(lastError = "Ajoute une clé API dans les réglages", lastCheckedAt = now)); return null
        }

        var result: TrackingResult? = null
        var lastError: Throwable? = null
        for (prov in providers) {
     try {
         result = prov.track(p.trackingNumber, carrier, p.postcode)
         if (result.events.isNotEmpty()) break
     } catch (e: CancellationException) { throw e } catch (e: Exception) { lastError = e }
        }
        val r = result ?: run {
     dao.update(p.copy(lastError = lastError?.message ?: "Erreur inconnue", lastCheckedAt = now)); return null
        }

        val known = dao.eventHashes(id).toSet()
        val raw = r.events.map { e ->
            EventEntity(
  parcelId = id, hash = hash(e), timestamp = e.timestamp, description = e.description.trim(),
         location = e.location?.trim()?.ifBlank { null },
  status = StatusHeuristics.refine(e.status, e.description), lat = e.lat, lon = e.lon,
     )
        }
        // Géocodage des lieux (mis en cache, au plus 12 nouveaux lieux par rafraîchissement)
        val coords = raw.filter { it.lat == null }.mapNotNull { it.location }.distinct().take(12)
     .associateWith { geocoder.geocode(it) }
        val events = raw.map { ev ->
     val c = ev.location?.let(coords::get)
            if (ev.lat == null && c != null) ev.copy(lat = c.first, lon = c.second) else ev
        }

        val latest = events.maxByOrNull { it.timestamp }
        val status = if (r.status != ParcelStatus.UNKNOWN) StatusHeuristics.refine(r.status, latest?.description.orEmpty())
       else latest?.status ?: ParcelStatus.UNKNOWN
 val done = status == ParcelStatus.DELIVERED || status == ParcelStatus.RETURNED
        val updated = p.copy(
     status = status,
            lastEventSummary = latest?.description ?: p.lastEventSummary,
     lastEventAt = latest?.timestamp ?: p.lastEventAt,
     etaAt = r.eta,
     deliveredAt = if (done) p.deliveredAt ?: latest?.timestamp ?: now else null,
     lastCheckedAt = now, lastError = null,
        )
        db.withTransaction {
     dao.upsertEvents(events)
     dao.update(updated)
        }
        val fresh = if (known.isEmpty()) emptyList() else events.filter { it.hash !in known }.sortedBy { it.timestamp }
 return RefreshOutcome(updated, fresh, p.status != status)
    }

    suspend fun refreshAll(force: Boolean): List<RefreshOutcome> =
        dao.active().filter { it.status != ParcelStatus.DELIVERED && it.status != ParcelStatus.RETURNED }
     .mapNotNull { runCatching { refresh(it.id, force) }.getOrNull() }

    suspend fun autoArchive(days: Int): Int {
        val now = System.currentTimeMillis()
        return dao.autoArchive(threshold = now - days * 86_400_000L, now = now)
    }

    suspend fun setArchived(id: Long, archived: Boolean) = dao.get(id)?.let {
 dao.update(it.copy(archived = archived, archivedAt = if (archived) System.currentTimeMillis() else null))
    }
    suspend fun delete(id: Long) = dao.delete(id)
    suspend fun rename(id: Long, label: String) = dao.get(id)?.let { dao.update(it.copy(label = label.ifBlank { null })) }
    suspend fun setCarrier(id: Long, carrierId: String) = dao.get(id)?.let {
        dao.update(it.copy(carrierId = carrierId, lastError = null)); runCatching { refresh(id, force = true) }
    }
    suspend fun setNotifications(id: Long, on: Boolean) = dao.get(id)?.let { dao.update(it.copy(notificationsEnabled = on)) }
    suspend fun updatePickup(id: Long, code: String?, point: String?, deadline: Long?, barcode: String?, format: String?) =
        dao.get(id)?.let {
     dao.update(it.copy(
  pickupCode = code?.ifBlank { null }, pickupPointName = point?.ifBlank { null },
  pickupDeadline = deadline, pickupBarcode = barcode?.ifBlank { null }, pickupBarcodeFormat = format,
     ))
 }

    private fun hash(e: TrackingEvent): String {
 val d = MessageDigest.getInstance("SHA-1").digest("${e.timestamp}|${e.description}|${e.location}".toByteArray())
 return d.take(8).joinToString("") { "%02x".format(it) }
    }
}
