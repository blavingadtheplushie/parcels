package ink.blavingad.colis.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.*

class HttpException(val code: Int, msg: String) : Exception("HTTP $code : $msg")

private val json = Json { ignoreUnknownKeys = true; isLenient = true }

suspend fun OkHttpClient.execJson(req: Request): JsonElement = withContext(Dispatchers.IO) {
    newCall(req).execute().use { r ->
        val body = r.body.string()
        if (!r.isSuccessful) throw HttpException(r.code, body.take(200))
 json.parseToJsonElement(body)
    }
}

// Petits accesseurs JSON tolérants
fun JsonElement?.o(k: String): JsonElement? = (this as? JsonObject)?.get(k)?.takeUnless { it is JsonNull }
fun JsonElement?.s(k: String): String? = (o(k) as? JsonPrimitive)?.contentOrNull
fun JsonElement?.a(k: String): List<JsonElement> = (o(k) as? JsonArray) ?: emptyList()

fun parseTime(s: String?): Long? {
    if (s.isNullOrBlank()) return null
    val zone = ZoneId.systemDefault()
    return runCatching { OffsetDateTime.parse(s).toInstant().toEpochMilli() }
        .recoverCatching { Instant.parse(s).toEpochMilli() }
 .recoverCatching { LocalDateTime.parse(s).atZone(zone).toInstant().toEpochMilli() }
        .recoverCatching { LocalDate.parse(s.take(10)).atStartOfDay(zone).toInstant().toEpochMilli() }
        .getOrNull()
}
