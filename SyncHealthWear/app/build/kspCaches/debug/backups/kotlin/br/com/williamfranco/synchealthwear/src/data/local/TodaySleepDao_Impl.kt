package br.com.williamfranco.synchealthwear.src.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class TodaySleepDao_Impl(
  __db: RoomDatabase,
) : TodaySleepDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTodaySleepEntity: EntityInsertAdapter<TodaySleepEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTodaySleepEntity = object : EntityInsertAdapter<TodaySleepEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `today_sleep` (`date`,`totalMinutes`,`lastSessionId`,`deepMinutes`,`lightMinutes`,`remMinutes`,`updatedAt`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TodaySleepEntity) {
        statement.bindText(1, entity.date)
        statement.bindLong(2, entity.totalMinutes.toLong())
        val _tmpLastSessionId: String? = entity.lastSessionId
        if (_tmpLastSessionId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpLastSessionId)
        }
        statement.bindLong(4, entity.deepMinutes.toLong())
        statement.bindLong(5, entity.lightMinutes.toLong())
        statement.bindLong(6, entity.remMinutes.toLong())
        statement.bindLong(7, entity.updatedAt)
      }
    }
  }

  public override suspend fun upsert(entity: TodaySleepEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfTodaySleepEntity.insert(_connection, entity)
  }

  public override suspend fun `get`(date: String): TodaySleepEntity? {
    val _sql: String = "SELECT * FROM today_sleep WHERE date = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfTotalMinutes: Int = getColumnIndexOrThrow(_stmt, "totalMinutes")
        val _columnIndexOfLastSessionId: Int = getColumnIndexOrThrow(_stmt, "lastSessionId")
        val _columnIndexOfDeepMinutes: Int = getColumnIndexOrThrow(_stmt, "deepMinutes")
        val _columnIndexOfLightMinutes: Int = getColumnIndexOrThrow(_stmt, "lightMinutes")
        val _columnIndexOfRemMinutes: Int = getColumnIndexOrThrow(_stmt, "remMinutes")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: TodaySleepEntity?
        if (_stmt.step()) {
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpTotalMinutes: Int
          _tmpTotalMinutes = _stmt.getLong(_columnIndexOfTotalMinutes).toInt()
          val _tmpLastSessionId: String?
          if (_stmt.isNull(_columnIndexOfLastSessionId)) {
            _tmpLastSessionId = null
          } else {
            _tmpLastSessionId = _stmt.getText(_columnIndexOfLastSessionId)
          }
          val _tmpDeepMinutes: Int
          _tmpDeepMinutes = _stmt.getLong(_columnIndexOfDeepMinutes).toInt()
          val _tmpLightMinutes: Int
          _tmpLightMinutes = _stmt.getLong(_columnIndexOfLightMinutes).toInt()
          val _tmpRemMinutes: Int
          _tmpRemMinutes = _stmt.getLong(_columnIndexOfRemMinutes).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result =
              TodaySleepEntity(_tmpDate,_tmpTotalMinutes,_tmpLastSessionId,_tmpDeepMinutes,_tmpLightMinutes,_tmpRemMinutes,_tmpUpdatedAt)
        } else {
          _result = null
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
