package ink.blavingad.colis.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

data class AppSettings(
    val ship24Key: String = "",
    val laPosteKey: String = "",
    val dhlKey: String = "",
    val archiveDelayDays: Int = 3,
    val refreshMinutes: Int = 60,
    val notifications: Boolean = true,
)

class SettingsStore(private val context: Context) {
    private object K {
        val ship24 = stringPreferencesKey("ship24")
        val laposte = stringPreferencesKey("laposte")
        val dhl = stringPreferencesKey("dhl")
        val archive = intPreferencesKey("archive_days")
 val refresh = intPreferencesKey("refresh_min")
        val notif = booleanPreferencesKey("notifications")
    }

    private fun read(p: Preferences) = AppSettings(
 p[K.ship24].orEmpty(), p[K.laposte].orEmpty(), p[K.dhl].orEmpty(),
        p[K.archive] ?: 3, p[K.refresh] ?: 60, p[K.notif] ?: true
    )

    val flow: Flow<AppSettings> = context.dataStore.data.map(::read)
    suspend fun current() = flow.first()

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        context.dataStore.edit { p ->
     val n = transform(read(p))
     p[K.ship24] = n.ship24Key.trim(); p[K.laposte] = n.laPosteKey.trim(); p[K.dhl] = n.dhlKey.trim()
     p[K.archive] = n.archiveDelayDays; p[K.refresh] = n.refreshMinutes; p[K.notif] = n.notifications
        }
    }
}
