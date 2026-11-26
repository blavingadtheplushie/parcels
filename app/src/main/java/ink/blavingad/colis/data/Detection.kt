package ink.blavingad.colis.data

import java.net.URI
import java.net.URLDecoder

data class Candidate(val carrier: Carrier, val score: Int)
data class ParsedInput(val number: String, val candidates: List<Candidate>, val pickupCode: String? = null)

object CarrierDetector {
    private val S10 = Regex("^[A-Z]{2}\\d{9}[A-Z]{2}$")

    fun normalize(raw: String) = raw.uppercase().filter { it.isLetterOrDigit() }

    /** Candidats triés par score décroissant (0–100). */
    fun detect(raw: String): List<Candidate> {
 val n = normalize(raw)
        if (n.length < 8 || n.none(Char::isDigit)) return emptyList()
        val scores = mutableMapOf<String, Int>()

 if (S10.matches(n)) {
     val valid = Checksums.s10(n)
     val country = n.takeLast(2)
     Carriers.all.filter { it.upuCountry == country }.forEach { c ->
         val base = if (c.upuPrefixes?.contains(n[0]) == true) 100 else 70
         scores[c.id] = if (valid) base else base - 35
            }
     if (scores.isEmpty()) scores[Carriers.auto.id] = 60 // poste étrangère non listée
 }

        Carriers.all.forEach { c ->
     if (c.patterns.any { it.matches(n) }) {
         val ok = c.checksum?.invoke(n) ?: true
         val s = if (ok) c.weight else c.weight / 3
         scores[c.id] = maxOf(scores[c.id] ?: 0, s)
     }
 }
        return scores.mapNotNull { (id, s) -> Carriers.byId(id)?.let { Candidate(it, s) } }
     .sortedByDescending { it.score }
    }
}

/** Extrait les numéros de suivi (et un éventuel code de retrait) d'un lien, d'un SMS ou d'un e-mail partagé. */
object TrackingInputParser {
    private val URL = Regex("https?://\\S+")
    private val KEYS = setOf(
        "code", "codes", "tracknum", "tracknums", "trknbr", "tracking-id", "trackingnumber", "tracking_number",
        "parcelnumber", "match", "nums", "numeroexpedition", "listenumeroslt", "shipmentnumber", "piececode",
        "numcolis", "number", "valeur", "mailnolist", "tlabels", "id", "colis"
    )
    private val PICKUP = Regex(
        "(?i)\\b(code\\s+(de\\s+)?(retrait|r[ée]cup[ée]ration|d[ée]verrouillage|d'ouverture)|code\\s+pin|pin|unlock code|pickup code)\\s*[:：]?\\s*([A-Z0-9]{4,10})\\b"
    )

    fun parse(text: String): List<ParsedInput> {
        val found = LinkedHashSet<String>()
        fun consider(s: String) {
     val n = CarrierDetector.normalize(s)
     if (n.length in 8..34 && CarrierDetector.detect(n).isNotEmpty()) found += n
        }

        URL.findAll(text).forEach { m ->
     val uri = runCatching { URI(m.value.trimEnd('.', ',', ')', '>', '"')) }.getOrNull() ?: return@forEach
     listOfNotNull(uri.rawQuery, uri.rawFragment).forEach { q ->
         q.split('&').forEach { kv ->
      val parts = kv.split('=', limit = 2)
      if (parts.size == 2 && parts[0].lowercase() in KEYS) {
          URLDecoder.decode(parts[1], "UTF-8").split(',', ';', ' ').forEach(::consider)
      }
         }
            }
     uri.path?.split('/')?.forEach(::consider)
        }

 val rest = URL.replace(text, " ")
        rest.lines().forEach { line ->
            // « 1Z 999 AA1 01 2345 6784 » → numéro reconstitué
     if (line.trim().matches(Regex("[A-Za-z0-9 \\-]{8,48}"))) consider(line)
            line.split(Regex("[^A-Za-z0-9]+")).forEach(::consider)
        }

 val pickup = PICKUP.find(text)?.groupValues?.last()
        pickup?.let { found.remove(it) }
        return found.map { ParsedInput(it, CarrierDetector.detect(it), pickup) }
     .sortedByDescending { it.candidates.firstOrNull()?.score ?: 0 }
    }
}
