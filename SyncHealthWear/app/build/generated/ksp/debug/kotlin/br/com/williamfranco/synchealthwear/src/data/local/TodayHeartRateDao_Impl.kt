package br.com.williamfranco.synchealthwear.src.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class TodayHeartRateDao_Impl(
  __db: RoomDatabase,
) : TodayHeartRateDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTodayHeartRateEntity: EntityInsertAdapter<TodayHeartRateEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTodayHeartRateEntity = object :
        EntityInsertAdapter<TodayHeartRateEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `today_heart_rate` (`id`,`date`,`bpm`,`timestamp`,`isAlert`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TodayHeartRateEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.date)
        statement.bindLong(3, entity.bpm.toLong())
        statement.bindLong(4, entity.timestamp)
        val _tmp: Int = if (entity.isAlert) 1 else 0
        statement.bindLong(5, _tmp.toLong())
      }
    }
  }

  public override suspend fun insert(entity: TodayHeartRateEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfTodayHeartRateEntity.insert(_connection, entity)
  }

  public override suspend fun latestForDate(date: String): TodayHeartRateEntity? {
    val _sql: String =
        "SELECT * FROM today_heart_rate WHERE date = ? ORDER BY timestamp DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfBpm: Int = getColumnIndexOrThrow(_stmt, "bpm")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfIsAlert: Int = getColumnIndexOrThrow(_stmt, "isAlert")
        val _result: TodayHeartRateEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpBpm: Int
          _tmpBpm = _stmt.getLong(_columnIndexOfBpm).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpIsAlert: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsAlert).toInt()
          _tmpIsAlert = _tmp != 0
          _result = TodayHeartRateEntity(_tmpId,_tmpDate,_tmpBpm,_tmpTimestamp,_tmpIsAlert)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun entriesForDate(date: String): List<TodayHeartRateEntity> {
    val _sql: String = "SELECT * FROM today_heart_rate WHERE date = ? ORDER BY timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfBpm: Int = getColumnIndexOrThrow(_stmt, "bpm")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfIsAlert: Int = getColumnIndexOrThrow(_stmt, "isAlert")
        val _result: MutableList<TodayHeartRateEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TodayHeartRateEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpBpm: Int
          _tmpBpm = _stmt.getLong(_columnIndexOfBpm).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpIsAlert: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsAlert).toInt()
          _tmpIsAlert = _tmp != 0
          _item = TodayHeartRateEntity(_tmpId,_tmpDate,_tmpBpm,_tmpTimestamp,_tmpIsAlert)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
