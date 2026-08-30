package br.com.williamfranco.synchealthapp.src.`data`.local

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
public class SleepSessionDao_Impl(
  __db: RoomDatabase,
) : SleepSessionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSleepSessionEntity: EntityInsertAdapter<SleepSessionEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSleepSessionEntity = object : EntityInsertAdapter<SleepSessionEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `sleep_sessions` (`id`,`startTime`,`endTime`,`totalMinutes`,`deepMinutes`,`lightMinutes`,`remMinutes`,`source`,`timestamp`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SleepSessionEntity) {
        statement.bindText(1, entity.id)
        statement.bindLong(2, entity.startTime)
        val _tmpEndTime: Long? = entity.endTime
        if (_tmpEndTime == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpEndTime)
        }
        statement.bindLong(4, entity.totalMinutes.toLong())
        statement.bindLong(5, entity.deepMinutes.toLong())
        statement.bindLong(6, entity.lightMinutes.toLong())
        statement.bindLong(7, entity.remMinutes.toLong())
        statement.bindText(8, entity.source)
        statement.bindLong(9, entity.timestamp)
        val _tmp: Int = if (entity.synced) 1 else 0
        statement.bindLong(10, _tmp.toLong())
      }
    }
  }

  public override suspend fun insert(entry: SleepSessionEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfSleepSessionEntity.insert(_connection, entry)
  }

  public override suspend fun getAll(): List<SleepSessionEntity> {
    val _sql: String = "SELECT * FROM sleep_sessions ORDER BY timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartTime: Int = getColumnIndexOrThrow(_stmt, "startTime")
        val _columnIndexOfEndTime: Int = getColumnIndexOrThrow(_stmt, "endTime")
        val _columnIndexOfTotalMinutes: Int = getColumnIndexOrThrow(_stmt, "totalMinutes")
        val _columnIndexOfDeepMinutes: Int = getColumnIndexOrThrow(_stmt, "deepMinutes")
        val _columnIndexOfLightMinutes: Int = getColumnIndexOrThrow(_stmt, "lightMinutes")
        val _columnIndexOfRemMinutes: Int = getColumnIndexOrThrow(_stmt, "remMinutes")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfSynced: Int = getColumnIndexOrThrow(_stmt, "synced")
        val _result: MutableList<SleepSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SleepSessionEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpStartTime: Long
          _tmpStartTime = _stmt.getLong(_columnIndexOfStartTime)
          val _tmpEndTime: Long?
          if (_stmt.isNull(_columnIndexOfEndTime)) {
            _tmpEndTime = null
          } else {
            _tmpEndTime = _stmt.getLong(_columnIndexOfEndTime)
          }
          val _tmpTotalMinutes: Int
          _tmpTotalMinutes = _stmt.getLong(_columnIndexOfTotalMinutes).toInt()
          val _tmpDeepMinutes: Int
          _tmpDeepMinutes = _stmt.getLong(_columnIndexOfDeepMinutes).toInt()
          val _tmpLightMinutes: Int
          _tmpLightMinutes = _stmt.getLong(_columnIndexOfLightMinutes).toInt()
          val _tmpRemMinutes: Int
          _tmpRemMinutes = _stmt.getLong(_columnIndexOfRemMinutes).toInt()
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpSynced: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSynced).toInt()
          _tmpSynced = _tmp != 0
          _item =
              SleepSessionEntity(_tmpId,_tmpStartTime,_tmpEndTime,_tmpTotalMinutes,_tmpDeepMinutes,_tmpLightMinutes,_tmpRemMinutes,_tmpSource,_tmpTimestamp,_tmpSynced)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun totalMinutesBetween(start: Long, end: Long): Int {
    val _sql: String =
        "SELECT COALESCE(SUM(totalMinutes), 0) FROM sleep_sessions WHERE timestamp >= ? AND timestamp < ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, start)
        _argIndex = 2
        _stmt.bindLong(_argIndex, end)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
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
