package ink.blavingad.colis.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
import kotlin.IllegalArgumentException
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ParcelDao_Impl(
  __db: RoomDatabase,
) : ParcelDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfParcelEntity: EntityInsertAdapter<ParcelEntity>

  private val __insertAdapterOfEventEntity: EntityInsertAdapter<EventEntity>

  private val __updateAdapterOfParcelEntity: EntityDeleteOrUpdateAdapter<ParcelEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfParcelEntity = object : EntityInsertAdapter<ParcelEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `parcels` (`id`,`trackingNumber`,`carrierId`,`label`,`postcode`,`status`,`lastEventSummary`,`lastEventAt`,`etaAt`,`deliveredAt`,`createdAt`,`lastCheckedAt`,`lastError`,`archived`,`archivedAt`,`notificationsEnabled`,`pickupCode`,`pickupPointName`,`pickupDeadline`,`pickupBarcode`,`pickupBarcodeFormat`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ParcelEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.trackingNumber)
        statement.bindText(3, entity.carrierId)
        val _tmpLabel: String? = entity.label
        if (_tmpLabel == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpLabel)
        }
        val _tmpPostcode: String? = entity.postcode
        if (_tmpPostcode == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpPostcode)
        }
        statement.bindText(6, __ParcelStatus_enumToString(entity.status))
        val _tmpLastEventSummary: String? = entity.lastEventSummary
        if (_tmpLastEventSummary == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpLastEventSummary)
        }
        val _tmpLastEventAt: Long? = entity.lastEventAt
        if (_tmpLastEventAt == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpLastEventAt)
        }
        val _tmpEtaAt: Long? = entity.etaAt
        if (_tmpEtaAt == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpEtaAt)
        }
        val _tmpDeliveredAt: Long? = entity.deliveredAt
        if (_tmpDeliveredAt == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpDeliveredAt)
        }
        statement.bindLong(11, entity.createdAt)
        val _tmpLastCheckedAt: Long? = entity.lastCheckedAt
        if (_tmpLastCheckedAt == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpLastCheckedAt)
        }
        val _tmpLastError: String? = entity.lastError
        if (_tmpLastError == null) {
          statement.bindNull(13)
        } else {
          statement.bindText(13, _tmpLastError)
        }
        val _tmp: Int = if (entity.archived) 1 else 0
        statement.bindLong(14, _tmp.toLong())
        val _tmpArchivedAt: Long? = entity.archivedAt
        if (_tmpArchivedAt == null) {
          statement.bindNull(15)
        } else {
          statement.bindLong(15, _tmpArchivedAt)
        }
        val _tmp_1: Int = if (entity.notificationsEnabled) 1 else 0
        statement.bindLong(16, _tmp_1.toLong())
        val _tmpPickupCode: String? = entity.pickupCode
        if (_tmpPickupCode == null) {
          statement.bindNull(17)
        } else {
          statement.bindText(17, _tmpPickupCode)
        }
        val _tmpPickupPointName: String? = entity.pickupPointName
        if (_tmpPickupPointName == null) {
          statement.bindNull(18)
        } else {
          statement.bindText(18, _tmpPickupPointName)
        }
        val _tmpPickupDeadline: Long? = entity.pickupDeadline
        if (_tmpPickupDeadline == null) {
          statement.bindNull(19)
        } else {
          statement.bindLong(19, _tmpPickupDeadline)
        }
        val _tmpPickupBarcode: String? = entity.pickupBarcode
        if (_tmpPickupBarcode == null) {
          statement.bindNull(20)
        } else {
          statement.bindText(20, _tmpPickupBarcode)
        }
        val _tmpPickupBarcodeFormat: String? = entity.pickupBarcodeFormat
        if (_tmpPickupBarcodeFormat == null) {
          statement.bindNull(21)
        } else {
          statement.bindText(21, _tmpPickupBarcodeFormat)
        }
      }
    }
    this.__insertAdapterOfEventEntity = object : EntityInsertAdapter<EventEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `events` (`parcelId`,`hash`,`timestamp`,`description`,`location`,`status`,`lat`,`lon`) VALUES (?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: EventEntity) {
        statement.bindLong(1, entity.parcelId)
        statement.bindText(2, entity.hash)
        statement.bindLong(3, entity.timestamp)
        statement.bindText(4, entity.description)
        val _tmpLocation: String? = entity.location
        if (_tmpLocation == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpLocation)
        }
        statement.bindText(6, __ParcelStatus_enumToString(entity.status))
        val _tmpLat: Double? = entity.lat
        if (_tmpLat == null) {
          statement.bindNull(7)
        } else {
          statement.bindDouble(7, _tmpLat)
        }
        val _tmpLon: Double? = entity.lon
        if (_tmpLon == null) {
          statement.bindNull(8)
        } else {
          statement.bindDouble(8, _tmpLon)
        }
      }
    }
    this.__updateAdapterOfParcelEntity = object : EntityDeleteOrUpdateAdapter<ParcelEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `parcels` SET `id` = ?,`trackingNumber` = ?,`carrierId` = ?,`label` = ?,`postcode` = ?,`status` = ?,`lastEventSummary` = ?,`lastEventAt` = ?,`etaAt` = ?,`deliveredAt` = ?,`createdAt` = ?,`lastCheckedAt` = ?,`lastError` = ?,`archived` = ?,`archivedAt` = ?,`notificationsEnabled` = ?,`pickupCode` = ?,`pickupPointName` = ?,`pickupDeadline` = ?,`pickupBarcode` = ?,`pickupBarcodeFormat` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ParcelEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.trackingNumber)
        statement.bindText(3, entity.carrierId)
        val _tmpLabel: String? = entity.label
        if (_tmpLabel == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpLabel)
        }
        val _tmpPostcode: String? = entity.postcode
        if (_tmpPostcode == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpPostcode)
        }
        statement.bindText(6, __ParcelStatus_enumToString(entity.status))
        val _tmpLastEventSummary: String? = entity.lastEventSummary
        if (_tmpLastEventSummary == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpLastEventSummary)
        }
        val _tmpLastEventAt: Long? = entity.lastEventAt
        if (_tmpLastEventAt == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpLastEventAt)
        }
        val _tmpEtaAt: Long? = entity.etaAt
        if (_tmpEtaAt == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpEtaAt)
        }
        val _tmpDeliveredAt: Long? = entity.deliveredAt
        if (_tmpDeliveredAt == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpDeliveredAt)
        }
        statement.bindLong(11, entity.createdAt)
        val _tmpLastCheckedAt: Long? = entity.lastCheckedAt
        if (_tmpLastCheckedAt == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpLastCheckedAt)
        }
        val _tmpLastError: String? = entity.lastError
        if (_tmpLastError == null) {
          statement.bindNull(13)
        } else {
          statement.bindText(13, _tmpLastError)
        }
        val _tmp: Int = if (entity.archived) 1 else 0
        statement.bindLong(14, _tmp.toLong())
        val _tmpArchivedAt: Long? = entity.archivedAt
        if (_tmpArchivedAt == null) {
          statement.bindNull(15)
        } else {
          statement.bindLong(15, _tmpArchivedAt)
        }
        val _tmp_1: Int = if (entity.notificationsEnabled) 1 else 0
        statement.bindLong(16, _tmp_1.toLong())
        val _tmpPickupCode: String? = entity.pickupCode
        if (_tmpPickupCode == null) {
          statement.bindNull(17)
        } else {
          statement.bindText(17, _tmpPickupCode)
        }
        val _tmpPickupPointName: String? = entity.pickupPointName
        if (_tmpPickupPointName == null) {
          statement.bindNull(18)
        } else {
          statement.bindText(18, _tmpPickupPointName)
        }
        val _tmpPickupDeadline: Long? = entity.pickupDeadline
        if (_tmpPickupDeadline == null) {
          statement.bindNull(19)
        } else {
          statement.bindLong(19, _tmpPickupDeadline)
        }
        val _tmpPickupBarcode: String? = entity.pickupBarcode
        if (_tmpPickupBarcode == null) {
          statement.bindNull(20)
        } else {
          statement.bindText(20, _tmpPickupBarcode)
        }
        val _tmpPickupBarcodeFormat: String? = entity.pickupBarcodeFormat
        if (_tmpPickupBarcodeFormat == null) {
          statement.bindNull(21)
        } else {
          statement.bindText(21, _tmpPickupBarcodeFormat)
        }
        statement.bindLong(22, entity.id)
      }
    }
  }

  public override suspend fun insert(p: ParcelEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfParcelEntity.insertAndReturnId(_connection, p)
    _result
  }

  public override suspend fun upsertEvents(e: List<EventEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfEventEntity.insert(_connection, e)
  }

  public override suspend fun update(p: ParcelEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfParcelEntity.handle(_connection, p)
  }

  public override fun observe(archived: Boolean): Flow<List<ParcelEntity>> {
    val _sql: String = """
        |SELECT * FROM parcels WHERE archived = ? ORDER BY
        | CASE status WHEN 'OUT_FOR_DELIVERY' THEN 0 WHEN 'AVAILABLE_FOR_PICKUP' THEN 1 WHEN 'EXCEPTION' THEN 2 ELSE 3 END,
        |        COALESCE(lastEventAt, createdAt) DESC
        """.trimMargin()
    return createFlow(__db, false, arrayOf("parcels")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (archived) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTrackingNumber: Int = getColumnIndexOrThrow(_stmt, "trackingNumber")
        val _columnIndexOfCarrierId: Int = getColumnIndexOrThrow(_stmt, "carrierId")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfPostcode: Int = getColumnIndexOrThrow(_stmt, "postcode")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfLastEventSummary: Int = getColumnIndexOrThrow(_stmt, "lastEventSummary")
        val _columnIndexOfLastEventAt: Int = getColumnIndexOrThrow(_stmt, "lastEventAt")
        val _columnIndexOfEtaAt: Int = getColumnIndexOrThrow(_stmt, "etaAt")
        val _columnIndexOfDeliveredAt: Int = getColumnIndexOrThrow(_stmt, "deliveredAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfLastCheckedAt: Int = getColumnIndexOrThrow(_stmt, "lastCheckedAt")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfArchivedAt: Int = getColumnIndexOrThrow(_stmt, "archivedAt")
        val _columnIndexOfNotificationsEnabled: Int = getColumnIndexOrThrow(_stmt, "notificationsEnabled")
        val _columnIndexOfPickupCode: Int = getColumnIndexOrThrow(_stmt, "pickupCode")
        val _columnIndexOfPickupPointName: Int = getColumnIndexOrThrow(_stmt, "pickupPointName")
        val _columnIndexOfPickupDeadline: Int = getColumnIndexOrThrow(_stmt, "pickupDeadline")
        val _columnIndexOfPickupBarcode: Int = getColumnIndexOrThrow(_stmt, "pickupBarcode")
        val _columnIndexOfPickupBarcodeFormat: Int = getColumnIndexOrThrow(_stmt, "pickupBarcodeFormat")
        val _result: MutableList<ParcelEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ParcelEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTrackingNumber: String
          _tmpTrackingNumber = _stmt.getText(_columnIndexOfTrackingNumber)
          val _tmpCarrierId: String
          _tmpCarrierId = _stmt.getText(_columnIndexOfCarrierId)
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpPostcode: String?
          if (_stmt.isNull(_columnIndexOfPostcode)) {
            _tmpPostcode = null
          } else {
            _tmpPostcode = _stmt.getText(_columnIndexOfPostcode)
          }
          val _tmpStatus: ParcelStatus
          _tmpStatus = __ParcelStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpLastEventSummary: String?
          if (_stmt.isNull(_columnIndexOfLastEventSummary)) {
            _tmpLastEventSummary = null
          } else {
            _tmpLastEventSummary = _stmt.getText(_columnIndexOfLastEventSummary)
          }
          val _tmpLastEventAt: Long?
          if (_stmt.isNull(_columnIndexOfLastEventAt)) {
            _tmpLastEventAt = null
          } else {
            _tmpLastEventAt = _stmt.getLong(_columnIndexOfLastEventAt)
          }
          val _tmpEtaAt: Long?
          if (_stmt.isNull(_columnIndexOfEtaAt)) {
            _tmpEtaAt = null
          } else {
            _tmpEtaAt = _stmt.getLong(_columnIndexOfEtaAt)
          }
          val _tmpDeliveredAt: Long?
          if (_stmt.isNull(_columnIndexOfDeliveredAt)) {
            _tmpDeliveredAt = null
          } else {
            _tmpDeliveredAt = _stmt.getLong(_columnIndexOfDeliveredAt)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpLastCheckedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastCheckedAt)) {
            _tmpLastCheckedAt = null
          } else {
            _tmpLastCheckedAt = _stmt.getLong(_columnIndexOfLastCheckedAt)
          }
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpArchived: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp_1 != 0
          val _tmpArchivedAt: Long?
          if (_stmt.isNull(_columnIndexOfArchivedAt)) {
            _tmpArchivedAt = null
          } else {
            _tmpArchivedAt = _stmt.getLong(_columnIndexOfArchivedAt)
          }
          val _tmpNotificationsEnabled: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfNotificationsEnabled).toInt()
          _tmpNotificationsEnabled = _tmp_2 != 0
          val _tmpPickupCode: String?
          if (_stmt.isNull(_columnIndexOfPickupCode)) {
            _tmpPickupCode = null
          } else {
            _tmpPickupCode = _stmt.getText(_columnIndexOfPickupCode)
          }
          val _tmpPickupPointName: String?
          if (_stmt.isNull(_columnIndexOfPickupPointName)) {
            _tmpPickupPointName = null
          } else {
            _tmpPickupPointName = _stmt.getText(_columnIndexOfPickupPointName)
          }
          val _tmpPickupDeadline: Long?
          if (_stmt.isNull(_columnIndexOfPickupDeadline)) {
            _tmpPickupDeadline = null
          } else {
            _tmpPickupDeadline = _stmt.getLong(_columnIndexOfPickupDeadline)
          }
          val _tmpPickupBarcode: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcode)) {
            _tmpPickupBarcode = null
          } else {
            _tmpPickupBarcode = _stmt.getText(_columnIndexOfPickupBarcode)
          }
          val _tmpPickupBarcodeFormat: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcodeFormat)) {
            _tmpPickupBarcodeFormat = null
          } else {
            _tmpPickupBarcodeFormat = _stmt.getText(_columnIndexOfPickupBarcodeFormat)
          }
          _item = ParcelEntity(_tmpId,_tmpTrackingNumber,_tmpCarrierId,_tmpLabel,_tmpPostcode,_tmpStatus,_tmpLastEventSummary,_tmpLastEventAt,_tmpEtaAt,_tmpDeliveredAt,_tmpCreatedAt,_tmpLastCheckedAt,_tmpLastError,_tmpArchived,_tmpArchivedAt,_tmpNotificationsEnabled,_tmpPickupCode,_tmpPickupPointName,_tmpPickupDeadline,_tmpPickupBarcode,_tmpPickupBarcodeFormat)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeParcel(id: Long): Flow<ParcelEntity?> {
    val _sql: String = "SELECT * FROM parcels WHERE id = ?"
    return createFlow(__db, false, arrayOf("parcels")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTrackingNumber: Int = getColumnIndexOrThrow(_stmt, "trackingNumber")
        val _columnIndexOfCarrierId: Int = getColumnIndexOrThrow(_stmt, "carrierId")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfPostcode: Int = getColumnIndexOrThrow(_stmt, "postcode")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfLastEventSummary: Int = getColumnIndexOrThrow(_stmt, "lastEventSummary")
        val _columnIndexOfLastEventAt: Int = getColumnIndexOrThrow(_stmt, "lastEventAt")
        val _columnIndexOfEtaAt: Int = getColumnIndexOrThrow(_stmt, "etaAt")
        val _columnIndexOfDeliveredAt: Int = getColumnIndexOrThrow(_stmt, "deliveredAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfLastCheckedAt: Int = getColumnIndexOrThrow(_stmt, "lastCheckedAt")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfArchivedAt: Int = getColumnIndexOrThrow(_stmt, "archivedAt")
        val _columnIndexOfNotificationsEnabled: Int = getColumnIndexOrThrow(_stmt, "notificationsEnabled")
        val _columnIndexOfPickupCode: Int = getColumnIndexOrThrow(_stmt, "pickupCode")
        val _columnIndexOfPickupPointName: Int = getColumnIndexOrThrow(_stmt, "pickupPointName")
        val _columnIndexOfPickupDeadline: Int = getColumnIndexOrThrow(_stmt, "pickupDeadline")
        val _columnIndexOfPickupBarcode: Int = getColumnIndexOrThrow(_stmt, "pickupBarcode")
        val _columnIndexOfPickupBarcodeFormat: Int = getColumnIndexOrThrow(_stmt, "pickupBarcodeFormat")
        val _result: ParcelEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTrackingNumber: String
          _tmpTrackingNumber = _stmt.getText(_columnIndexOfTrackingNumber)
          val _tmpCarrierId: String
          _tmpCarrierId = _stmt.getText(_columnIndexOfCarrierId)
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpPostcode: String?
          if (_stmt.isNull(_columnIndexOfPostcode)) {
            _tmpPostcode = null
          } else {
            _tmpPostcode = _stmt.getText(_columnIndexOfPostcode)
          }
          val _tmpStatus: ParcelStatus
          _tmpStatus = __ParcelStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpLastEventSummary: String?
          if (_stmt.isNull(_columnIndexOfLastEventSummary)) {
            _tmpLastEventSummary = null
          } else {
            _tmpLastEventSummary = _stmt.getText(_columnIndexOfLastEventSummary)
          }
          val _tmpLastEventAt: Long?
          if (_stmt.isNull(_columnIndexOfLastEventAt)) {
            _tmpLastEventAt = null
          } else {
            _tmpLastEventAt = _stmt.getLong(_columnIndexOfLastEventAt)
          }
          val _tmpEtaAt: Long?
          if (_stmt.isNull(_columnIndexOfEtaAt)) {
            _tmpEtaAt = null
          } else {
            _tmpEtaAt = _stmt.getLong(_columnIndexOfEtaAt)
          }
          val _tmpDeliveredAt: Long?
          if (_stmt.isNull(_columnIndexOfDeliveredAt)) {
            _tmpDeliveredAt = null
          } else {
            _tmpDeliveredAt = _stmt.getLong(_columnIndexOfDeliveredAt)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpLastCheckedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastCheckedAt)) {
            _tmpLastCheckedAt = null
          } else {
            _tmpLastCheckedAt = _stmt.getLong(_columnIndexOfLastCheckedAt)
          }
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp != 0
          val _tmpArchivedAt: Long?
          if (_stmt.isNull(_columnIndexOfArchivedAt)) {
            _tmpArchivedAt = null
          } else {
            _tmpArchivedAt = _stmt.getLong(_columnIndexOfArchivedAt)
          }
          val _tmpNotificationsEnabled: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfNotificationsEnabled).toInt()
          _tmpNotificationsEnabled = _tmp_1 != 0
          val _tmpPickupCode: String?
          if (_stmt.isNull(_columnIndexOfPickupCode)) {
            _tmpPickupCode = null
          } else {
            _tmpPickupCode = _stmt.getText(_columnIndexOfPickupCode)
          }
          val _tmpPickupPointName: String?
          if (_stmt.isNull(_columnIndexOfPickupPointName)) {
            _tmpPickupPointName = null
          } else {
            _tmpPickupPointName = _stmt.getText(_columnIndexOfPickupPointName)
          }
          val _tmpPickupDeadline: Long?
          if (_stmt.isNull(_columnIndexOfPickupDeadline)) {
            _tmpPickupDeadline = null
          } else {
            _tmpPickupDeadline = _stmt.getLong(_columnIndexOfPickupDeadline)
          }
          val _tmpPickupBarcode: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcode)) {
            _tmpPickupBarcode = null
          } else {
            _tmpPickupBarcode = _stmt.getText(_columnIndexOfPickupBarcode)
          }
          val _tmpPickupBarcodeFormat: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcodeFormat)) {
            _tmpPickupBarcodeFormat = null
          } else {
            _tmpPickupBarcodeFormat = _stmt.getText(_columnIndexOfPickupBarcodeFormat)
          }
          _result = ParcelEntity(_tmpId,_tmpTrackingNumber,_tmpCarrierId,_tmpLabel,_tmpPostcode,_tmpStatus,_tmpLastEventSummary,_tmpLastEventAt,_tmpEtaAt,_tmpDeliveredAt,_tmpCreatedAt,_tmpLastCheckedAt,_tmpLastError,_tmpArchived,_tmpArchivedAt,_tmpNotificationsEnabled,_tmpPickupCode,_tmpPickupPointName,_tmpPickupDeadline,_tmpPickupBarcode,_tmpPickupBarcodeFormat)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun `get`(id: Long): ParcelEntity? {
    val _sql: String = "SELECT * FROM parcels WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTrackingNumber: Int = getColumnIndexOrThrow(_stmt, "trackingNumber")
        val _columnIndexOfCarrierId: Int = getColumnIndexOrThrow(_stmt, "carrierId")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfPostcode: Int = getColumnIndexOrThrow(_stmt, "postcode")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfLastEventSummary: Int = getColumnIndexOrThrow(_stmt, "lastEventSummary")
        val _columnIndexOfLastEventAt: Int = getColumnIndexOrThrow(_stmt, "lastEventAt")
        val _columnIndexOfEtaAt: Int = getColumnIndexOrThrow(_stmt, "etaAt")
        val _columnIndexOfDeliveredAt: Int = getColumnIndexOrThrow(_stmt, "deliveredAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfLastCheckedAt: Int = getColumnIndexOrThrow(_stmt, "lastCheckedAt")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfArchivedAt: Int = getColumnIndexOrThrow(_stmt, "archivedAt")
        val _columnIndexOfNotificationsEnabled: Int = getColumnIndexOrThrow(_stmt, "notificationsEnabled")
        val _columnIndexOfPickupCode: Int = getColumnIndexOrThrow(_stmt, "pickupCode")
        val _columnIndexOfPickupPointName: Int = getColumnIndexOrThrow(_stmt, "pickupPointName")
        val _columnIndexOfPickupDeadline: Int = getColumnIndexOrThrow(_stmt, "pickupDeadline")
        val _columnIndexOfPickupBarcode: Int = getColumnIndexOrThrow(_stmt, "pickupBarcode")
        val _columnIndexOfPickupBarcodeFormat: Int = getColumnIndexOrThrow(_stmt, "pickupBarcodeFormat")
        val _result: ParcelEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTrackingNumber: String
          _tmpTrackingNumber = _stmt.getText(_columnIndexOfTrackingNumber)
          val _tmpCarrierId: String
          _tmpCarrierId = _stmt.getText(_columnIndexOfCarrierId)
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpPostcode: String?
          if (_stmt.isNull(_columnIndexOfPostcode)) {
            _tmpPostcode = null
          } else {
            _tmpPostcode = _stmt.getText(_columnIndexOfPostcode)
          }
          val _tmpStatus: ParcelStatus
          _tmpStatus = __ParcelStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpLastEventSummary: String?
          if (_stmt.isNull(_columnIndexOfLastEventSummary)) {
            _tmpLastEventSummary = null
          } else {
            _tmpLastEventSummary = _stmt.getText(_columnIndexOfLastEventSummary)
          }
          val _tmpLastEventAt: Long?
          if (_stmt.isNull(_columnIndexOfLastEventAt)) {
            _tmpLastEventAt = null
          } else {
            _tmpLastEventAt = _stmt.getLong(_columnIndexOfLastEventAt)
          }
          val _tmpEtaAt: Long?
          if (_stmt.isNull(_columnIndexOfEtaAt)) {
            _tmpEtaAt = null
          } else {
            _tmpEtaAt = _stmt.getLong(_columnIndexOfEtaAt)
          }
          val _tmpDeliveredAt: Long?
          if (_stmt.isNull(_columnIndexOfDeliveredAt)) {
            _tmpDeliveredAt = null
          } else {
            _tmpDeliveredAt = _stmt.getLong(_columnIndexOfDeliveredAt)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpLastCheckedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastCheckedAt)) {
            _tmpLastCheckedAt = null
          } else {
            _tmpLastCheckedAt = _stmt.getLong(_columnIndexOfLastCheckedAt)
          }
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp != 0
          val _tmpArchivedAt: Long?
          if (_stmt.isNull(_columnIndexOfArchivedAt)) {
            _tmpArchivedAt = null
          } else {
            _tmpArchivedAt = _stmt.getLong(_columnIndexOfArchivedAt)
          }
          val _tmpNotificationsEnabled: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfNotificationsEnabled).toInt()
          _tmpNotificationsEnabled = _tmp_1 != 0
          val _tmpPickupCode: String?
          if (_stmt.isNull(_columnIndexOfPickupCode)) {
            _tmpPickupCode = null
          } else {
            _tmpPickupCode = _stmt.getText(_columnIndexOfPickupCode)
          }
          val _tmpPickupPointName: String?
          if (_stmt.isNull(_columnIndexOfPickupPointName)) {
            _tmpPickupPointName = null
          } else {
            _tmpPickupPointName = _stmt.getText(_columnIndexOfPickupPointName)
          }
          val _tmpPickupDeadline: Long?
          if (_stmt.isNull(_columnIndexOfPickupDeadline)) {
            _tmpPickupDeadline = null
          } else {
            _tmpPickupDeadline = _stmt.getLong(_columnIndexOfPickupDeadline)
          }
          val _tmpPickupBarcode: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcode)) {
            _tmpPickupBarcode = null
          } else {
            _tmpPickupBarcode = _stmt.getText(_columnIndexOfPickupBarcode)
          }
          val _tmpPickupBarcodeFormat: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcodeFormat)) {
            _tmpPickupBarcodeFormat = null
          } else {
            _tmpPickupBarcodeFormat = _stmt.getText(_columnIndexOfPickupBarcodeFormat)
          }
          _result = ParcelEntity(_tmpId,_tmpTrackingNumber,_tmpCarrierId,_tmpLabel,_tmpPostcode,_tmpStatus,_tmpLastEventSummary,_tmpLastEventAt,_tmpEtaAt,_tmpDeliveredAt,_tmpCreatedAt,_tmpLastCheckedAt,_tmpLastError,_tmpArchived,_tmpArchivedAt,_tmpNotificationsEnabled,_tmpPickupCode,_tmpPickupPointName,_tmpPickupDeadline,_tmpPickupBarcode,_tmpPickupBarcodeFormat)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun active(): List<ParcelEntity> {
    val _sql: String = "SELECT * FROM parcels WHERE archived = 0"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTrackingNumber: Int = getColumnIndexOrThrow(_stmt, "trackingNumber")
        val _columnIndexOfCarrierId: Int = getColumnIndexOrThrow(_stmt, "carrierId")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfPostcode: Int = getColumnIndexOrThrow(_stmt, "postcode")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfLastEventSummary: Int = getColumnIndexOrThrow(_stmt, "lastEventSummary")
        val _columnIndexOfLastEventAt: Int = getColumnIndexOrThrow(_stmt, "lastEventAt")
        val _columnIndexOfEtaAt: Int = getColumnIndexOrThrow(_stmt, "etaAt")
        val _columnIndexOfDeliveredAt: Int = getColumnIndexOrThrow(_stmt, "deliveredAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfLastCheckedAt: Int = getColumnIndexOrThrow(_stmt, "lastCheckedAt")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfArchivedAt: Int = getColumnIndexOrThrow(_stmt, "archivedAt")
        val _columnIndexOfNotificationsEnabled: Int = getColumnIndexOrThrow(_stmt, "notificationsEnabled")
        val _columnIndexOfPickupCode: Int = getColumnIndexOrThrow(_stmt, "pickupCode")
        val _columnIndexOfPickupPointName: Int = getColumnIndexOrThrow(_stmt, "pickupPointName")
        val _columnIndexOfPickupDeadline: Int = getColumnIndexOrThrow(_stmt, "pickupDeadline")
        val _columnIndexOfPickupBarcode: Int = getColumnIndexOrThrow(_stmt, "pickupBarcode")
        val _columnIndexOfPickupBarcodeFormat: Int = getColumnIndexOrThrow(_stmt, "pickupBarcodeFormat")
        val _result: MutableList<ParcelEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ParcelEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTrackingNumber: String
          _tmpTrackingNumber = _stmt.getText(_columnIndexOfTrackingNumber)
          val _tmpCarrierId: String
          _tmpCarrierId = _stmt.getText(_columnIndexOfCarrierId)
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpPostcode: String?
          if (_stmt.isNull(_columnIndexOfPostcode)) {
            _tmpPostcode = null
          } else {
            _tmpPostcode = _stmt.getText(_columnIndexOfPostcode)
          }
          val _tmpStatus: ParcelStatus
          _tmpStatus = __ParcelStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpLastEventSummary: String?
          if (_stmt.isNull(_columnIndexOfLastEventSummary)) {
            _tmpLastEventSummary = null
          } else {
            _tmpLastEventSummary = _stmt.getText(_columnIndexOfLastEventSummary)
          }
          val _tmpLastEventAt: Long?
          if (_stmt.isNull(_columnIndexOfLastEventAt)) {
            _tmpLastEventAt = null
          } else {
            _tmpLastEventAt = _stmt.getLong(_columnIndexOfLastEventAt)
          }
          val _tmpEtaAt: Long?
          if (_stmt.isNull(_columnIndexOfEtaAt)) {
            _tmpEtaAt = null
          } else {
            _tmpEtaAt = _stmt.getLong(_columnIndexOfEtaAt)
          }
          val _tmpDeliveredAt: Long?
          if (_stmt.isNull(_columnIndexOfDeliveredAt)) {
            _tmpDeliveredAt = null
          } else {
            _tmpDeliveredAt = _stmt.getLong(_columnIndexOfDeliveredAt)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpLastCheckedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastCheckedAt)) {
            _tmpLastCheckedAt = null
          } else {
            _tmpLastCheckedAt = _stmt.getLong(_columnIndexOfLastCheckedAt)
          }
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp != 0
          val _tmpArchivedAt: Long?
          if (_stmt.isNull(_columnIndexOfArchivedAt)) {
            _tmpArchivedAt = null
          } else {
            _tmpArchivedAt = _stmt.getLong(_columnIndexOfArchivedAt)
          }
          val _tmpNotificationsEnabled: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfNotificationsEnabled).toInt()
          _tmpNotificationsEnabled = _tmp_1 != 0
          val _tmpPickupCode: String?
          if (_stmt.isNull(_columnIndexOfPickupCode)) {
            _tmpPickupCode = null
          } else {
            _tmpPickupCode = _stmt.getText(_columnIndexOfPickupCode)
          }
          val _tmpPickupPointName: String?
          if (_stmt.isNull(_columnIndexOfPickupPointName)) {
            _tmpPickupPointName = null
          } else {
            _tmpPickupPointName = _stmt.getText(_columnIndexOfPickupPointName)
          }
          val _tmpPickupDeadline: Long?
          if (_stmt.isNull(_columnIndexOfPickupDeadline)) {
            _tmpPickupDeadline = null
          } else {
            _tmpPickupDeadline = _stmt.getLong(_columnIndexOfPickupDeadline)
          }
          val _tmpPickupBarcode: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcode)) {
            _tmpPickupBarcode = null
          } else {
            _tmpPickupBarcode = _stmt.getText(_columnIndexOfPickupBarcode)
          }
          val _tmpPickupBarcodeFormat: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcodeFormat)) {
            _tmpPickupBarcodeFormat = null
          } else {
            _tmpPickupBarcodeFormat = _stmt.getText(_columnIndexOfPickupBarcodeFormat)
          }
          _item = ParcelEntity(_tmpId,_tmpTrackingNumber,_tmpCarrierId,_tmpLabel,_tmpPostcode,_tmpStatus,_tmpLastEventSummary,_tmpLastEventAt,_tmpEtaAt,_tmpDeliveredAt,_tmpCreatedAt,_tmpLastCheckedAt,_tmpLastError,_tmpArchived,_tmpArchivedAt,_tmpNotificationsEnabled,_tmpPickupCode,_tmpPickupPointName,_tmpPickupDeadline,_tmpPickupBarcode,_tmpPickupBarcodeFormat)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findByNumber(n: String): ParcelEntity? {
    val _sql: String = "SELECT * FROM parcels WHERE trackingNumber = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, n)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTrackingNumber: Int = getColumnIndexOrThrow(_stmt, "trackingNumber")
        val _columnIndexOfCarrierId: Int = getColumnIndexOrThrow(_stmt, "carrierId")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfPostcode: Int = getColumnIndexOrThrow(_stmt, "postcode")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfLastEventSummary: Int = getColumnIndexOrThrow(_stmt, "lastEventSummary")
        val _columnIndexOfLastEventAt: Int = getColumnIndexOrThrow(_stmt, "lastEventAt")
        val _columnIndexOfEtaAt: Int = getColumnIndexOrThrow(_stmt, "etaAt")
        val _columnIndexOfDeliveredAt: Int = getColumnIndexOrThrow(_stmt, "deliveredAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfLastCheckedAt: Int = getColumnIndexOrThrow(_stmt, "lastCheckedAt")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfArchivedAt: Int = getColumnIndexOrThrow(_stmt, "archivedAt")
        val _columnIndexOfNotificationsEnabled: Int = getColumnIndexOrThrow(_stmt, "notificationsEnabled")
        val _columnIndexOfPickupCode: Int = getColumnIndexOrThrow(_stmt, "pickupCode")
        val _columnIndexOfPickupPointName: Int = getColumnIndexOrThrow(_stmt, "pickupPointName")
        val _columnIndexOfPickupDeadline: Int = getColumnIndexOrThrow(_stmt, "pickupDeadline")
        val _columnIndexOfPickupBarcode: Int = getColumnIndexOrThrow(_stmt, "pickupBarcode")
        val _columnIndexOfPickupBarcodeFormat: Int = getColumnIndexOrThrow(_stmt, "pickupBarcodeFormat")
        val _result: ParcelEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTrackingNumber: String
          _tmpTrackingNumber = _stmt.getText(_columnIndexOfTrackingNumber)
          val _tmpCarrierId: String
          _tmpCarrierId = _stmt.getText(_columnIndexOfCarrierId)
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpPostcode: String?
          if (_stmt.isNull(_columnIndexOfPostcode)) {
            _tmpPostcode = null
          } else {
            _tmpPostcode = _stmt.getText(_columnIndexOfPostcode)
          }
          val _tmpStatus: ParcelStatus
          _tmpStatus = __ParcelStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpLastEventSummary: String?
          if (_stmt.isNull(_columnIndexOfLastEventSummary)) {
            _tmpLastEventSummary = null
          } else {
            _tmpLastEventSummary = _stmt.getText(_columnIndexOfLastEventSummary)
          }
          val _tmpLastEventAt: Long?
          if (_stmt.isNull(_columnIndexOfLastEventAt)) {
            _tmpLastEventAt = null
          } else {
            _tmpLastEventAt = _stmt.getLong(_columnIndexOfLastEventAt)
          }
          val _tmpEtaAt: Long?
          if (_stmt.isNull(_columnIndexOfEtaAt)) {
            _tmpEtaAt = null
          } else {
            _tmpEtaAt = _stmt.getLong(_columnIndexOfEtaAt)
          }
          val _tmpDeliveredAt: Long?
          if (_stmt.isNull(_columnIndexOfDeliveredAt)) {
            _tmpDeliveredAt = null
          } else {
            _tmpDeliveredAt = _stmt.getLong(_columnIndexOfDeliveredAt)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpLastCheckedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastCheckedAt)) {
            _tmpLastCheckedAt = null
          } else {
            _tmpLastCheckedAt = _stmt.getLong(_columnIndexOfLastCheckedAt)
          }
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp != 0
          val _tmpArchivedAt: Long?
          if (_stmt.isNull(_columnIndexOfArchivedAt)) {
            _tmpArchivedAt = null
          } else {
            _tmpArchivedAt = _stmt.getLong(_columnIndexOfArchivedAt)
          }
          val _tmpNotificationsEnabled: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfNotificationsEnabled).toInt()
          _tmpNotificationsEnabled = _tmp_1 != 0
          val _tmpPickupCode: String?
          if (_stmt.isNull(_columnIndexOfPickupCode)) {
            _tmpPickupCode = null
          } else {
            _tmpPickupCode = _stmt.getText(_columnIndexOfPickupCode)
          }
          val _tmpPickupPointName: String?
          if (_stmt.isNull(_columnIndexOfPickupPointName)) {
            _tmpPickupPointName = null
          } else {
            _tmpPickupPointName = _stmt.getText(_columnIndexOfPickupPointName)
          }
          val _tmpPickupDeadline: Long?
          if (_stmt.isNull(_columnIndexOfPickupDeadline)) {
            _tmpPickupDeadline = null
          } else {
            _tmpPickupDeadline = _stmt.getLong(_columnIndexOfPickupDeadline)
          }
          val _tmpPickupBarcode: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcode)) {
            _tmpPickupBarcode = null
          } else {
            _tmpPickupBarcode = _stmt.getText(_columnIndexOfPickupBarcode)
          }
          val _tmpPickupBarcodeFormat: String?
          if (_stmt.isNull(_columnIndexOfPickupBarcodeFormat)) {
            _tmpPickupBarcodeFormat = null
          } else {
            _tmpPickupBarcodeFormat = _stmt.getText(_columnIndexOfPickupBarcodeFormat)
          }
          _result = ParcelEntity(_tmpId,_tmpTrackingNumber,_tmpCarrierId,_tmpLabel,_tmpPostcode,_tmpStatus,_tmpLastEventSummary,_tmpLastEventAt,_tmpEtaAt,_tmpDeliveredAt,_tmpCreatedAt,_tmpLastCheckedAt,_tmpLastError,_tmpArchived,_tmpArchivedAt,_tmpNotificationsEnabled,_tmpPickupCode,_tmpPickupPointName,_tmpPickupDeadline,_tmpPickupBarcode,_tmpPickupBarcodeFormat)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeEvents(id: Long): Flow<List<EventEntity>> {
    val _sql: String = "SELECT * FROM events WHERE parcelId = ? ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("events")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfParcelId: Int = getColumnIndexOrThrow(_stmt, "parcelId")
        val _columnIndexOfHash: Int = getColumnIndexOrThrow(_stmt, "hash")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfLocation: Int = getColumnIndexOrThrow(_stmt, "location")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfLat: Int = getColumnIndexOrThrow(_stmt, "lat")
        val _columnIndexOfLon: Int = getColumnIndexOrThrow(_stmt, "lon")
        val _result: MutableList<EventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: EventEntity
          val _tmpParcelId: Long
          _tmpParcelId = _stmt.getLong(_columnIndexOfParcelId)
          val _tmpHash: String
          _tmpHash = _stmt.getText(_columnIndexOfHash)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpLocation: String?
          if (_stmt.isNull(_columnIndexOfLocation)) {
            _tmpLocation = null
          } else {
            _tmpLocation = _stmt.getText(_columnIndexOfLocation)
          }
          val _tmpStatus: ParcelStatus
          _tmpStatus = __ParcelStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpLat: Double?
          if (_stmt.isNull(_columnIndexOfLat)) {
            _tmpLat = null
          } else {
            _tmpLat = _stmt.getDouble(_columnIndexOfLat)
          }
          val _tmpLon: Double?
          if (_stmt.isNull(_columnIndexOfLon)) {
            _tmpLon = null
          } else {
            _tmpLon = _stmt.getDouble(_columnIndexOfLon)
          }
          _item = EventEntity(_tmpParcelId,_tmpHash,_tmpTimestamp,_tmpDescription,_tmpLocation,_tmpStatus,_tmpLat,_tmpLon)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun eventHashes(id: Long): List<String> {
    val _sql: String = "SELECT hash FROM events WHERE parcelId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun delete(id: Long) {
    val _sql: String = "DELETE FROM parcels WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun autoArchive(threshold: Long, now: Long): Int {
    val _sql: String = """
        |UPDATE parcels SET archived = 1, archivedAt = ?
        |        WHERE archived = 0 AND status IN ('DELIVERED','RETURNED') AND deliveredAt IS NOT NULL AND deliveredAt <= ?
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, now)
        _argIndex = 2
        _stmt.bindLong(_argIndex, threshold)
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __ParcelStatus_enumToString(_value: ParcelStatus): String = when (_value) {
    ParcelStatus.UNKNOWN -> "UNKNOWN"
    ParcelStatus.INFO_RECEIVED -> "INFO_RECEIVED"
    ParcelStatus.IN_TRANSIT -> "IN_TRANSIT"
    ParcelStatus.OUT_FOR_DELIVERY -> "OUT_FOR_DELIVERY"
    ParcelStatus.AVAILABLE_FOR_PICKUP -> "AVAILABLE_FOR_PICKUP"
    ParcelStatus.DELIVERED -> "DELIVERED"
    ParcelStatus.EXCEPTION -> "EXCEPTION"
    ParcelStatus.RETURNED -> "RETURNED"
  }

  private fun __ParcelStatus_stringToEnum(_value: String): ParcelStatus = when (_value) {
    "UNKNOWN" -> ParcelStatus.UNKNOWN
    "INFO_RECEIVED" -> ParcelStatus.INFO_RECEIVED
    "IN_TRANSIT" -> ParcelStatus.IN_TRANSIT
    "OUT_FOR_DELIVERY" -> ParcelStatus.OUT_FOR_DELIVERY
    "AVAILABLE_FOR_PICKUP" -> ParcelStatus.AVAILABLE_FOR_PICKUP
    "DELIVERED" -> ParcelStatus.DELIVERED
    "EXCEPTION" -> ParcelStatus.EXCEPTION
    "RETURNED" -> ParcelStatus.RETURNED
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
