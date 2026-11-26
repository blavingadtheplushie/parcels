package fr.colis.tracker.data

enum class Region { FRANCE, INTERNATIONAL }
enum class ProviderKind { LA_POSTE, DHL, AGGREGATOR }

data class Carrier(
    val id: String,
    val name: String,
    val region: Region,
    val color: Long,
    val trackingUrl: String,
    val patterns: List<Regex> = emptyList(),
    val upuCountry: String? = null,     // suffixe pays des numéros postaux UPU S10 (ex. RR123456785FR)
    val upuPrefixes: String? = null,    // 1re lettre S10 typique de ce transporteur
    val provider: ProviderKind = ProviderKind.AGGREGATOR,
    val checksum: ((String) -> Boolean)? = null,
    val weight: Int = 50,        // confiance quand un motif correspond
    val needsPostcode: Boolean = false, // certains transporteurs exigent le code postal du destinataire
    val hasLockers: Boolean = false,
) {
    fun urlFor(n: String) = trackingUrl.replace("{n}", n)
}

private fun r(vararg p: String) = p.map { Regex("^$it$") }
private const val T17 = "https://t.17track.net/fr#nums={n}"

object Carriers {

    /** Les 20 transporteurs les plus utilisés en France */
    val france = listOf(
        Carrier("colissimo", "Colissimo", Region.FRANCE, 0xFFF2A900,
     "https://www.laposte.fr/outils/suivre-vos-envois?code={n}",
     r("[5-9][A-Z]\\d{11}"), "FR", "CV", ProviderKind.LA_POSTE, weight = 90, hasLockers = true),
        Carrier("chronopost", "Chronopost", Region.FRANCE, 0xFF1E4FA0,
     "https://www.chronopost.fr/tracking-no-cms/suivi-page?listeNumerosLT={n}",
     upuCountry = "FR", upuPrefixes = "EX", provider = ProviderKind.LA_POSTE, weight = 60, hasLockers = true),
        Carrier("laposte", "La Poste – Lettre suivie", Region.FRANCE, 0xFFFFCD00,
     "https://www.laposte.fr/outils/suivre-vos-envois?code={n}",
     r("[1-4][A-Z]\\d{11}"), "FR", "RLU", ProviderKind.LA_POSTE, weight = 80),
        Carrier("mondial_relay", "Mondial Relay", Region.FRANCE, 0xFF96154A,
     "https://www.mondialrelay.fr/suivi-de-colis/?numeroExpedition={n}",
     r("\\d{8}", "\\d{10}"), weight = 70, needsPostcode = true, hasLockers = true),
 Carrier("dpd_fr", "DPD France", Region.FRANCE, 0xFFDC0032,
     "https://trace.dpd.fr/fr/trace/{n}", r("\\d{14}", "\\d{14}[A-Z]"), weight = 75, hasLockers = true),
 Carrier("gls_fr", "GLS France", Region.FRANCE, 0xFF061AB1,
            "https://gls-group.com/FR/fr/suivi-colis?match={n}", r("\\d{11,12}", "[A-Z0-9]{8}"), weight = 50),
        Carrier("colis_prive", "Colis Privé", Region.FRANCE, 0xFFE30613,
     "https://www.colisprive.com/moncolis/pages/detailColis.aspx?numColis={n}", r("\\d{16}"), weight = 45),
 Carrier("relais_colis", "Relais Colis", Region.FRANCE, 0xFF00A0DF, T17,
     r("\\d{10}", "\\d{16}"), weight = 35, hasLockers = true),
        Carrier("amazon", "Amazon Logistics", Region.FRANCE, 0xFFFF9900,
     "https://track.amazon.fr/tracking/{n}", r("TB[ACM]\\d{12}"), weight = 95, hasLockers = true),
        Carrier("ups", "UPS", Region.FRANCE, 0xFF351C15,
     "https://www.ups.com/track?loc=fr_FR&tracknum={n}", r("1Z[0-9A-Z]{16}"),
     checksum = Checksums::ups, weight = 95, hasLockers = true),
        Carrier("dhl_express", "DHL Express", Region.FRANCE, 0xFFFFCC00,
     "https://www.dhl.com/fr-fr/home/suivi.html?tracking-id={n}", r("\\d{10}", "JD\\d{18}"),
     provider = ProviderKind.DHL, checksum = Checksums::dhl10, weight = 65),
 Carrier("fedex", "FedEx / TNT", Region.FRANCE, 0xFF4D148C,
            "https://www.fedex.com/fedextrack/?trknbr={n}", r("\\d{12}", "\\d{15}", "96\\d{20}", "GE\\d{9}WW"),
     checksum = Checksums::fedex12, weight = 55),
        Carrier("vinted_go", "Vinted Go", Region.FRANCE, 0xFF09B1BA, T17, weight = 30, hasLockers = true),
        Carrier("geodis", "Geodis", Region.FRANCE, 0xFF00205B, T17, weight = 20),
        Carrier("db_schenker", "DB Schenker", Region.FRANCE, 0xFFEC0016, T17, weight = 20),
        Carrier("ciblex", "Ciblex", Region.FRANCE, 0xFF0072BC, T17, weight = 20),
 Carrier("heppner", "Heppner", Region.FRANCE, 0xFF003B7A, T17, weight = 20),
        Carrier("paack", "Paack", Region.FRANCE, 0xFF2B2BFF, T17, weight = 20),
        Carrier("agediss", "Agediss", Region.FRANCE, 0xFF7AB800, T17, weight = 20),
        Carrier("dachser", "Dachser", Region.FRANCE, 0xFF004F9F, T17, weight = 20),
    )

    /** 20 grands réseaux internationaux (volume mondial + flux e-commerce vers la France) */
    val international = listOf(
        Carrier("usps", "USPS", Region.INTERNATIONAL, 0xFF333366,
     "https://tools.usps.com/go/TrackConfirmAction?tLabels={n}",
     r("9[1-5]\\d{20}", "9[1-5]\\d{24}", "420\\d{27,31}"), "US", weight = 70),
 Carrier("zto", "ZTO Express", Region.INTERNATIONAL, 0xFF1F5FBF, T17, r("7[0-9]\\d{10}", "75\\d{12,13}"), weight = 40),
 Carrier("jt", "J&T Express", Region.INTERNATIONAL, 0xFFD71920, T17, r("JT\\d{13}"), weight = 85),
        Carrier("sf", "SF Express", Region.INTERNATIONAL, 0xFF000000, T17, r("SF\\d{12,13}"), weight = 95),
        Carrier("yto", "YTO Express", Region.INTERNATIONAL, 0xFF4B2C82, T17, r("YT\\d{13}"), weight = 85),
        Carrier("yunda", "Yunda Express", Region.INTERNATIONAL, 0xFFFFB400, T17, r("(31|43|46)\\d{11}"), weight = 30),
 Carrier("sto", "STO Express", Region.INTERNATIONAL, 0xFFE60012, T17, r("77\\d{10,13}"), weight = 35),
 Carrier("china_post", "China Post / EMS", Region.INTERNATIONAL, 0xFF006B3F, T17,
     upuCountry = "CN", upuPrefixes = "LRUCE", weight = 80),
 Carrier("cainiao", "Cainiao (AliExpress)", Region.INTERNATIONAL, 0xFFFF6A00,
     "https://global.cainiao.com/newDetail.htm?mailNoList={n}",
     r("LP\\d{14,16}", "CN[A-Z]{2}\\d{12,16}[A-Z]?"), weight = 85),
        Carrier("yunexpress", "YunExpress (Temu/Shein)", Region.INTERNATIONAL, 0xFF0052D9, T17, r("YT\\d{16}"), weight = 90),
        Carrier("4px", "4PX", Region.INTERNATIONAL, 0xFF00A0E9, T17, r("4PX[0-9A-Z]{10,}"), weight = 90),
        Carrier("japan_post", "Japan Post", Region.INTERNATIONAL, 0xFFCC0000, T17,
     r("\\d{11,12}"), "JP", weight = 20),
        Carrier("yamato", "Yamato Transport", Region.INTERNATIONAL, 0xFFFFD100, T17, r("\\d{12}"), weight = 15),
        Carrier("royal_mail", "Royal Mail", Region.INTERNATIONAL, 0xFFDA202A,
     "https://www.royalmail.com/track-your-item#/tracking-results/{n}", upuCountry = "GB", weight = 80),
        Carrier("dhl_paket", "DHL Paket / Deutsche Post", Region.INTERNATIONAL, 0xFFFFCC00,
            "https://www.dhl.de/de/privatkunden/pakete-empfangen/verfolgen.html?piececode={n}",
     r("00340\\d{15}", "JJD\\d{18,20}", "JVGL\\d{10,20}"), "DE", provider = ProviderKind.DHL, weight = 80),
 Carrier("canada_post", "Postes Canada", Region.INTERNATIONAL, 0xFFE51937, T17, r("\\d{16}"), "CA", weight = 30),
        Carrier("postnl", "PostNL", Region.INTERNATIONAL, 0xFFFF6200,
     "https://jouw.postnl.nl/track-and-trace/{n}", r("3S[A-Z0-9]{11,13}"), "NL", weight = 90),
 Carrier("inpost", "InPost", Region.INTERNATIONAL, 0xFFFFCD00,
     "https://inpost.pl/sledzenie-przesylek?number={n}", r("\\d{24}"), weight = 70, hasLockers = true),
        Carrier("australia_post", "Australia Post", Region.INTERNATIONAL, 0xFFDC1928,
     "https://auspost.com.au/mypost/track/details/{n}", upuCountry = "AU", weight = 70),
 Carrier("aramex", "Aramex", Region.INTERNATIONAL, 0xFFE2231A,
     "https://www.aramex.com/track/results?ShipmentNumber={n}", r("\\d{10,11}"), weight = 20),
    )

    /** Laisse l'agrégateur deviner le transporteur */
    val auto = Carrier("auto", "Autre (détection automatique)", Region.INTERNATIONAL, 0xFF888888, T17, weight = 1)

    val all: List<Carrier> = france + international
    private val index = (all + auto).associateBy { it.id }
    fun byId(id: String?): Carrier? = id?.let(index::get)
}

object Checksums {
    /** UPU S10 : AA 8 chiffres + clé + pays */
    fun s10(n: String): Boolean {
        if (n.length != 13 || !n.substring(2, 11).all(Char::isDigit)) return false
        val w = intArrayOf(8, 6, 4, 2, 3, 5, 9, 7)
        val s = (0 until 8).sumOf { (n[2 + it] - '0') * w[it] }
 var c = 11 - s % 11
 if (c == 10) c = 0
 if (c == 11) c = 5
 return c == n[10] - '0'
    }

    fun ups(n: String): Boolean {
 if (!n.startsWith("1Z") || n.length != 18) return true
        var sum = 0
        n.substring(2, 17).forEachIndexed { i, ch ->
            val v = if (ch.isDigit()) ch - '0' else (ch.code - 63) % 10
     sum += if (i % 2 == 1) v * 2 else v
        }
        return n[17].isDigit() && n[17] - '0' == (10 - sum % 10) % 10
    }

    fun fedex12(n: String): Boolean {
        if (n.length != 12 || !n.all(Char::isDigit)) return true
        val w = intArrayOf(1, 3, 7)
 val s = (0 until 11).sumOf { (n[10 - it] - '0') * w[it % 3] }
 return (s % 11) % 10 == n[11] - '0'
    }

    fun dhl10(n: String): Boolean {
 if (n.length != 10 || !n.all(Char::isDigit)) return true
        return n.substring(0, 9).toLong() % 7 == (n[9] - '0').toLong()
    }
}
