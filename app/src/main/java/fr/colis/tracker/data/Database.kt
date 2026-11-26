package fr.colis.tracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class ParcelStatus(val label: String) {
    UNKNOWN("En attente d'infos"),
    INFO_RECEIVED("Étiquette créée"),
    IN_TRANSIT("En transit"),
    OUT_FOR_DELIVERY("En cours de livraison"),
    AVAILABLE_FOR_PICKUP("À retirer"),
    DELIVERED("Livré"),
    EXCEPTION("Problème"),
    RETURNED("Retourné à l'expéditeur"),
}

@Entity(tableName = "parcels", indices = [Index(value = ["trackingNumber"], unique = true)])
data class ParcelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackingNumber: String,
    val carrierId: String,
    val label: String? = null,
    val postcode: String? = null,
    val status: ParcelStatus = ParcelStatus.UNKNOWN,
    val lastEventSummary: String? = null,
    val lastEventAt: Long? = null,
    val etaAt: Long? = null,
    val deliveredAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastCheckedAt: Long? = null,
    val lastError: String? = null,
    val archived: Boolean = false,
    val archivedAt: Long? = null,
    val notificationsEnabled: Boolean = true,
    // Retrait en point relais / consigne
    val pickupCode: String? = null,
    val pickupPointName: String? = null,
    val pickupDeadline: Long? = null,
    val pickupBarcode: String? = null,
    val pickupBarcodeFormat: String? = null, // nom de format ZXing : QR_CODE, DATA_MATRIX, CODE_128…
)

@Entity(
    tableName = "events",
    primaryKeys = ["parcelId", "hash"],
    foreignKeys = [ForeignKey(ParcelEntity::class, ["id"], ["parcelId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("parcelId")]
)
data class EventEntity(
    val parcelId: Long,
    val hash: String,
    val timestamp: Long,
    val description: String,
    val location: String?,
    val status: ParcelStatus,
    val lat: Double? = null,
    val lon: Double? = null,
)

@Entity(tableName = "geocache")
data class GeoCacheEntity(@PrimaryKey val query: String, val lat: Double?, val lon: Double?, val fetchedAt: Long)

@Dao
interface ParcelDao {
    @Query("""SELECT * FROM parcels WHERE archived = :archived ORDER BY
 CASE status WHEN 'OUT_FOR_DELIVERY' THEN 0 WHEN 'AVAILABLE_FOR_PICKUP' THEN 1 WHEN 'EXCEPTION' THEN 2 ELSE 3 END,
        COALESCE(lastEventAt, createdAt) DESC""")
    fun observe(archived: Boolean): Flow<List<ParcelEntity>>

    @Query("SELECT * FROM parcels WHERE id = :id") fun observeParcel(id: Long): Flow<ParcelEntity?>
    @Query("SELECT * FROM parcels WHERE id = :id") suspend fun get(id: Long): ParcelEntity?
    @Query("SELECT * FROM parcels WHERE archived = 0") suspend fun active(): List<ParcelEntity>
    @Query("SELECT * FROM parcels WHERE trackingNumber = :n LIMIT 1") suspend fun findByNumber(n: String): ParcelEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(p: ParcelEntity): Long
    @Update suspend fun update(p: ParcelEntity)
    @Query("DELETE FROM parcels WHERE id = :id") suspend fun delete(id: Long)

    @Query("SELECT * FROM events WHERE parcelId = :id ORDER BY timestamp DESC")
    fun observeEvents(id: Long): Flow<List<EventEntity>>
    @Query("SELECT hash FROM events WHERE parcelId = :id") suspend fun eventHashes(id: Long): List<String>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertEvents(e: List<EventEntity>)

    @Query("""UPDATE parcels SET archived = 1, archivedAt = :now
        WHERE archived = 0 AND status IN ('DELIVERED','RETURNED') AND deliveredAt IS NOT NULL AND deliveredAt <= :threshold""")
    suspend fun autoArchive(threshold: Long, now: Long): Int
}

@Dao
interface GeoDao {
    @Query("SELECT * FROM geocache WHERE `query` = :q") suspend fun get(q: String): GeoCacheEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(e: GeoCacheEntity)
    @Query("DELETE FROM geocache") suspend fun clear()
}

@Database(entities = [ParcelEntity::class, EventEntity::class, GeoCacheEntity::class], version = 1, exportSchema = false)
abstract class ColisDatabase : RoomDatabase() {
    abstract fun parcelDao(): ParcelDao
    abstract fun geoDao(): GeoDao
}
